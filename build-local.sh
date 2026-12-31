#!/usr/bin/env bash
# build-local.sh — Build all service images locally with the correct git SHA
# per source repo, then start (or rebuild) via docker compose.
#
# Usage:
#   ./build-local.sh                   # build + up (detached)
#   ./build-local.sh build             # build only
#   ./build-local.sh up                # up only (uses cached images)
#   ./build-local.sh up userservice    # bring up one service
#
# Requires: PROJECT_PATH, NOTIFICATION_PROJECT_PATH, SPICE_PROJECT_PATH,
#           OFFLINE_PROJECT_PATH, FHIR_PROJECT_PATH, FHIR_SERVER_PROJECT_PATH,
#           CFR_PROJECT_PATH — all set in your .env or exported in the shell.
# ---------------------------------------------------------------------------
set -euo pipefail

COMPOSE_FILE="$(dirname "$0")/docker-compose.yml"

# Load only the *_PATH variables from .env (the full file has multiline values
# that break `source`; we only need the path vars so grep them out safely).
ENV_FILE="$(dirname "$0")/../.env"
if [[ -f "$ENV_FILE" ]]; then
  while IFS= read -r line; do
    [[ "$line" =~ ^[A-Z_]+=.*$ ]] || continue
    key="${line%%=*}"
    val="${line#*=}"
    [[ "$key" =~ ^(PROJECT_PATH|NOTIFICATION_PROJECT_PATH|SPICE_PROJECT_PATH|OFFLINE_PROJECT_PATH|FHIR_PROJECT_PATH|FHIR_SERVER_PROJECT_PATH|CFR_PROJECT_PATH)$ ]] || continue
    export "$key=$val"
  done < "$ENV_FILE"
fi

# Resolve SHA for each source repo.
# git -C <path> rev-parse HEAD reads that repo's current commit, not ours.
sha_for() {
  local repo_path="$1"
  git -C "$repo_path" rev-parse HEAD 2>/dev/null || echo "unknown"
}

# Note: some PATH vars point to the repo root directly; others point to the
# parent directory because the compose context appends the service name.
# NOTIFICATION_PROJECT_PATH, OFFLINE_PROJECT_PATH, CFR_PROJECT_PATH → parent (backend/)
# PROJECT_PATH, SPICE_PROJECT_PATH → repo root (submodules live inside)
# FHIR_PROJECT_PATH, FHIR_SERVER_PROJECT_PATH → repo root directly
export USER_SERVICE_GIT_SHA=$(sha_for "${PROJECT_PATH:?PROJECT_PATH not set}")
export NOTIFICATION_GIT_SHA=$(sha_for "${NOTIFICATION_PROJECT_PATH:?NOTIFICATION_PROJECT_PATH not set}notification-service")
export SPICE_GIT_SHA=$(sha_for "${SPICE_PROJECT_PATH:?SPICE_PROJECT_PATH not set}")
export OFFLINE_GIT_SHA=$(sha_for "${OFFLINE_PROJECT_PATH:?OFFLINE_PROJECT_PATH not set}offline-service")
export FHIR_MAPPER_GIT_SHA=$(sha_for "${FHIR_PROJECT_PATH:?FHIR_PROJECT_PATH not set}")
export FHIR_SERVER_GIT_SHA=$(sha_for "${FHIR_SERVER_PROJECT_PATH:?FHIR_SERVER_PROJECT_PATH not set}")
export CFR_GIT_SHA=$(sha_for "${CFR_PROJECT_PATH:?CFR_PROJECT_PATH not set}cfr-service")

echo "Git SHAs resolved:"
echo "  user-service / auth-service : ${USER_SERVICE_GIT_SHA}"
echo "  notification-service        : ${NOTIFICATION_GIT_SHA}"
echo "  spice / admin               : ${SPICE_GIT_SHA}"
echo "  offline-service             : ${OFFLINE_GIT_SHA}"
echo "  fhir-mapper                 : ${FHIR_MAPPER_GIT_SHA}"
echo "  fhir-server                 : ${FHIR_SERVER_GIT_SHA}"
echo "  cfr-service                 : ${CFR_GIT_SHA}"
echo ""

CMD="${1:-up}"

case "$CMD" in
  build)
    docker compose -f "$COMPOSE_FILE" build "${@:2}"
    ;;
  up)
    docker compose -f "$COMPOSE_FILE" up -d --build "${@:2}"
    ;;
  *)
    # Pass any other docker compose subcommand through as-is
    docker compose -f "$COMPOSE_FILE" "$@"
    ;;
esac
