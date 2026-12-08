#!/usr/bin/env bash
# Documents (and lets you reproduce) exactly how PortableConsole-Update.zip
# is built: a flat zip of the project root, excluding build artifacts,
# version control internals, and anything secret.
#
# This is run from the development side (not needed on your phone) each time
# an update is prepared, so you can see there's no hidden step.
set -euo pipefail

cd "$(dirname "$0")/.."   # repo root

OUT="PortableConsole-Update.zip"
rm -f "$OUT"

zip -r "$OUT" . \
  -x ".git/*" \
  -x "build/*" "*/build/*" \
  -x ".gradle/*" \
  -x "local.properties" \
  -x "*.keystore" "*.jks" \
  -x "*secret*" "*.env" \
  -x "*.apk" "*.aab" \
  -x "$OUT"

echo "Created $OUT"
unzip -l "$OUT" | tail -n 5
