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
| Mean latency       | 5.61 ms             | 0.93 ms             | −83%   |
| Median (p50)       | 5.30 ms             | 0.90 ms             | −83%   |
| p95                | 8.90 ms             | 1.30 ms             | −85%   |
| p99                | 12.40 ms            | 2.60 ms             | −79%   |
| Max                | 20.20 ms            | 4.30 ms             | −79%   |
| Throughput         | 178.3 req/s         | 1075.0 req/s        | 6.0×   |
| Failed requests    | 0                   | 0                   |        |

_Before_ measured on 2026-12-10, after commit "Add DbProductService as primary ProductService".
_After_ measured on 2026-12-10 with Redis caching on `GET /products/{id}` (cache warm: every measured request is a hit).

A second 500-request run straight after gave mean 1.54 ms, p95 3.00 ms, 648 req/s: still about 3.6× faster than the baseline. Single-run numbers on a laptop vary by roughly ±50%.

### ApacheBench — 500 requests, concurrency 10

| Metric                    | Before    | After     |
|---------------------------|----------:|----------:|
| Requests per second       | 2546.06   | 5154.16   |
| Time per request (mean)   | 3.928 ms  | 1.940 ms  |
| p50                       | 3 ms      | 2 ms      |
| p95                       | 8 ms      | 3 ms      |
| p99                       | 11 ms     | 5 ms      |
| Longest request           | 14 ms     | 6 ms      |
| Failed requests           | 0         | 0         |

ApacheBench "after" is the first run, matching how the baseline was taken. Two more runs straight after gave 6995.94 and 7191.97 req/s (mean 1.429 / 1.390 ms).

## Notes

- A cache hit skips the transaction, the SQL query (product JOIN category) and the entity → DTO mapping. Redis returns the DTO, so only deserialisation and JSON writing are left.
- Everything runs on localhost, so the database round trip being saved is short. On AWS, with RDS reached over the network, the saving per request should be larger.
- These numbers are all cache hits. Real traffic includes misses (first read and after the 10-minute TTL); those cost the same as "before", plus one Redis write.
- Correctness checked on 2026-12-10: a miss stores `pcs::products::<id>` with a 600 s TTL; PUT updates the cached value; DELETE removes the key and a later GET returns 404; 404 responses are not cached.

