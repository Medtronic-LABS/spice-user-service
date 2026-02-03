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
POSTGRES_USER="${POSTGRES_USER:-postgres}"

# SQL dump file paths - mounted from docker-entrypoint-initdb.d
# Docker automatically mounts files from /docker-entrypoint-initdb.d
UHIS_DUMP="/docker-entrypoint-initdb.d/sl_spice.sql"
FHIR_DUMP="/docker-entrypoint-initdb.d/sl_fhir.sql"

echo "UHIS Database: ${UHIS_DB}"
echo "FHIR Database: ${FHIR_DB}"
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

# Function to check if file exists and notify user
check_file_exists() {
    local file_path=$1
    local db_name=$2
    
    if [ ! -f "$file_path" ]; then
        echo "=========================================="
        echo "⚠ WARNING: SQL dump file not found!"
        echo "=========================================="
        echo "Expected file: ${file_path}"
        echo "Database: ${db_name}"
        echo ""
        echo "Please ensure the SQL dump file exists in:"
        echo "  ${PROJECT_PATH}/"
        echo ""
        echo "The database ${db_name} will be created but not populated."
        echo "You can manually import the dump later using:"
        echo "  docker exec -i mypostgres psql -U ${POSTGRES_USER} -d ${db_name} < ${PROJECT_PATH}/sl_spice.sql"
        echo "=========================================="
        return 1
    else
        echo "✓ Found SQL dump: $(basename ${file_path})"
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

echo ""
echo "=========================================="
echo "Database initialization completed!"
echo "=========================================="
