#!/bin/bash
# Don't use set -e here, we want to handle errors gracefully

# This script runs when PostgreSQL container first starts
# It creates databases and imports initial dumps

echo "=========================================="
echo "Starting database initialization..."
echo "=========================================="

# Get database names from environment or use defaults
UHIS_DB="${DATABASE_NAME:-uhis_db}"
FHIR_DB="${FHIR_DATABASE_NAME:-fhir_db}"
REPORT_DB="${REPORT_DATABASE_NAME:-report_db}"
POSTGRES_USER="${POSTGRES_USER:-postgres}"

# Optional seed files — mounted as a single directory from
# ${PROJECT_PATH}/initdb-seed:/docker-entrypoint-initdb.d/seed:ro
# Every file below is OPTIONAL. If absent, we skip the load and let the
# app's own migrations create the schema on first connect.
SEED_DIR="/docker-entrypoint-initdb.d/seed"
UHIS_DUMP="${SEED_DIR}/uhis_starter.sql"
FHIR_DUMP="${SEED_DIR}/fhir_starter.sql"
REPORT_CORE_SCHEMA="${SEED_DIR}/report-core-schema.sql"
REPORT_REPORT_SCHEMA="${SEED_DIR}/report-report-schema.sql"

echo "UHIS Database: ${UHIS_DB}"
echo "FHIR Database: ${FHIR_DB}"
echo "Report Database: ${REPORT_DB}"
echo "PostgreSQL User: ${POSTGRES_USER}"
echo ""

# Function to check if database exists
database_exists() {
    psql -tAc "SELECT 1 FROM pg_database WHERE datname='$1'" -U "$POSTGRES_USER" postgres 2>/dev/null | grep -q 1
}

# Function to check if table exists in database
table_exists() {
    psql -tAc "SELECT 1 FROM information_schema.tables WHERE table_schema='public' AND table_name='$2'" -U "$POSTGRES_USER" "$1" 2>/dev/null | grep -q 1
}

# Optional seed file check. Seed dumps are not required — if absent we
# log once and let the app's own migrations populate the database on
# first connect. (See ./initdb-seed/README.md for the file naming
# convention this script expects.)
check_file_exists() {
    local file_path=$1
    local db_name=$2

    if [ ! -f "$file_path" ]; then
        echo "ℹ No seed file at $(basename ${file_path}) — ${db_name} will rely on application migrations."
        return 1
    else
        echo "✓ Found seed file: $(basename ${file_path})"
        return 0
    fi
}

# Create uhis_db database with owner postgres (if not exists)
if database_exists "$UHIS_DB"; then
    echo "Database ${UHIS_DB} already exists, skipping creation..."
else
    echo "Creating database: ${UHIS_DB}..."
    psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname postgres <<-EOSQL || true
        CREATE DATABASE ${UHIS_DB} OWNER ${POSTGRES_USER};
EOSQL
    if database_exists "$UHIS_DB"; then
        echo "✓ Created database: ${UHIS_DB}"
    else
        echo "⚠ Failed to create database: ${UHIS_DB}"
    fi
fi

# Create fhir_db database with owner postgres (if not exists)
if database_exists "$FHIR_DB"; then
    echo "Database ${FHIR_DB} already exists, skipping creation..."
else
    echo "Creating database: ${FHIR_DB}..."
    psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname postgres <<-EOSQL || true
        CREATE DATABASE ${FHIR_DB} OWNER ${POSTGRES_USER};
EOSQL
    if database_exists "$FHIR_DB"; then
        echo "✓ Created database: ${FHIR_DB}"
    else
        echo "⚠ Failed to create database: ${FHIR_DB}"
    fi
fi

# Create report_db database with owner postgres (if not exists)
if database_exists "$REPORT_DB"; then
    echo "Database ${REPORT_DB} already exists, skipping creation..."
else
    echo "Creating database: ${REPORT_DB}..."
    psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname postgres <<-EOSQL || true
        CREATE DATABASE ${REPORT_DB} OWNER ${POSTGRES_USER};
EOSQL
    if database_exists "$REPORT_DB"; then
        echo "✓ Created database: ${REPORT_DB}"
    else
        echo "⚠ Failed to create database: ${REPORT_DB}"
    fi
fi

# Import uhis_db dump if file exists and database is empty
echo ""
if check_file_exists "$UHIS_DUMP" "$UHIS_DB"; then
    # Check if database has tables (specifically check for 'user' table)
    if table_exists "$UHIS_DB" "user"; then
        echo "⚠ Database ${UHIS_DB} already contains tables, skipping import"
        echo "  To re-import, drop the database first or manually import the dump"
    else
        echo "Importing $(basename ${UHIS_DUMP}) into ${UHIS_DB}..."
        if psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname "$UHIS_DB" -f "$UHIS_DUMP" > /tmp/uhis_import.log 2>&1; then
            echo "✓ Successfully imported $(basename ${UHIS_DUMP}) into ${UHIS_DB}"
        else
            echo "⚠ Import completed with warnings/errors. Check logs for details."
            echo "  Last few lines:"
            tail -5 /tmp/uhis_import.log | grep -v "^NOTICE:" | grep -v "^WARNING:" || true
        fi
    fi
else
    echo "⚠ Skipping import for ${UHIS_DB} - dump file not found"
fi

# Import fhir_db dump if file exists and database is empty
# COMMENTED OUT: FHIR database import disabled
# echo ""
# if check_file_exists "$FHIR_DUMP" "$FHIR_DB"; then
#     # Check if database has any tables
#     TABLE_COUNT=$(psql -tAc "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='public'" -U "$POSTGRES_USER" "$FHIR_DB" 2>/dev/null || echo "0")
#     if [ "$TABLE_COUNT" -gt 0 ]; then
#         echo "⚠ Database ${FHIR_DB} already contains ${TABLE_COUNT} table(s), skipping import"
#         echo "  To re-import, drop the database first or manually import the dump"
#     else
#         echo "Importing $(basename ${FHIR_DUMP}) into ${FHIR_DB}..."
#         if psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname "$FHIR_DB" -f "$FHIR_DUMP" > /tmp/fhir_import.log 2>&1; then
#             echo "✓ Successfully imported $(basename ${FHIR_DUMP}) into ${FHIR_DB}"
#         else
#             echo "⚠ Import completed with warnings/errors. Check logs for details."
#             echo "  Last few lines:"
#             tail -5 /tmp/fhir_import.log | grep -v "^NOTICE:" | grep -v "^WARNING:" || true
#         fi
#     fi
# else
#     echo "⚠ Skipping import for ${FHIR_DB} - dump file not found"
# fi

# Load report_db schemas (core + report) from report-etl SQL files.
# Each file is idempotent at the schema level (CREATE SCHEMA IF NOT EXISTS),
# but CREATE TABLE statements are not — so we only load when the target
# schema has no tables yet.
echo ""
load_report_schema() {
    local file_path=$1
    local schema_name=$2

    if [ ! -f "$file_path" ]; then
        echo "⚠ Skipping ${schema_name} schema for ${REPORT_DB} - file not found: $(basename ${file_path})"
        return
    fi

    local table_count
    table_count=$(psql -tAc "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='${schema_name}'" -U "$POSTGRES_USER" "$REPORT_DB" 2>/dev/null || echo "0")
    if [ "$table_count" -gt 0 ]; then
        echo "⚠ Schema ${schema_name} in ${REPORT_DB} already has ${table_count} table(s), skipping import of $(basename ${file_path})"
        return
    fi

    # Ensure the schema exists before loading the .sql file. report-schema.sql in
    # particular only has CREATE TABLE report.* statements and assumes the schema
    # already exists (upstream apply_schemas.sh creates it explicitly).
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$REPORT_DB" -c "CREATE SCHEMA IF NOT EXISTS ${schema_name};" >/dev/null 2>&1 || true

    echo "Importing $(basename ${file_path}) into ${REPORT_DB}..."
    if psql -v ON_ERROR_STOP=0 --username "$POSTGRES_USER" --dbname "$REPORT_DB" -f "$file_path" > "/tmp/report_${schema_name}_import.log" 2>&1; then
        echo "✓ Successfully imported $(basename ${file_path}) into ${REPORT_DB}"
    else
        echo "⚠ Import completed with warnings/errors. Last few lines:"
        tail -5 "/tmp/report_${schema_name}_import.log" | grep -v "^NOTICE:" | grep -v "^WARNING:" || true
    fi
}

load_report_schema "$REPORT_CORE_SCHEMA" "core"
load_report_schema "$REPORT_REPORT_SCHEMA" "report"

echo ""
echo "=========================================="
echo "Database initialization completed!"
echo "=========================================="
