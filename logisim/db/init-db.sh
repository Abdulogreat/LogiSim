#!/usr/bin/env bash
set -euo pipefail

DB_URL=${DB_URL:-"jdbc:postgresql://localhost:5432/logisimdb"}
DB_USER=${DB_USER:-abdullah}
DB_PASSWORD=${DB_PASSWORD:-12345}
SQL_FILE="$(dirname "$0")/../sql/schema.sql"

if ! command -v psql >/dev/null; then
  echo "psql is not installed or not in PATH. Install the PostgreSQL client and try again." >&2
  exit 1
fi

# Extract host, port, dbname from URL (very naive parsing)
# Expects jdbc:postgresql://host:port/dbname

regex='jdbc:postgresql://([^:/]+)(:([0-9]+))?/([^?]+)'
if [[ $DB_URL =~ $regex ]]; then
  host=${BASH_REMATCH[1]}
  port=${BASH_REMATCH[3]:-5432}
  dbname=${BASH_REMATCH[4]}
else
  echo "Unsupported DB_URL format: $DB_URL" >&2
  exit 1
fi

export PGPASSWORD="$DB_PASSWORD"

echo "Creating database (if missing) and applying schema to ${host}:${port}/${dbname} ..."

psql -h "$host" -p "$port" -U "$DB_USER" -d postgres -c "CREATE DATABASE \"$dbname\";" || true
psql -h "$host" -p "$port" -U "$DB_USER" -d "$dbname" -f "$SQL_FILE"

echo "Schema applied."
