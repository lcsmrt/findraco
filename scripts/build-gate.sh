#!/usr/bin/env bash
# Build gate for the whole monorepo: compile + static checks of every Java app, lint + build of every web.
# Works on the layout before and after the move to <app>/api and <app>/web.
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-$HOME/.jdks/jdk-25.0.5+8}"
mvn_args=(-B -q verify -DskipITs -Dsurefire.skip=true)
if [ -f pom.xml ]; then
  ./mvnw "${mvn_args[@]}"
else
  for dir in backend findraco/api daruma/api account/api; do
    if [ -f "$dir/pom.xml" ]; then (cd "$dir" && ./mvnw "${mvn_args[@]}"); fi
  done
fi
for web in frontend daruma-web findraco/web daruma/web account/web; do
  if [ -f "$web/package.json" ]; then (cd "$web" && pnpm run lint && pnpm run build); fi
done
