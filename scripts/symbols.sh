#!/usr/bin/env bash
# Fetch the Material Symbols (rounded, 24 dp) that the source refers to and res/drawable lacks.
# R.drawable.sym_favorite is the outline, R.drawable.sym_favorite_fill the filled one.
# Usage: scripts/symbols.sh
set -euo pipefail
cd "$(dirname "$0")/.."
out=app/src/main/res/drawable
base=https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsrounded
missing=0
for ref in $(grep -rhoE 'drawable\.sym_[a-z0-9_]+' app/src/main/java | sed 's/drawable\.//' | sort -u); do
  file="$out/$ref.xml"
  [ -s "$file" ] && continue
  name="${ref#sym_}" style=default
  [[ "$name" == *_fill ]] && { name="${name%_fill}"; style=fill1; }
  if curl -sf --retry 2 -o "$file" "$base/$name/$style/24px.xml"; then
    # The icon takes its colour from the composable that draws it.
    sed -i 's/ *android:tint="[^"]*"//' "$file"
  else
    rm -f "$file"; echo "symbols.sh: no symbol named $name" >&2; missing=1
  fi
done
exit $missing
