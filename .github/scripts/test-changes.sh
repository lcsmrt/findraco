#!/usr/bin/env bash
# Feeds sample diffs to the change detection CI runs (changes.sh) and fails on any wrong selection.
set -euo pipefail
cd "$(dirname "$0")"

failures=0

# expect "<name of the case>" "<changed files, one per line>" "<expected lines, space separated>"
expect() {
  local name=$1 files=$2 expected=$3
  local actual
  actual=$(printf '%s\n' "$files" | ./changes.sh | sort | tr '\n' ' ')
  expected=$(printf '%s\n' $expected | sort | tr '\n' ' ')
  if [[ "$actual" != "$expected" ]]; then
    echo "FAIL $name"
    echo "  expected: $expected"
    echo "  actual:   $actual"
    failures=$((failures + 1))
  else
    echo "ok   $name"
  fi
}

expect "only daruma/ selects only daruma" \
  $'daruma/api/src/main/java/com/lcs/daruma/DarumaApplication.java\ndaruma/web/src/App.tsx' \
  "findraco=false daruma=true findraco_api=false findraco_web=false daruma_api=true daruma_web=true account=false account_api=false account_web=false"

expect "only findraco/ selects only findraco" \
  $'findraco/web/src/main.tsx' \
  "findraco=true daruma=false findraco_api=false findraco_web=true daruma_api=false daruma_web=false account=false account_api=false account_web=false"

expect "a daruma api file selects no web" \
  $'daruma/api/pom.xml' \
  "findraco=false daruma=true findraco_api=false findraco_web=false daruma_api=true daruma_web=false account=false account_api=false account_web=false"

expect "libs/ selects every Java app and no web" \
  $'libs/bff-session/src/main/java/Session.java' \
  "findraco=true daruma=true findraco_api=true findraco_web=false daruma_api=true daruma_web=false account=true account_api=true account_web=false"

expect "the root pom selects every Java app and no web" \
  $'pom.xml' \
  "findraco=true daruma=true findraco_api=true findraco_web=false daruma_api=true daruma_web=false account=true account_api=true account_web=false"

expect "the lockfile selects every web and no API" \
  $'pnpm-lock.yaml' \
  "findraco=true daruma=true findraco_api=false findraco_web=true daruma_api=false daruma_web=true account=true account_api=false account_web=true"

expect "a deploy file selects its own app only" \
  $'deploy/daruma/compose.yml' \
  "findraco=false daruma=true findraco_api=false findraco_web=false daruma_api=true daruma_web=true account=false account_api=false account_web=false"

expect "docs select nothing" \
  $'README.md\n.specs/features/x/spec.md\n.claude/skills/y/SKILL.md' \
  "findraco=false daruma=false findraco_api=false findraco_web=false daruma_api=false daruma_web=false account=false account_api=false account_web=false"

expect "an unknown root file selects everything" \
  $'.github/workflows/ci.yml' \
  "findraco=true daruma=true findraco_api=true findraco_web=true daruma_api=true daruma_web=true account=true account_api=true account_web=true"

expect "only account/ selects only account" \
  $'account/api/src/main/java/com/lcs/account/AccountApplication.java\naccount/web/src/index.tsx' \
  "findraco=false daruma=false account=true findraco_api=false findraco_web=false daruma_api=false daruma_web=false account_api=true account_web=true"

expect "account's deploy file selects only account" \
  $'deploy/account/compose.yml' \
  "findraco=false daruma=false account=true findraco_api=false findraco_web=false daruma_api=false daruma_web=false account_api=true account_web=true"

expect "a mixed diff selects the union" \
  $'daruma/web/src/App.tsx\nfindraco/api/pom.xml\nREADME.md' \
  "findraco=true daruma=true findraco_api=true findraco_web=false daruma_api=false daruma_web=true account=false account_api=false account_web=false"

actual=$(./changes.sh --all </dev/null | sort | tr '\n' ' ')
all_true=$(printf '%s\n' findraco=true daruma=true account=true findraco_api=true findraco_web=true daruma_api=true daruma_web=true account_api=true account_web=true | sort | tr '\n' ' ')
if [[ "$actual" != "$all_true" ]]; then
  echo "FAIL --all selects everything"
  echo "  actual: $actual"
  failures=$((failures + 1))
else
  echo "ok   --all selects everything"
fi

if [[ "$failures" -ne 0 ]]; then
  echo "$failures case(s) failed"
  exit 1
fi
