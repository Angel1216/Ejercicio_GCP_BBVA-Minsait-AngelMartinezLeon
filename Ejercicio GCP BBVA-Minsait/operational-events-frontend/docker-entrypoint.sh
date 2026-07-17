#!/bin/sh
set -eu

API_BASE_URL_VALUE="${API_BASE_URL:-http://localhost:8080}"
REQUEST_TIMEOUT_VALUE="${REQUEST_TIMEOUT_MS:-10000}"

cat > /usr/share/nginx/html/runtime-config.js <<CONFIG
window.RUNTIME_CONFIG = {
    API_BASE_URL: "${API_BASE_URL_VALUE}",
    REQUEST_TIMEOUT_MS: ${REQUEST_TIMEOUT_VALUE}
};
CONFIG

exec nginx -g 'daemon off;'
