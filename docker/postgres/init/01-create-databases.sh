#!/bin/bash

set -e

psql -v ON_ERROR_STOP=1 \
    --username "$POSTGRES_USER" \
    --dbname postgres \
    -v transaction_db="$TRANSACTION_DB" \
    -v authorization_db="$AUTHORIZATION_DB" <<'EOSQL'

CREATE DATABASE :"transaction_db";
CREATE DATABASE :"authorization_db";

EOSQL

echo "Databases successfully created."