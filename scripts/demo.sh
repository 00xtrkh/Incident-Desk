#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
if [[ ! -f "$root/backend/target/incident-desk-1.0.0.jar" ]]; then (cd "$root/backend" && mvn -DskipTests package); fi
if [[ ! -d "$root/frontend/node_modules" ]]; then (cd "$root/frontend" && npm ci); fi
(cd "$root/backend" && exec java -jar target/incident-desk-1.0.0.jar --spring.profiles.active=demo) &
api_pid=$!
(cd "$root/frontend" && exec node node_modules/vite/bin/vite.js --host localhost --port 5173 --strictPort) &
web_pid=$!
cleanup() { kill "$api_pid" "$web_pid" 2>/dev/null || true; wait "$api_pid" "$web_pid" 2>/dev/null || true; }
trap cleanup EXIT
trap 'exit 130' INT TERM
wait -n "$api_pid" "$web_pid"
