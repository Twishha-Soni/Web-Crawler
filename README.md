# Multithreaded Web Crawler (Java)

A concurrent web crawler built with core Java and jsoup. Crawls only HTML-rendered
pages on a single host; tested against a self-hosted site.

## Architecture
- `URLFetcher` — fetches a page with jsoup, returns same-host links (fragments stripped)
- `URLStore` — `ConcurrentHashMap` (atomic `putIfAbsent` dedup) + `LinkedBlockingQueue` frontier
- `CrawlerTask` — `Runnable`; crawls one URL, registers and submits a task per new link
- `CrawlerMain` — fixed `ExecutorService` pool; `Phaser` tracks outstanding tasks

## Design decisions
- Depth travels with each URL (`UrlDepth` record) rather than per task
- Parent registers a child on the Phaser *before* submitting; deregistration is in `finally`
- Fetch failures are retried once, then counted, never silently treated as "no links"

## Benchmark (154 pages, depth 3, simulated 500 ms/page latency, local test site)
| Threads | Time (ms) | Speedup |
|---|---|---|
| 1 | 81,873 | 1.0x |
| 2 | 43,237 | 1.9x |
| 5 | 18,562 | 4.4x |
| 10 | 12,341 | 6.6x |

Scaling flattens because the early BFS levels are narrow (little parallel work available).
Without the simulated latency, the local server and jsoup parsing become the bottleneck
and extra threads stop helping.

## Run
Start a test site you own (`python -m http.server 8000`), run `CrawlerMain`, and enter
a start URL, max depth, and thread count.
