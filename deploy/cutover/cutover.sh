#!/usr/bin/env bash
# Cutover step 4 (DEPLOY.md, "Central account cutover"): moves identity to the account and Daruma to its own database.
#
#   1. Refuses to run while findraco-api or daruma-api is running (the data must be frozen).
#   2. Copies findraco's users into the account's (same ids, e-mails, names and password hashes) in one transaction,
#      then compares the row counts and a digest of every (id, e-mail, hash).
#   3. Advances the account's users sequence past the copied ids, so the next sign-up gets a fresh one.
#   4. Dumps schema `daruma` of findraco's database into Daruma's own database (Flyway history included) and compares
#      the row count of every table.
#   5. Rewrites players.issuer in Daruma's database to the account's issuer, so every player keeps their records.
#
# It deletes nothing: findraco's users, sessions and OAuth tables and the `daruma` schema stay where they are until the
# contract step, so redeploying the previous images rolls everything back. It copies no session and no authorization,
# so every pre-cutover session and connector grant is invalid afterwards. A second run after a success refuses, since
# the account already has users. A failed check undoes what the run did (the users copy is one transaction; a Daruma
# count mismatch drops the restored schema from Daruma's database and empties the account's users), so rerun it.
#
# Environment:
#   FINDRACO_DB      findraco's database (required)
#   ACCOUNT_ISSUER   the account's public origin, exactly as ACCOUNT_URL (required), e.g. https://account.lcsmrt.com
#   ACCOUNT_DB       the account's database (default account)
#   DARUMA_DB        Daruma's database (default daruma; create it first with daruma/api/scripts/daruma-database.sql)
#   PSQL             how to run psql as a superuser (default: docker exec -i postgres psql -U postgres)
#   PG_DUMP          how to run pg_dump as a superuser (default: docker exec -i postgres pg_dump -U postgres)
#   DOCKER           the docker command that sees the app containers (default docker)
set -euo pipefail

: "${FINDRACO_DB:?set FINDRACO_DB to findraco's database}"
: "${ACCOUNT_ISSUER:?set ACCOUNT_ISSUER to the account's public origin (ACCOUNT_URL)}"
ACCOUNT_DB=${ACCOUNT_DB:-account}
DARUMA_DB=${DARUMA_DB:-daruma}
read -r -a PSQL_CMD <<< "${PSQL:-docker exec -i postgres psql -U postgres}"
read -r -a PG_DUMP_CMD <<< "${PG_DUMP:-docker exec -i postgres pg_dump -U postgres}"
read -r -a DOCKER_CMD <<< "${DOCKER:-docker}"

fail() {
  echo "cutover: $*" >&2
  exit 1
}

# One value from one database.
query() {
  "${PSQL_CMD[@]}" -v ON_ERROR_STOP=1 -X -A -t -q -d "$1" -c "$2"
}

[[ "$ACCOUNT_ISSUER" =~ ^https?://[^/]+$ ]] \
  || fail "ACCOUNT_ISSUER must be an origin with no path or trailing slash, as ACCOUNT_URL: $ACCOUNT_ISSUER"

echo "== 1. The apps are stopped"
running=$("${DOCKER_CMD[@]}" ps --format '{{.Names}}')
for app in findraco-api daruma-api; do
  if grep -qx "$app" <<< "$running"; then
    fail "$app is running; stop it first (docker stop $app)"
  fi
done
echo "findraco-api and daruma-api are stopped"

[[ "$(query "$ACCOUNT_DB" "SELECT count(*) FROM users")" == 0 ]] \
  || fail "the account already has users: the cutover ran before, or the account was used"
[[ -z "$(query "$DARUMA_DB" "SELECT 1 FROM pg_namespace WHERE nspname = 'daruma'")" ]] \
  || fail "$DARUMA_DB already has schema daruma: the cutover ran before"
[[ "$(query "$FINDRACO_DB" "SELECT count(*) FROM users WHERE password IS NULL")" == 0 ]] \
  || fail "findraco has users without a password; they cannot sign in at the account"

echo "== 2. Users to the account, with the id sequence"
# The account keeps e-mails trimmed and lower-case, so the source side of the digest is normalised the same way.
# The copy, the digest comparison and the sequence all run in ONE transaction: a difference rolls everything back.
digest="SELECT count(*) || ' ' || md5(coalesce(string_agg(id || ':' || EMAIL || ':' || HASH, E'\n' ORDER BY id), ''))"
source=$(query "$FINDRACO_DB" "$(sed -e 's/EMAIL/lower(btrim(email))/' -e 's/HASH/password/' <<< "$digest") FROM users")
copied_sql="$(sed -e 's/EMAIL/email/' -e 's/HASH/password_hash/' <<< "$digest") AS concat FROM users"
echo "findraco users (e-mails normalised): $source"
if ! {
  echo "CREATE TEMP TABLE incoming (LIKE users) ON COMMIT DROP;"
  echo "COPY incoming (id, email, name, password_hash, created_at) FROM STDIN;"
  "${PSQL_CMD[@]}" -v ON_ERROR_STOP=1 -X -q -d "$FINDRACO_DB" -c "COPY (
      SELECT id, lower(btrim(email)), coalesce(nullif(btrim(name), ''), split_part(email, '@', 1)), password, now()
      FROM users ORDER BY id) TO STDOUT"
  echo '\.'
  echo "INSERT INTO users (id, email, name, password_hash, created_at)
        SELECT id, email, name, password_hash, created_at FROM incoming;"
  echo "$copied_sql \\gset"
  echo "SELECT :'concat' = :'expected' AS same \\gset"
  echo '\if :same'
  echo "  SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT max(id) FROM users))
          WHERE EXISTS (SELECT 1 FROM users);"
  echo '\else'
  echo "  \\echo 'cutover: users that differ between findraco and the account (id, e-mail, hash):'"
  echo "  SELECT i.id AS source_id, u.id AS account_id, i.email AS source_email, u.email AS account_email,
                 i.password_hash = u.password_hash AS same_hash
          FROM incoming i FULL JOIN users u ON u.id = i.id
          WHERE u.id IS NULL OR i.id IS NULL OR u.email <> i.email OR u.password_hash <> i.password_hash;"
  echo "  DO \$\$ BEGIN RAISE EXCEPTION 'the copied users differ from findraco''s (count or digest)'; END \$\$;"
  echo '\endif'
} | "${PSQL_CMD[@]}" -v ON_ERROR_STOP=1 -v expected="$source" -X -q -1 -d "$ACCOUNT_DB" -f -; then
  fail "no user was copied: the account's users are as before (the copy was one transaction); nothing to clean up, run it again after fixing the cause"
fi
echo "account users:  $source"
echo "next id: $(query "$ACCOUNT_DB" "SELECT coalesce(max(id), 0) + 1 FROM users")"

echo "== 4. Schema daruma to its own database"
"${PG_DUMP_CMD[@]}" -d "$FINDRACO_DB" --schema=daruma \
  | "${PSQL_CMD[@]}" -v ON_ERROR_STOP=1 -X -q -1 -d "$DARUMA_DB" > /dev/null

tables=$(query "$FINDRACO_DB" "SELECT table_name FROM information_schema.tables
                               WHERE table_schema = 'daruma' AND table_type = 'BASE TABLE' ORDER BY 1")
mismatch=0
for table in $tables; do
  before=$(query "$FINDRACO_DB" "SELECT count(*) FROM daruma.\"$table\"")
  after=$(query "$DARUMA_DB" "SELECT count(*) FROM daruma.\"$table\"")
  printf '%-32s %8s %8s\n' "$table" "$before" "$after"
  [[ "$before" == "$after" ]] || mismatch=1
done
if [[ "$mismatch" != 0 ]]; then
  # Only the schema this run restored into Daruma's own database; findraco's database is never touched.
  query "$DARUMA_DB" "DROP SCHEMA daruma CASCADE" > /dev/null
  # Step 2 already committed the users, and a retry refuses an account that has them: take them back too.
  query "$ACCOUNT_DB" "DELETE FROM users; SELECT setval(pg_get_serial_sequence('users', 'id'), 1, false)" > /dev/null
  fail "a Daruma table has another row count in $DARUMA_DB: dropped schema daruma from $DARUMA_DB and emptied the account's users; findraco is untouched, run it again after fixing the cause"
fi

echo "== 5. Players to the account's issuer"
updated=$(printf "UPDATE daruma.players SET issuer = :'issuer';\n" \
  | "${PSQL_CMD[@]}" -v ON_ERROR_STOP=1 -X -d "$DARUMA_DB" -v issuer="$ACCOUNT_ISSUER" -f -)
echo "$updated (issuer $ACCOUNT_ISSUER)"

echo "== Done. Nothing was deleted; deploy findraco and Daruma on the account next (DEPLOY.md)."
