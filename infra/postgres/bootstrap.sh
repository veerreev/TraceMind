#!/bin/sh
set -eu

psql_admin() {
  PGPASSWORD="$POSTGRES_ADMIN_PASSWORD" psql -v ON_ERROR_STOP=1 \
    -h postgres -U "$POSTGRES_ADMIN_USER" -d postgres "$@"
}

sql_literal() {
  printf "%s" "$1" | sed "s/'/''/g"
}

create_role_if_missing() {
  role_name="$1"
  role_password="$2"
  role_name_literal=$(sql_literal "$role_name")
  role_password_literal=$(sql_literal "$role_password")
  exists=$(PGPASSWORD="$POSTGRES_ADMIN_PASSWORD" psql -At \
    -h postgres -U "$POSTGRES_ADMIN_USER" -d postgres \
    -c "SELECT 1 FROM pg_roles WHERE rolname = '$role_name_literal'")
  if [ "$exists" != "1" ]; then
    sql=$(PGPASSWORD="$POSTGRES_ADMIN_PASSWORD" psql -At \
      -h postgres -U "$POSTGRES_ADMIN_USER" -d postgres \
      -c "SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', '$role_name_literal', '$role_password_literal')")
    psql_admin -c "$sql"
  fi
}

create_database_if_missing() {
  database_name="$1"
  owner_name="$2"
  database_name_literal=$(sql_literal "$database_name")
  owner_name_literal=$(sql_literal "$owner_name")
  exists=$(PGPASSWORD="$POSTGRES_ADMIN_PASSWORD" psql -At \
    -h postgres -U "$POSTGRES_ADMIN_USER" -d postgres \
    -c "SELECT 1 FROM pg_database WHERE datname = '$database_name_literal'")
  if [ "$exists" != "1" ]; then
    sql=$(PGPASSWORD="$POSTGRES_ADMIN_PASSWORD" psql -At \
      -h postgres -U "$POSTGRES_ADMIN_USER" -d postgres \
      -c "SELECT format('CREATE DATABASE %I OWNER %I', '$database_name_literal', '$owner_name_literal')")
    psql_admin -c "$sql"
  fi
  psql_admin -c "REVOKE CONNECT ON DATABASE \"$database_name\" FROM PUBLIC"
  psql_admin -c "GRANT CONNECT ON DATABASE \"$database_name\" TO \"$owner_name\""
}

create_role_if_missing "$INVENTORY_DB_USERNAME" "$INVENTORY_DB_PASSWORD"
create_role_if_missing "$ORDER_DB_USERNAME" "$ORDER_DB_PASSWORD"
create_database_if_missing inventory_db "$INVENTORY_DB_USERNAME"
create_database_if_missing order_db "$ORDER_DB_USERNAME"
