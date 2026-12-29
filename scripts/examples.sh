#!/usr/bin/env bash
# Write every example out into examples/, where agents read them, and see that they compile.
# Usage: scripts/examples.sh     after a change to anything in elements/, Sample.kt or Kit.kt
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p examples
WRITE_EXAMPLES=1 scripts/build.sh :app:testDebugUnitTest --tests '*SourceTest*' --rerun
scripts/build.sh :app:compileDebugKotlin -Pexamples
