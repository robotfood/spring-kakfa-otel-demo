#!/usr/bin/env bash
# Serve the production build and check what a real browser renders. Run `npm run build` first.
#   CHROME=<path>      Chrome or Chromium binary
#   SCREENSHOT=<file>  also save a screenshot
set -euo pipefail
cd "$(dirname "$0")/.."
chrome=${CHROME:-"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"}
root=dist/my-angular-app/browser
port=${E2E_PORT:-4399}
tmp=$(mktemp -d)
[ -f "$root/index.html" ] || { echo "FAIL: no build in $root"; exit 1; }

python3 -m http.server "$port" --bind 127.0.0.1 --directory "$root" >"$tmp/server.log" 2>&1 &
server=$!
trap 'kill $server 2>/dev/null || true; wait $server 2>/dev/null || true; rm -rf "$tmp"' EXIT
for _ in $(seq 50); do curl -sf "http://127.0.0.1:$port/" >/dev/null && break; sleep 0.2; done
kill -0 $server 2>/dev/null || { echo "FAIL: server did not start (port $port busy?)"; exit 1; }

browse() {
  "$chrome" --headless=new --user-data-dir="$tmp/profile" --no-first-run --window-size=1280,900 \
    --virtual-time-budget=5000 --enable-logging=stderr "$@" "http://127.0.0.1:$port/"
}
browse --dump-dom >"$tmp/dom.html" 2>"$tmp/chrome.log"

grep -q 'Hello, my-angular-app' "$tmp/dom.html" || { echo "FAIL: title not rendered"; exit 1; }
grep -q 'Congratulations! Your app is running' "$tmp/dom.html" || { echo "FAIL: body text not rendered"; exit 1; }
# A production build of this app logs nothing, so any console message is a failure.
if grep 'CONSOLE' "$tmp/chrome.log"; then echo "FAIL: browser console output"; exit 1; fi
if [ -n "${SCREENSHOT:-}" ]; then browse --screenshot="$SCREENSHOT" >/dev/null 2>&1; fi
echo "PASS: page renders with no console output"
