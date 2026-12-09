# Performance Benchmarks — GET /products/{id}

Goal: measure the effect of Redis caching on single-product reads.

## Method

- Endpoint: `GET /products/2` (an ACTIVE product with a category)
- Environment: local MacBook — Spring Boot 4.1.2 (Java 17), MySQL 8.0.44, Redis, all on localhost
- Warm-up: 100 requests (discarded), so JIT compilation does not skew results
- Measurement: 500 sequential requests, one at a time
- Tools:
  - Browser-based timer (`fetch` + `performance.now()`), run from the Claude desktop app's browser pane
  - ApacheBench: `./scripts/benchmark.sh 2 500 10` (500 requests, concurrency 10)
- The same product, request count and settings are used for every run

## Results

### Browser timer — 500 sequential requests

| Metric             | Before (MySQL only) | After (Redis cache) | Change |
|--------------------|--------------------:|--------------------:|-------:|
| Mean latency       | 5.61 ms             | _pending_           |        |
| Median (p50)       | 5.30 ms             | _pending_           |        |
| p95                | 8.90 ms             | _pending_           |        |
| p99                | 12.40 ms            | _pending_           |        |
| Max                | 20.20 ms            | _pending_           |        |
| Throughput         | 178.3 req/s         | _pending_           |        |
| Failed requests    | 0                   | _pending_           |        |

_Before_ measured on 2026-12-10, after commit "Add DbProductService as primary ProductService".

### ApacheBench — 500 requests, concurrency 10

| Metric                    | Before    | After     |
|---------------------------|----------:|----------:|
| Requests per second       | 2546.06   | _pending_ |
| Time per request (mean)   | 3.928 ms  | _pending_ |
| p50                       | 3 ms      | _pending_ |
| p95                       | 8 ms      | _pending_ |
| p99                       | 11 ms     | _pending_ |
| Longest request           | 14 ms     | _pending_ |
| Failed requests           | 0         | _pending_ |
