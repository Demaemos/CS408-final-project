#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 <base-url>" >&2
    echo "Example: $0 http://localhost:8080" >&2
}

if [[ $# -ne 1 || ! "$1" =~ ^https?:// ]]; then
    usage
    exit 2
fi

BASE_URL="$1"
while [[ "$BASE_URL" == */ ]]; do
    BASE_URL="${BASE_URL%/}"
done

failures=0

check_status() {
    local path="$1"
    local expected="$2"
    local actual

    if ! actual=$(curl --silent --show-error --output /dev/null \
        --write-out '%{http_code}' --max-time 10 "${BASE_URL}${path}"); then
        echo "FAIL ${path}: request failed"
        failures=$((failures + 1))
        return
    fi

    if [[ "$actual" == "$expected" ]]; then
        echo "PASS ${path}: HTTP ${actual}"
    else
        echo "FAIL ${path}: expected HTTP ${expected}, got ${actual}"
        failures=$((failures + 1))
    fi
}

check_admin() {
    local path="/admin"
    local actual

    if ! actual=$(curl --silent --show-error --output /dev/null \
        --write-out '%{http_code}' --max-time 10 "${BASE_URL}${path}"); then
        echo "FAIL ${path}: request failed"
        failures=$((failures + 1))
        return
    fi

    if [[ "$actual" == "200" ]]; then
        echo "FAIL ${path}: anonymous request returned HTTP 200"
        failures=$((failures + 1))
    else
        echo "PASS ${path}: anonymous request returned HTTP ${actual} (not 200)"
    fi
}

check_status "/" 200
check_status "/games" 200
check_status "/news" 200
check_status "/careers" 200
check_status "/contact" 200
check_status "/account" 200
check_status "/__smoke_test_missing_page__" 404
check_admin

if (( failures > 0 )); then
    echo "Smoke test failed: ${failures} check(s) failed." >&2
    exit 1
fi

echo "Smoke test passed."
