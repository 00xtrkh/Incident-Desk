#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
out="$root/postman/results"
mkdir -p "$out"
port=${RECETTE_PORT:-18080}
api="http://127.0.0.1:$port"
if curl -s --max-time 2 -o /dev/null "$api/"; then
  echo "Le port $port est occupé. Choisir un port libre avec RECETTE_PORT." >&2
  exit 1
fi
jar="$root/backend/target/incident-desk-1.0.0.jar"
if [[ ! -f "$jar" ]]; then (cd "$root/backend" && mvn -DskipTests package); fi
run=$(mktemp -d)
cp "$jar" "$run/incident-desk.jar"
(
  cd "$run"
  exec java -jar incident-desk.jar --spring.profiles.active=demo --server.port="$port" \
    --spring.datasource.url='jdbc:h2:mem:recette' --app.token-seconds=60
) >"$out/backend.log" 2>&1 &
backend_pid=$!
cleanup() { kill "$backend_pid" 2>/dev/null || true; wait "$backend_pid" 2>/dev/null || true; rm -f "$run/incident-desk.jar"; rmdir "$run" 2>/dev/null || true; }
trap cleanup EXIT
ready=false
for ((i=0; i<90; i++)); do
  kill -0 "$backend_pid" || { cat "$out/backend.log"; exit 1; }
  if grep -q 'Started IncidentDesk' "$out/backend.log" && \
      [[ $(curl -s --max-time 2 -o /dev/null -w '%{http_code}' "$api/api/profile" || true) == 401 ]]; then
    ready=true
    break
  fi
  sleep 1
done
if [[ "$ready" != true ]]; then cat "$out/backend.log" >&2; exit 1; fi
postman collection run "$root/postman/IncidentDesk.postman_collection.json" \
  --env-var "baseUrl=$api" --timeout-script 330000 --no-report-events \
  -r cli,html --reporter-html-export "$out/postman.html" 2>&1 | tee "$out/postman.txt"
