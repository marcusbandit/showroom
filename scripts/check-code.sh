#!/usr/bin/env bash
# Compile the code that every example hands out when it is held.
# Usage: scripts/check-code.sh
set -euo pipefail
cd "$(dirname "$0")/.."
scripts/build.sh :app:testDebugUnitTest --tests '*SourceTest*'
scripts/build.sh :app:compileDebugKotlin -Pexamples
