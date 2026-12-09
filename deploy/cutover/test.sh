#!/usr/bin/env bash
# Runs cutover.sh against a throwaway Postgres seeded as production is before the cutover, and checks one outcome:
#
#   ./test.sh users      every copied user keeps id, e-mail and password hash; the next sign-up gets a fresh id;
#                        and the script refuses to run while findraco-api is up
#   ./test.sh daruma     every Daruma table keeps its row count in the new database; players name the account issuer
#   ./test.sh sessions   no pre-cutover session or grant reaches the new stack's stores; nothing was deleted
#   ./test.sh failures   a failed users or Daruma check leaves the targets as they were, and a rerun then succeeds
#
# The schemas are the apps' own migrations (findraco up to the cutover, the account's, Daruma's in findraco's database
# as role daruma), plus test/seed.sql.
set -euo pipefail
cd "$(dirname "$0")"
root=$(cd ../.. && pwd)
mode=${1:?usage: ./test.sh users|daruma|sessions|failures}
[[ "$mode" =~ ^(users|daruma|sessions|failures)$ ]] || { echo "usage: ./test.sh users|daruma|sessions|failures" >&2; exit 2; }

container=cutover-test-$$
issuer=https://account.example.test
work=$(mktemp -d)
cleanup() {
  docker rm -f "$container" > /dev/null 2>&1 || true
  rm -rf "$work"
}
trap cleanup EXIT

docker run -d --name "$container" -e POSTGRES_PASSWORD=postgres postgres:16-alpine > /dev/null
until docker exec "$container" pg_isready -U postgres -q 2> /dev/null; do sleep 1; done
sleep 2
until docker exec "$container" psql -U postgres -c 'SELECT 1' > /dev/null 2>&1; do sleep 1; done

psql_in() { docker exec -i "$container" psql -v ON_ERROR_STOP=1 -X -q -U postgres "$@"; }
value() { docker exec -i "$container" psql -v ON_ERROR_STOP=1 -X -A -t -q -U postgres -d "$1" -c "$2"; }
check() {
  if [[ "$2" == "$3" ]]; then
    echo "ok   $1"
  else
    echo "FAIL $1: expected '$3', got '$2'" >&2
    exit 1
  fi
}

# findraco's database before the cutover: its migrations up to V36 (V37 comes with the account's findraco), and
# Daruma's schema in it as role daruma, as daruma/api/scripts/daruma-roles.sql set it up.
psql_in -c "CREATE DATABASE findraco"
for migration in $(ls "$root"/findraco/api/src/main/resources/db/migration/V*.sql | sort -V); do
  [[ "$(basename "$migration")" == V37__* ]] && break
  psql_in -d findraco < "$migration"
done
psql_in -d findraco -c "CREATE ROLE daruma LOGIN PASSWORD 'daruma'; CREATE SCHEMA daruma AUTHORIZATION daruma"
for migration in $(ls "$root"/daruma/api/src/main/resources/db/daruma/V*.sql | sort -V); do
  [[ "$(basename "$migration")" == V6__* ]] && break
  { echo "SET ROLE daruma; SET search_path TO daruma;"; cat "$migration"; } | psql_in -d findraco
done
psql_in -d findraco < test/seed.sql

# The account as step 3 left it: its own database and role, migrated, unused.
psql_in -c "CREATE ROLE account LOGIN PASSWORD 'account'" -c "CREATE DATABASE account OWNER account"
{ echo "SET ROLE account;"; cat "$root"/account/api/src/main/resources/db/migration/V*.sql; } | psql_in -d account

# Daruma's own database, from its script.
psql_in -v daruma_password=daruma -d postgres < "$root"/daruma/api/scripts/daruma-database.sql > /dev/null

run_cutover() {
  FINDRACO_DB=findraco ACCOUNT_ISSUER=$issuer \
    PSQL="docker exec -i $container psql -U postgres" PG_DUMP="${PG_DUMP:-docker exec -i $container pg_dump -U postgres}" \
    DOCKER="$1" ./cutover.sh
}

# Stands in for `docker` on a VPS where the apps are stopped, or where findraco-api still runs.
printf '#!/bin/sh\nexit 0\n' > "$work/stopped" && chmod +x "$work/stopped"
printf '#!/bin/sh\necho postgres\necho findraco-api\n' > "$work/running" && chmod +x "$work/running"

# pg_dump with one night_facts row lost on the way, so the restored table has fewer rows than the source.
printf '#!/bin/sh\ndocker exec -i %s pg_dump -U postgres "$@" | awk %s\n' "$container" \
  "'skip { skip = 0; next } /^COPY daruma.night_facts / { skip = 1 } { print }'" > "$work/short-dump"
chmod +x "$work/short-dump"

case "$mode" in
  failures)
    # An e-mail with a space and capitals: the copy normalises it, and the digest must compare the normalised source.
    value findraco "UPDATE users SET email = ' Bruno@Example.com' WHERE name = 'Bruno'" > /dev/null
    psql_in -d account -c "CREATE FUNCTION corrupt() RETURNS trigger LANGUAGE plpgsql AS
      \$\$ BEGIN NEW.password_hash := 'tampered'; RETURN NEW; END \$\$" \
      -c "CREATE TRIGGER corrupt BEFORE INSERT ON users FOR EACH ROW EXECUTE FUNCTION corrupt()"
    if run_cutover "$work/stopped" > "$work/bad-users.log" 2>&1; then
      echo "FAIL a user copy that differs was accepted" >&2
      exit 1
    fi
    check "the mismatch is reported" "$(grep -c 'the copied users differ' "$work/bad-users.log")" 1
    check "the differing rows are listed" "$(grep -c 'users that differ' "$work/bad-users.log")" 1
    check "a mismatching user copy leaves the account empty" "$(value account 'SELECT count(*) FROM users')" 0
    psql_in -d account -c "DROP TRIGGER corrupt ON users"

    PG_DUMP="$work/short-dump" run_cutover "$work/stopped" > "$work/bad-daruma.log" 2>&1 \
      && { echo "FAIL a Daruma restore that differs was accepted" >&2; exit 1; }
    check "the Daruma mismatch is reported" "$(grep -c 'dropped schema daruma' "$work/bad-daruma.log")" 1
    check "a mismatching Daruma restore leaves the new database without the schema" \
      "$(value daruma "SELECT count(*) FROM pg_namespace WHERE nspname = 'daruma'")" 0
    check "the users of that run are taken back" "$(value account 'SELECT count(*) FROM users')" 0
    check "findraco's daruma schema is untouched" "$(value findraco 'SELECT count(*) FROM daruma.night_facts')" 6

    run_cutover "$work/stopped" > "$work/retry.log"
    check "the rerun copies the users, normalised" \
      "$(value account "SELECT string_agg(email, ',' ORDER BY id) FROM users")" \
      "ana@example.com,bruno@example.com,carla@example.com"
    check "the rerun restores Daruma" "$(value daruma 'SELECT count(*) FROM daruma.night_facts')" 6
    ;;
  users)
    if run_cutover "$work/running" > "$work/refused.log" 2>&1; then
      echo "FAIL the cutover ran while findraco-api was up" >&2
      exit 1
    fi
    check "refuses while findraco-api runs" "$(grep -c 'findraco-api is running' "$work/refused.log")" 1
    check "nothing copied when refused" "$(value account 'SELECT count(*) FROM users')" 0

    run_cutover "$work/stopped" > "$work/cutover.log"
    check "same users" \
      "$(value account "SELECT string_agg(id || ' ' || email || ' ' || password_hash, ',' ORDER BY id) FROM users")" \
      "$(value findraco "SELECT string_agg(id || ' ' || email || ' ' || password, ',' ORDER BY id) FROM users")"
    check "names kept" "$(value account "SELECT string_agg(name, ',' ORDER BY id) FROM users")" "Ana,Bruno,Carla"
    check "the next sign-up gets a fresh id" \
      "$(value account "INSERT INTO users (email, name, password_hash, created_at)
                        VALUES ('new@example.com', 'New', 'x', now()) RETURNING id")" 10
    if run_cutover "$work/stopped" > "$work/again.log" 2>&1; then
      echo "FAIL a second run was not refused" >&2
      exit 1
    fi
    check "a second run is refused" "$(grep -c 'already has users' "$work/again.log")" 1
    ;;
  daruma)
    run_cutover "$work/stopped" > "$work/cutover.log"
    tables=$(value findraco "SELECT string_agg(table_name, ' ' ORDER BY table_name) FROM information_schema.tables
                             WHERE table_schema = 'daruma' AND table_type = 'BASE TABLE'")
    check "every table moved" \
      "$(value daruma "SELECT string_agg(table_name, ' ' ORDER BY table_name) FROM information_schema.tables
                       WHERE table_schema = 'daruma' AND table_type = 'BASE TABLE'")" "$tables"
    for table in $tables; do
      check "rows of $table" "$(value daruma "SELECT count(*) FROM daruma.$table")" \
        "$(value findraco "SELECT count(*) FROM daruma.$table")"
    done
    check "players seeded" "$(value daruma 'SELECT count(*) FROM daruma.players')" 2
    check "nights seeded" "$(value daruma 'SELECT count(*) FROM daruma.night_facts')" 6
    check "players name the account" \
      "$(value daruma "SELECT string_agg(DISTINCT issuer, ',') FROM daruma.players")" "$issuer"
    check "subjects kept" "$(value daruma "SELECT string_agg(subject, ',' ORDER BY subject) FROM daruma.players")" "1,9"
    check "Flyway history kept" \
      "$(value daruma "SELECT max(version::int) FROM daruma.flyway_schema_history WHERE success")" 5
    check "role daruma owns its tables" \
      "$(value daruma "SELECT string_agg(DISTINCT tableowner, ',') FROM pg_tables WHERE schemaname = 'daruma'")" daruma
    ;;
  sessions)
    run_cutover "$work/stopped" > "$work/cutover.log"
    check "no account session" "$(value account 'SELECT count(*) FROM spring_session')" 0
    check "no connector grant at the account" "$(value account 'SELECT count(*) FROM oauth2_authorization')" 0
    check "no consent at the account" "$(value account 'SELECT count(*) FROM oauth2_authorization_consent')" 0
    check "no session reaches Daruma's database" \
      "$(value daruma "SELECT count(*) FROM pg_tables WHERE tablename IN ('user_sessions', 'oauth2_authorization')
                       OR tablename LIKE 'spring_session%'")" 0
    check "old sessions stay in findraco untouched" "$(value findraco 'SELECT count(*) FROM user_sessions')" 2
    check "old grant stays in findraco untouched" "$(value findraco 'SELECT count(*) FROM oauth2_authorization')" 1
    check "findraco's users untouched" "$(value findraco 'SELECT count(*) FROM users')" 3
    check "findraco's daruma schema untouched" "$(value findraco 'SELECT count(*) FROM daruma.players')" 2
    ;;
esac
echo "cutover $mode: passed"
