#!/usr/bin/env bash
set -euo pipefail

# S3 folder for common-service artifacts (build dependency)
resolve_common_service_env() {
  if [[ -n "${COMMON_SERVICE_ENV:-}" ]]; then
    echo "${COMMON_SERVICE_ENV}"
    return
  fi
  case "${BITBUCKET_BRANCH:-}" in
    uhis-dev) echo "dev"; return ;;
    uhis-training) echo "training"; return ;;
  esac
  # PR build with no same-named common-service branch: follow the PR's destination branch
  case "${BITBUCKET_PR_DESTINATION_BRANCH:-}" in
    uhis-training) echo "training"; return ;;
    uhis-dev)      echo "dev"; return ;;
  esac
  echo "dev"
}

# Image tag / deploy target (dev or training)
resolve_deploy_environment() {
  if [[ -n "${ENVIRONMENT_TYPE:-}" ]]; then
    echo "${ENVIRONMENT_TYPE}"
    return
  fi
  case "${BITBUCKET_DEPLOYMENT_ENVIRONMENT:-}" in
    uhis-training) echo "training"; return ;;
    uhis-dev) echo "dev"; return ;;
  esac
  echo "dev"
}

case "${1:-}" in
  print-common-service-env)
    resolve_common_service_env
    exit 0
    ;;
  print-deploy-env)
    resolve_deploy_environment
    exit 0
    ;;
esac

COMMON_SERVICE_REPO="${COMMON_SERVICE_REPO:-MDTLabs/common-service}"

urlencode() {
  local raw="$1" encoded="" c i
  for (( i = 0; i < ${#raw}; i++ )); do
    c="${raw:i:1}"
    case "$c" in
      [a-zA-Z0-9.~_-]) encoded+="$c" ;;
      *) encoded+=$(printf '%%%02X' "'$c") ;;
    esac
  done
  printf '%s' "$encoded"
}

# On a PR build, if common-service has a branch with the same name as this
# PR's branch, build & install it from source instead of pulling the
# last-published S3 artifact. This lets a common-service change and its
# dependent-service change be reviewed together (same branch name) with
# green CI, without waiting for common-service to merge and publish first.
# Any failure here (no matching branch, clone/build error) just falls
# through to the existing S3 flow below.
try_branch_match() {
  if [[ -z "${BITBUCKET_PR_ID:-}" ]]; then
    return 1
  fi
  local branch="${BITBUCKET_BRANCH:-}"
  [[ -n "${branch}" ]] || return 1
  # CI_BOT_EMAIL pairs with CI_BOT_TOKEN for the REST API (Atlassian API
  # tokens require the account's registered email). CI_BOT_USER pairs with
  # the same CI_BOT_TOKEN for git-over-HTTPS (which authenticates by
  # Bitbucket username, not email). Same token, two identifiers.
  if [[ -z "${CI_BOT_EMAIL:-}" || -z "${CI_BOT_USER:-}" || -z "${CI_BOT_TOKEN:-}" ]]; then
    echo "Branch-match skipped: CI_BOT_EMAIL/CI_BOT_USER/CI_BOT_TOKEN not set."
    return 1
  fi

  local bot_email bot_user bot_token http_code
  bot_email="$(printf '%s' "${CI_BOT_EMAIL}" | tr -d '[:space:]')"
  bot_user="$(printf '%s' "${CI_BOT_USER}" | tr -d '[:space:]')"
  bot_token="$(printf '%s' "${CI_BOT_TOKEN}" | tr -d '[:space:]')"

  echo "Checking common-service for a matching branch '${branch}'..."
  http_code="$(curl -sS -o /dev/null -w '%{http_code}' -u "${bot_email}:${bot_token}" \
    "https://api.bitbucket.org/2.0/repositories/${COMMON_SERVICE_REPO}/refs/branches/${branch}" || echo "000")"

  if [[ "${http_code}" != "200" ]]; then
    echo "No matching common-service branch (HTTP ${http_code}) - using last-published artifact."
    return 1
  fi

  echo "Matching common-service branch found - building common-service from source instead of S3."
  rm -rf /tmp/common-service-src
  # Credentials go in a URL (user:pass@host) here, unlike the curl -u call
  # above, so they must be percent-encoded - an unescaped "@" in an email
  # username is otherwise indistinguishable from the user@host delimiter.
  local bot_user_enc bot_token_enc
  bot_user_enc="$(urlencode "${bot_user}")"
  bot_token_enc="$(urlencode "${bot_token}")"
  if ! git clone --quiet --branch "${branch}" --depth 1 \
      "https://${bot_user_enc}:${bot_token_enc}@bitbucket.org/${COMMON_SERVICE_REPO}.git" \
      /tmp/common-service-src; then
    echo "WARNING: failed to clone common-service@${branch}; falling back to last-published artifact."
    rm -rf /tmp/common-service-src
    return 1
  fi

  if ! (cd /tmp/common-service-src && mvn -q -DskipTests clean install); then
    echo "WARNING: common-service@${branch} failed to build; falling back to last-published artifact."
    rm -rf /tmp/common-service-src
    return 1
  fi

  rm -rf /tmp/common-service-src
  echo "common-service (branch ${branch}) installed to local Maven repository"
  return 0
}

if try_branch_match; then
  exit 0
fi

COMMON_SERVICE_ENV="$(resolve_common_service_env)"
S3_PREFIX="s3://common-service-maven-artifacts/uhis/${COMMON_SERVICE_ENV}/latest"
export AWS_REGION="${AWS_REGION:-ap-south-1}"
AWS_CLI_DIR="${HOME}/.aws-cli"

ensure_aws_cli() {
  if command -v aws &>/dev/null; then
    return
  fi
  if [[ -x "${AWS_CLI_DIR}/bin/aws" ]]; then
    export PATH="${AWS_CLI_DIR}/bin:${PATH}"
    return
  fi
  if ! command -v unzip &>/dev/null; then
    apt-get update -qq && apt-get install -y -qq unzip
  fi
  curl -fsSL "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o /tmp/awscliv2.zip
  unzip -q /tmp/awscliv2.zip -d /tmp
  /tmp/aws/install -i "${AWS_CLI_DIR}" -b "${AWS_CLI_DIR}/bin"
  export PATH="${AWS_CLI_DIR}/bin:${PATH}"
}

configure_aws_auth() {
  if [[ -n "${BITBUCKET_STEP_OIDC_TOKEN:-}" ]]; then
    export AWS_ROLE_ARN="${AWS_OIDC_ROLE:-${AWS_ROLE_ARN:-arn:aws:iam::006250192066:role/Bitbucket-Common-Services-Uploader-Role}}"
    export AWS_WEB_IDENTITY_TOKEN_FILE="${AWS_WEB_IDENTITY_TOKEN_FILE:-$(pwd)/web-identity-token}"
    echo "${BITBUCKET_STEP_OIDC_TOKEN}" > "${AWS_WEB_IDENTITY_TOKEN_FILE}"
    echo "Using OIDC role: ${AWS_ROLE_ARN}"
    return
  fi

  if [[ -n "${AWS_ACCESS_KEY_ID:-}" && -n "${AWS_SECRET_ACCESS_KEY:-}" ]]; then
    echo "Using AWS access key credentials"
    return
  fi

  echo "ERROR: No AWS credentials configured."
  exit 1
}

echo "Common-service S3 environment: ${COMMON_SERVICE_ENV}"
echo "Downloading common-service artifacts from ${S3_PREFIX}/"
ensure_aws_cli
configure_aws_auth

mkdir -p common-service-artifacts
aws s3 cp "${S3_PREFIX}/common-service.jar" common-service-artifacts/common-service.jar
aws s3 cp "${S3_PREFIX}/common-service.pom" common-service-artifacts/common-service.pom

mvn install:install-file \
  -Dfile=common-service-artifacts/common-service.jar \
  -DpomFile=common-service-artifacts/common-service.pom

echo "common-service installed to local Maven repository"
rm -f web-identity-token
