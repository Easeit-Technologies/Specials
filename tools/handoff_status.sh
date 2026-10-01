#!/usr/bin/env bash
# Prints the live state of the repo for a handoff: branch, uncommitted work, unpushed commits,
# bundle versions and the latest iteration file. Read-only.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== Branch"
git rev-parse --abbrev-ref HEAD
git log -1 --format='%h %ad %s' --date=short

echo
echo "== Uncommitted"
git status --short || true

echo
echo "== Unpushed (vs origin/master)"
if git rev-parse --verify -q origin/master >/dev/null; then
  ahead=$(git rev-list --count origin/master..HEAD)
  echo "$ahead commit(s) ahead of origin/master"
  [ "$ahead" -gt 0 ] && echo "Push before switching machines: git push origin master"
else
  echo "no origin/master"
fi

echo
echo "== Bundle versions"
for f in bundles/*/bundle.json; do
  python3 -c "import json,sys; b=json.load(open(sys.argv[1])); print(f\"{b['id']:<16} {b['version']}\")" "$f"
done

echo
echo "== Latest iteration"
ls PROJECT_HANDOFF/iterations | grep -E '^[0-9]{3}-' | tail -1
grep -m1 -E '^- \*\*Status:\*\*' "PROJECT_HANDOFF/iterations/$(ls PROJECT_HANDOFF/iterations | grep -E '^[0-9]{3}-' | tail -1)" || true
