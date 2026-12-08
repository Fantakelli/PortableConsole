#!/data/data/com.termux/files/usr/bin/bash
# Run this INSIDE Termux, from inside your cloned repository folder.
#
# Usage:
#   ./scripts/apply_update_android.sh /path/to/PortableConsole-Update.zip
#
# What it does, safely:
#   1. Refuses to run if the working tree has uncommitted changes you didn't
#      expect (so you don't silently lose something).
#   2. Deletes every file Git tracks EXCEPT secrets/user data (see EXCLUDE
#      patterns below) and .git itself.
#   3. Unzips the new archive flat into the repo root.
#   4. Shows you `git status` so you can review before committing.
#      It does NOT commit or push automatically — you confirm with your own
#      `git add -A && git commit && git push` after checking the diff.
set -euo pipefail

ZIP_PATH="${1:?Usage: $0 /path/to/PortableConsole-Update.zip}"

if [ ! -f "$ZIP_PATH" ]; then
  echo "ERROR: zip not found at $ZIP_PATH"
  exit 1
fi

if [ ! -d .git ]; then
  echo "ERROR: run this from the root of your cloned git repository."
  exit 1
fi

if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "ERROR: you have uncommitted changes. Commit or stash them first,"
  echo "so this script can't accidentally destroy work you haven't saved."
  exit 1
fi

# Never deleted, even though Git tracks them if present:
#   - .git/                 (version control itself)
#   - local.properties      (machine-local SDK path, never committed anyway)
#   - *.keystore / *.jks    (signing keys)
#   - any file matching *secret* or *.env
EXCLUDE_REGEX='^(\.git/|local\.properties$|.*\.keystore$|.*\.jks$|.*secret.*|.*\.env$)'

echo "Removing tracked files (except secrets/user data)..."
git ls-files -z | while IFS= read -r -d '' f; do
  if echo "$f" | grep -Eq "$EXCLUDE_REGEX"; then
    echo "  keeping: $f"
  else
    rm -f -- "$f"
  fi
done
# Clean up now-empty directories left behind (git doesn't track dirs directly)
find . -type d -empty -not -path './.git*' -delete 2>/dev/null || true

echo "Extracting $ZIP_PATH into repo root..."
unzip -oq "$ZIP_PATH" -d .

echo
echo "Done. Review before committing:"
git status
echo
echo "If this looks right:"
echo "  git add -A"
echo "  git commit -m \"Update to new version from PortableConsole-Update.zip\""
echo "  git push"
