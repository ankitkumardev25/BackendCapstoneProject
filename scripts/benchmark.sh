#!/usr/bin/env bash
# Benchmarks GET /products/{id} with ApacheBench (ships with macOS as /usr/sbin/ab).
#
# Usage: ./scripts/benchmark.sh [productId] [requests] [concurrency]
#   e.g. ./scripts/benchmark.sh 2 500 10
#
# Run it once before caching is enabled ("before") and once after ("after"),
# against the same product id, with the same request count and concurrency.

set -euo pipefail

PRODUCT_ID="${1:-2}"
REQUESTS="${2:-500}"
CONCURRENCY="${3:-10}"
URL="http://localhost:8080/products/${PRODUCT_ID}"

echo "Benchmarking ${URL}  (${REQUESTS} requests, concurrency ${CONCURRENCY})"

# Warm-up: let the JVM JIT-compile the request path so it doesn't skew results
ab -q -n 100 -c 5 "${URL}" > /dev/null

ab -n "${REQUESTS}" -c "${CONCURRENCY}" "${URL}" \
  | grep -E "Complete requests|Failed requests|Requests per second|Time per request|^ +50%|^ +95%|^ +99%|^ +100%"
