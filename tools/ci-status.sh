#!/usr/bin/env bash
# Waits for the GitHub Actions run of the current HEAD on main and prints its conclusion.
# On failure prints the error annotations. Exit 0 only on success.
set -uo pipefail
REPO=CatalinRusu91/calculator-greutate
API=https://api.github.com/repos/$REPO
SHA=$(git rev-parse HEAD)
REF=${1:-main}
for _ in $(seq 1 45); do
  J=$(curl -s "$API/actions/runs?per_page=10")
  R=$(python3 -c '
import json,sys
sha,ref=sys.argv[1],sys.argv[2]
runs=[r for r in json.loads(sys.stdin.read()).get("workflow_runs",[]) if r["head_sha"]==sha and r["head_branch"]==ref]
if not runs: print("none"); sys.exit()
r=runs[0]; print(r["status"], r.get("conclusion"), r["check_suite_url"], r["html_url"])
' "$SHA" "$REF" <<<"$J")
  set -- $R
  if [ "$1" = "completed" ]; then
    echo "conclusion: $2  ($4)"
    if [ "$2" = "success" ]; then exit 0; fi
    curl -s "$3/check-runs" | python3 -c '
import json,sys,urllib.request
for cr in json.load(sys.stdin)["check_runs"]:
    for a in json.load(urllib.request.urlopen(cr["url"]+"/annotations")):
        print(a["message"])
'
    exit 1
  fi
  sleep 20
done
echo "timeout waiting for CI"; exit 2
