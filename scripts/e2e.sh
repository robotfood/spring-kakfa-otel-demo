#!/usr/bin/env bash
# End-to-end check of the Compose stack: publish messages, then assert they reach
# CockroachDB and are pushed over the websocket, that one trace spans producer and consumer, and that Prometheus targets are up.
# Needs Docker, Maven, JDK 21 and Node 22+. Wipes the Compose volumes before and stops the
# stack after; KEEP=1 leaves it running.
set -euo pipefail
cd "$(dirname "$0")/.."

mvn -B -q -ntp clean package -DskipTests -Dimage.publish=false
cd docker-compose
trap '[ -n "${KEEP:-}" ] || docker compose down >/dev/null 2>&1' EXIT
docker compose down -v >/dev/null 2>&1
docker compose up -d --build --quiet-pull >/dev/null 2>&1 || { echo "FAIL: compose up"; exit 1; }

wait_for() { for _ in $(seq 60); do "$@" >/dev/null 2>&1 && return 0; sleep 3; done; echo "FAIL: timed out: $*"; return 1; }
for port in 8090 8092 8093 8094; do wait_for curl -sf -m2 "localhost:$port/actuator/health"; done
sleep 15

# The producer fails about 10% of requests on purpose, so count the accepted ones.
marker=e2e-$(date +%s) accepted=0
node ../scripts/ws-check.mjs "$marker" &
ws_pid=$!
sleep 3
for i in $(seq 10); do
  code=$(curl -s -m20 -o /dev/null -w '%{http_code}' -XPOST localhost:8090/api/v1/kafka/publish \
    -H 'Content-Type: application/json' -d "{\"message\":\"$marker-$i\"}")
  [ "$code" = 200 ] && accepted=$((accepted + 1))
done
[ "$accepted" -gt 0 ] || { echo "FAIL: no message accepted"; exit 1; }
sleep 30

stored=$(docker compose exec -T roach cockroach sql --insecure -d testdb --format=csv \
  -e "select count(*) from kafka_message where message_body like '%$marker%'" | tail -1 | tr -d '\r')
wait "$ws_pid"
echo "accepted=$accepted stored=$stored"
[ "$stored" = "$accepted" ] || { echo "FAIL: messages lost"; exit 1; }

python3 -I - <<'PY'
import json, sys, urllib.parse, urllib.request
def get(url):
    return json.load(urllib.request.urlopen(url, timeout=20))
q = urllib.parse.urlencode({"q": '{resource.service.name="producer" && name=~"POST.*"}', "limit": 20})
for t in get("http://localhost:3200/api/search?" + q).get("traces") or []:
    trace = get("http://localhost:3200/api/traces/" + t["traceID"])
    names = {a["value"]["stringValue"] for b in trace["batches"] for a in b["resource"]["attributes"] if a["key"] == "service.name"}
    if {"producer", "consumer"} <= names:
        break
else:
    sys.exit("FAIL: no trace spans producer and consumer")
print("trace spans producer and consumer")
down = [t["labels"]["job"] for t in get("http://localhost:9090/api/v1/targets")["data"]["activeTargets"] if t["health"] != "up"]
if down:
    sys.exit(f"FAIL: Prometheus targets down: {down}")
print("all Prometheus targets up")
PY
echo PASS
