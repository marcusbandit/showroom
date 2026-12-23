#!/usr/bin/env bash
# Run Gradle inside a hard memory cap so a build can never take the machine down.
# Usage: scripts/build.sh :app:assembleDebug   (any gradle args)
# SHOWROOM_DAEMON=1 keeps the daemon, inside the same cap, for a round of quick rebuilds.
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk}"
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"

daemon=--no-daemon
[ "${SHOWROOM_DAEMON:-0}" = 1 ] && daemon=--daemon

MIN_FREE_MB=3000
avail=$(awk '/MemAvailable/ {print int($2/1024)}' /proc/meminfo)
if (( avail < MIN_FREE_MB )) && [ "$daemon" = --no-daemon ]; then
  echo "build.sh: only ${avail} MB available (< ${MIN_FREE_MB} MB). Close something first." >&2
  exit 1
fi

exec systemd-run --user --scope -q \
  -p MemoryMax=4800M -p MemorySwapMax=0 -p CPUQuota=800% \
  ./gradlew "$daemon" --console=plain "$@"
