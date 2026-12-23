#!/bin/sh
# Linux runner. Reserve the last minute of a ten-minute job for cleanup.
set -eu
cd "$(dirname "$0")"
unset DVM_DB_URL DVM_DB_USERNAME DVM_DB_PASSWORD DVM_MIGRATION_USERNAME DVM_MIGRATION_PASSWORD
timeout -k 3s 15s docker info --format '{{.ServerVersion}}'
export DVM_TEST_POSTGRES=true
exec timeout -k 10s 510s ./mvnw -B -ntp -DfailIfNoTests=true \
  '-Dtest=TestcontainersSmokeIT,FlywayTests#db03FirstRunAndRepeat+invalidMigrationStopsLocalStartup' test
