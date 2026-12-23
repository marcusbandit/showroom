#!/usr/bin/env bash
# Compile the Kotlin and print the errors, only those in the named files when any are given.
# Usage: scripts/check.sh [File.kt ...]
set -uo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
export SHOWROOM_DAEMON=1
lock="${SHOWROOM_BUILD_LOCK:-build/check.lock}"
log="build/check-$$.log"
flock -o "$lock" scripts/build.sh :app:compileDebugKotlin >"$log" 2>&1
code=$?
errors="$(grep '^e: ' "$log" | sed -E 's|^e: file://.*/showroom/([A-Za-z]+/)?([A-Za-z]+\.kt)|\2|')"
if [ $# -gt 0 ]; then
  others="$(grep -vFf <(printf '%s\n' "$@") <<<"$errors" | grep -c . || true)"
  errors="$(grep -Ff <(printf '%s:\n' "$@") <<<"$errors" || true)"
  echo "$others errors in other files"
fi
if [ $code -ne 0 ] && [ -z "$(grep '^e: ' "$log")" ]; then
  grep -A12 'What went wrong' "$log" | head -30
fi
rm -f "$log"
if [ -n "$errors" ]; then printf '%s\n' "$errors"; exit 1; fi
echo "no errors${*:+ in $*}"
