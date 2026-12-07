#!/bin/bash
set -e

stop_services() {
    kill -TERM "$backend_pid" 2>/dev/null || true
    kill -QUIT "$nginx_pid" 2>/dev/null || true
    wait "$backend_pid" "$nginx_pid" 2>/dev/null || true
}

java -jar /app/app.jar &
backend_pid=$!
nginx -g 'daemon off;' &
nginx_pid=$!
trap 'stop_services; exit 0' TERM INT

status=0
wait -n "$backend_pid" "$nginx_pid" || status=$?
stop_services
exit "$status"
