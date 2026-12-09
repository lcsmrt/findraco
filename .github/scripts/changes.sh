#!/usr/bin/env bash
# Decides which apps and which jobs a change reaches. Reads the changed file names, one per line, on stdin and
# prints `name=true|false` lines. `--all` ignores stdin and selects everything (no usable base to diff from).
#
#   findraco_api  findraco_web  daruma_api  daruma_web  account_api  account_web   the test jobs of each half of each app
#   findraco      daruma        account                                            the app as a whole: its jobs and its deploy
#
# Docs touch no app. A file of an app reaches that app only. A library or the parent build reaches every Java app,
# the shared lockfile and workspace every web, and anything else (this workflow, scripts, root config) may reach
# anything, so it selects everything.
set -euo pipefail

findraco_api=false
findraco_web=false
daruma_api=false
daruma_web=false
account_api=false
account_web=false

all() {
  findraco_api=true
  findraco_web=true
  daruma_api=true
  daruma_web=true
  account_api=true
  account_web=true
}

java_apps() {
  findraco_api=true
  daruma_api=true
  account_api=true
}

web_apps() {
  findraco_web=true
  daruma_web=true
  account_web=true
}

if [[ "${1:-}" == "--all" ]]; then
  all
else
  while IFS= read -r file; do
    case "$file" in
      "" | .specs/* | .claude/* | *.md) ;;
      findraco/api/*) findraco_api=true ;;
      findraco/web/*) findraco_web=true ;;
      daruma/api/*) daruma_api=true ;;
      daruma/web/*) daruma_web=true ;;
      account/api/*) account_api=true ;;
      account/web/*) account_web=true ;;
      deploy/findraco/*) findraco_api=true findraco_web=true ;;
      deploy/daruma/*) daruma_api=true daruma_web=true ;;
      deploy/account/*) account_api=true account_web=true ;;
      libs/* | pom.xml | .mvn/* | mvnw | mvnw.cmd) java_apps ;;
      pnpm-lock.yaml | pnpm-workspace.yaml | package.json) web_apps ;;
      *) all ;;
    esac
  done
fi

findraco=false
daruma=false
account=false
if [[ "$findraco_api" == true || "$findraco_web" == true ]]; then findraco=true; fi
if [[ "$daruma_api" == true || "$daruma_web" == true ]]; then daruma=true; fi
if [[ "$account_api" == true || "$account_web" == true ]]; then account=true; fi

echo "findraco=$findraco"
echo "daruma=$daruma"
echo "account=$account"
echo "findraco_api=$findraco_api"
echo "findraco_web=$findraco_web"
echo "daruma_api=$daruma_api"
echo "daruma_web=$daruma_web"
echo "account_api=$account_api"
echo "account_web=$account_web"
