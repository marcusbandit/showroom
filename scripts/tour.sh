#!/usr/bin/env bash
# Open elements one after another on the running device and photograph each, or stop at the
# first crash. Without names it walks through all of them.
# Usage: scripts/tour.sh [--scroll N] [id ...]     pictures land in captures/tour/
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/device.sh
PKG=com.marcusrosado.showroom
scroll=0
[ "${1:-}" = --scroll ] && { scroll="$2"; shift 2; }
ids=("$@")
if [ ${#ids[@]} -eq 0 ]; then
  mapfile -t ids < <(grep -rhoE '^\s+name = "[^"]+"|(element|scene)\("[^"]+"' app/src/main/java \
    | grep -oE '"[^"]+"' | tr -d '"' | tr 'A-Z ' 'a-z-' | sort -u)
fi
mkdir -p captures/tour
read -r w h < <(adb shell wm size | tail -1 | grep -oE '[0-9]+x[0-9]+' | tr x ' ')
bad=0
for id in "${ids[@]}"; do
  adb logcat -b crash -c
  adb shell am start -n "$PKG/.MainActivity" --es open "$id" >/dev/null 2>&1
  sleep 1.8
  scripts/shot.sh "tour/$id-0" >/dev/null || true
  for ((i = 1; i <= scroll; i++)); do
    adb shell input swipe $((w * 7 / 10)) $((h * 8 / 10)) $((w * 7 / 10)) $((h * 2 / 10)) 350
    sleep 0.9
    scripts/shot.sh "tour/$id-$i" >/dev/null || true
  done
  if adb logcat -b crash -d | grep -q "$PKG"; then
    echo "CRASH $id"
    adb logcat -b crash -d | grep -E 'Exception|Error|at com.marcusrosado' | head -6
    bad=1
  fi
done
exit $bad
