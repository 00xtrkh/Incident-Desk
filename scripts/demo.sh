#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
jar=target/incident-desk-1.0.0.jar
if [[ ! -f "$root/backend/$jar" ]]; then (cd "$root/backend" && mvn -DskipTests package); fi
if [[ ! -d "$root/frontend/node_modules" ]]; then (cd "$root/frontend" && npm ci); fi

port=${DEMO_API_PORT:-8080}
if [[ -z "${DEMO_API_PORT:-}" ]] && curl -s --max-time 2 -o /dev/null "http://127.0.0.1:$port/"; then
  port=18081
fi
api="http://127.0.0.1:$port"
printf 'React : http://localhost:5173\nPostman baseUrl : %s\n' "$api"
(cd "$root/backend" && exec java -jar "$jar" --spring.profiles.active=demo --server.port="$port" \
  --spring.datasource.url="${DB_URL:-jdbc:h2:file:./data/demo}") &
api_pid=$!
(cd "$root/frontend" && VITE_API_URL="$api" exec node node_modules/vite/bin/vite.js --host localhost --port 5173 --strictPort) &
web_pid=$!
cleanup() { kill "$api_pid" "$web_pid" 2>/dev/null || true; wait "$api_pid" "$web_pid" 2>/dev/null || true; }
trap cleanup EXIT
trap 'exit 130' INT TERM
wait -n "$api_pid" "$web_pid"
