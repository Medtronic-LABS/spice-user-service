#!/usr/bin/env bash
# Regenerate or check the schema-only baseline in user-service/src/main/resources/db/baseline.
#   scripts/baseline.sh generate   rebuild V*__baseline_schema.sql from the migrations in db/migration
#   scripts/baseline.sh verify     check the baseline gives the same schema as the migrations, and that the
#                                  required-data file is the only data it adds
# Needs Docker (a throwaway Postgres 18 and the Flyway image). Nothing is left running.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
res="${root}/user-service/src/main/resources/db"
schema_file=("${res}"/baseline/V*__baseline_schema.sql)
data_file=("${res}"/baseline/V*__required_data.sql)
mode="${1:-}"
[[ "${mode}" == "generate" || "${mode}" == "verify" ]] || { echo "usage: $0 generate|verify" >&2; exit 2; }

pg="baseline-pg-$$"
work="$(mktemp -d)"
cleanup() { docker rm -f "${pg}" "${pg}-fw" >/dev/null 2>&1 || true; rm -rf "${work}"; }
trap cleanup EXIT

psql_() { docker exec -i "${pg}" psql -U postgres -v ON_ERROR_STOP=1 -q -At "$@"; }
newdb() { psql_ -c "DROP DATABASE IF EXISTS $1" -c "CREATE DATABASE $1" >/dev/null; }
# Schema without Flyway's own table, psql-only \restrict lines and the search_path reset (it would leak into the session).
dump() {
  docker exec "${pg}" pg_dump -U postgres -d "$1" --schema-only --no-owner --no-privileges --no-comments \
    --exclude-table=flyway_schema_history \
    | grep -v -E '^\\(un)?restrict ' | grep -v -E "^SELECT pg_catalog.set_config\('search_path'" | grep -v -E '^-- Dumped (from|by)'
}

docker run -d --name "${pg}" -e POSTGRES_PASSWORD=pw postgres:18-alpine >/dev/null
until docker exec "${pg}" pg_isready -U postgres >/dev/null 2>&1; do sleep 1; done
sleep 2 # the image restarts the server once after initdb

# Every migration on an empty database. The files are copied in, not mounted, so this also works where Docker cannot see the path.
newdb migrated
docker create --name "${pg}-fw" --network "container:${pg}" flyway/flyway:11 \
  -url=jdbc:postgresql://localhost:5432/migrated -user=postgres -password=pw -outOfOrder=true -validateOnMigrate=false migrate >/dev/null
docker cp "${res}/migration/." "${pg}-fw:/flyway/sql/"
docker start -a "${pg}-fw" >"${work}/flyway.log" 2>&1 || { cat "${work}/flyway.log" >&2; exit 1; }
grep -E "Successfully applied" "${work}/flyway.log"

# Postgres prints some expressions differently after a dump/restore, so both sides go through one round trip.
dump migrated >"${work}/migrated.sql"
newdb migrated_rt
psql_ -d migrated_rt <"${work}/migrated.sql" >/dev/null

if [[ "${mode}" == "generate" ]]; then
  header="$(sed -n '1,/^--$/p' "${schema_file[0]}" | sed '$d')"
  dump migrated_rt >"${work}/new.sql"
  { echo "${header}"; cat "${work}/new.sql"; } >"${schema_file[0]}"
  echo "wrote ${schema_file[0]#"${root}/"}"
  exit 0
fi

newdb baseline
psql_ -d baseline <"${schema_file[0]}" >/dev/null
dump baseline >"${work}/baseline.sql"
dump migrated_rt >"${work}/migrated_rt.sql"
if ! diff -u "${work}/migrated_rt.sql" "${work}/baseline.sql" >"${work}/schema.diff"; then
  echo "FAIL: the baseline schema differs from the migrations (run scripts/baseline.sh generate):" >&2
  head -40 "${work}/schema.diff" >&2
  exit 1
fi
echo "ok: baseline schema == schema built by the migrations"

psql_ -d baseline <"${data_file[0]}" >/dev/null
# Rows in any table other than role and api_role_permission would mean seed data crept into the baseline.
extra="$(psql_ -d baseline -c "
  SELECT string_agg(relname || '=' || n, ', ') FROM (
    SELECT c.relname, (xpath('/row/n/text()', query_to_xml(format('SELECT count(*) AS n FROM public.%I', c.relname), false, true, '')))[1]::text::int AS n
    FROM pg_class c JOIN pg_namespace ns ON ns.oid = c.relnamespace
    WHERE ns.nspname = 'public' AND c.relkind = 'r' AND c.relname NOT IN ('role', 'api_role_permission')) t WHERE n > 0")"
[[ -z "${extra}" ]] || { echo "FAIL: rows outside role and api_role_permission: ${extra}" >&2; exit 1; }
roles="$(psql_ -d baseline -c "SELECT string_agg(name, ',' ORDER BY id) FROM role")"
[[ "${roles}" == "SUPER_USER,JOB_USER" ]] || { echo "FAIL: roles are '${roles}'" >&2; exit 1; }
other="$(psql_ -d baseline -c "SELECT count(*) FROM api_role_permission WHERE type <> 'OPEN_URI'")"
[[ "${other}" == "0" ]] || { echo "FAIL: ${other} api_role_permission rows are not OPEN_URI" >&2; exit 1; }
echo "ok: baseline data is the two roles and $(psql_ -d baseline -c 'SELECT count(*) FROM api_role_permission') open URIs only"
