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
