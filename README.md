# Software Engineering Mastery

![Tracks](https://img.shields.io/badge/Tracks-7-blue) ![Concepts](https://img.shields.io/badge/Concepts-140-success) ![Code Examples](https://img.shields.io/badge/Code%20Examples-140%20runnable-blueviolet) ![Level](https://img.shields.io/badge/Level-Beginner%20to%20Advanced-orange) ![Java](https://img.shields.io/badge/Java-21-red) ![License](https://img.shields.io/badge/License-MIT-green) ![Status](https://img.shields.io/badge/Status-Active-brightgreen) ![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-purple)

> **140 concepts. 7 tracks. Every concept in plain English, with a real-life example, a proof-of-learning task — and runnable program code.**

A practical mastery map for software engineers who want strong fundamentals **and** interview/production confidence — without memorising definitions in isolation.

**Author:** Saurabh Jaju (CodeWithJazz) · Senior Software Engineer, Dubai · Java / Spring Boot / Microservices / AI-assisted engineering

## Why this repo exists

Most engineers learn topics randomly: one DSA video, one system-design diagram, one Linux command. This repo connects them into one system:

- **DSA** teaches problem solving.
- **System Design** teaches scale and trade-offs.
- **SQL** teaches data correctness and performance.
- **APIs** teach contracts between systems.
- **Microservices** teach distributed-system reality.
- **Networks** teach what actually happens between machines.
- **Linux** teaches operating the machine your code runs on.

Mastery = **explain it simply + give a real-life example + build/prove it + know the trade-off.**

## How to use (the 4-step loop)

For every concept, do all four steps. Tick the checkbox only after step 4.

1. **Understand** — read the plain-English meaning. Say it aloud in your own words.
2. **Connect** — read the real-life example. Invent one more from your own life/work.
3. **Prove** — do the practice/proof task. Code, query, diagram, command output, or design note.
4. **Review** — revisit after 1 day, 7 days, 30 days (spaced repetition). Teach it in 2 minutes.

### Mastery levels

| Level | Meaning | Evidence |
|---|---|---|
| 🌱 Aware | Heard the term | Can recognise it |
| 📘 Understand | Can explain simply | Plain-English note + real-life example |
| 🛠️ Apply | Used it | Code/query/diagram/command proof in this repo or linked repo |
| 🎯 Master | Know trade-offs & failure modes | Can teach it and defend choices in interview/design review |

## The 7 tracks

| # | Track | Concepts | Runnable code |
|---|---|---:|---|
| 1 | [DSA — Data Structures & Algorithms](#dsa--data-structures--algorithms) | 20 | [DsaExamples.java](examples/01-dsa/DsaExamples.java) |
| 2 | [System Design](#system-design) | 20 | [SystemDesignExamples.java](examples/02-system-design/SystemDesignExamples.java) |
| 3 | [SQL & Databases](#sql--databases) | 20 | [sql-examples.sql](examples/03-sql/sql-examples.sql) |
| 4 | [APIs](#apis) | 20 | [ApiExamples.java](examples/04-apis/ApiExamples.java) |
| 5 | [Microservices](#microservices) | 20 | [MicroservicesExamples.java](examples/05-microservices/MicroservicesExamples.java) |
| 6 | [Computer Networks](#computer-networks) | 20 | [NetworksExamples.java](examples/06-networks/NetworksExamples.java) |
| 7 | [Linux & DevOps Foundations](#linux--devops-foundations) | 20 | [linux-examples.sh](examples/07-linux/linux-examples.sh) |

## Program code — run every concept

All 140 concepts have a small runnable program in [examples/](examples/README.md) — one demo per concept, in the same order as each track table below. No frameworks, no build tool, no dependencies.

```bash
java examples/01-dsa/DsaExamples.java                 # DSA (Java 21)
java examples/02-system-design/SystemDesignExamples.java
java examples/04-apis/ApiExamples.java
java examples/05-microservices/MicroservicesExamples.java
java examples/06-networks/NetworksExamples.java
sqlite3 :memory: < examples/03-sql/sql-examples.sql   # SQL, fresh DB
bash examples/07-linux/linux-examples.sh              # Linux, safe sandbox
```

Learn by running, then changing one input and predicting the output before you re-run. Full index and requirements: [examples/README.md](examples/README.md).

## 14-week plan (summary)

Full detail: [PLAN.md](PLAN.md) · Tracker: [docs/tracker.csv](docs/tracker.csv)

| Weeks | Focus | Concepts/week | Weekly proof |
|---|---|---:|---|
| 1–2 | DSA foundations + SQL basics | 10 | 20 solved problems + schema/queries |
| 3–4 | DSA advanced + APIs | 10 | LRU/heap/graph + REST API with tests |
| 5–6 | System Design + Networks | 10 | 4 design docs + packet/DNS labs |
| 7–8 | Microservices + Linux | 10 | Saga/outbox sketch + hardened Linux VM |
| 9–10 | SQL performance + API security | 10 | EXPLAIN fixes + OWASP checklist |
| 11–12 | Distributed systems deep dive | 10 | Consistency/saga/observability design review |
| 13 | Mock interviews + revision | — | 5 mocks, weak-concept repair |
| 14 | Capstone | — | End-to-end system: API + DB + cache + queue + Linux deploy |

Daily rhythm (90 min): 20 min concept · 40 min proof task · 15 min revision · 15 min write/teach note.

---

## DSA — Data Structures & Algorithms

**Code:** [examples/01-dsa/DsaExamples.java](examples/01-dsa/DsaExamples.java) — 20 runnable Java demos, same order as the table.

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **Arrays & complexity** | Indexed storage; know O(1) access vs O(n) search/insert | Flight seat map: seat 14A found instantly, finding a passenger by name scans the manifest | Implement dynamic array; state time/space for each operation |
| ☐ | 2 | **Strings & pattern matching** | Immutable text, frequency, KMP/rolling hash ideas | Search 'refund' inside 10 lakh support tickets without rescanning naively | Anagram, longest substring, naive vs KMP benchmark |
| ☐ | 3 | **HashMap & HashSet** | Key to value in average O(1) using hashing | PNR lookup: booking code instantly returns passenger record | Two-sum, group anagrams, design LRU cache keys |
| ☐ | 4 | **Two pointers** | Move two indexes toward/away to avoid nested loops | Two friends walking toward each other in a corridor to meet in middle | Pair sum in sorted array, container with most water |
| ☐ | 5 | **Sliding window** | Maintain a moving subarray with running state | Last 30 minutes of API errors to detect an outage spike | Longest substring without repeat, max sum window |
| ☐ | 6 | **Stack** | Last-in first-out for nested/undo work | Browser Back button and undo in an editor | Valid parentheses, monotonic stack next-greater element |
| ☐ | 7 | **Queue & deque** | First-in first-out, both-end access for windows | Airport check-in line; printer jobs processed in arrival order | BFS queue, sliding-window maximum with deque |
| ☐ | 8 | **Linked list** | Nodes linked by pointers; cheap insert, slow random access | Train coaches: adding a coach is easy, reaching coach 40 means walking | Reverse list, cycle detection, merge two lists |
| ☐ | 9 | **Binary search** | Halve a sorted/monotonic search space each step | Finding a word in a dictionary by opening the middle | Search rotated array, minimum capacity to ship in D days |
| ☐ | 10 | **Sorting & searching trade-offs** | Compare merge/quick/heap/counting by stability, memory, input | Sorting passengers by departure then name for a display board | Implement merge+quick sort; explain when each wins |
| ☐ | 11 | **Recursion & divide and conquer** | Solve smaller same-shaped subproblems, base case first | Org chart: a manager asks each team lead for their headcount | Tower of Hanoi trace, merge sort, subset generation |
| ☐ | 12 | **Backtracking** | Try, check constraints, undo, try next | Sudoku / seat-allocation puzzle: place, conflict, backtrack | N-Queens, permutations with pruning, word search |
| ☐ | 13 | **Trees & traversals** | Hierarchy; preorder/inorder/postorder/level-order | Folder tree on a laptop; company reporting hierarchy | Diameter, lowest common ancestor, serialize tree |
| ☐ | 14 | **Binary Search Tree & balanced trees** | Ordered tree; balance keeps operations O(log n) | Database index keeps customer IDs searchable as data grows | Validate BST, kth smallest, explain AVL/Red-Black rotation |
| ☐ | 15 | **Heap / priority queue** | Always extract min/max efficiently | Emergency room treats most critical patient first, not first arrival | Top-K frequent, merge K sorted lists, task scheduler |
| ☐ | 16 | **Trie** | Prefix tree for fast prefix search | Phone contact search suggests names as you type 'Sau' | Autocomplete, word dictionary with wildcard |
| ☐ | 17 | **Graphs BFS & DFS** | Nodes+edges; BFS layers, DFS depth | Metro map: BFS finds fewest stops, DFS explores one route fully | Number of islands, course schedule cycle check |
| ☐ | 18 | **Shortest paths Dijkstra & Bellman-Ford** | Cheapest path with weighted edges; negative edges need care | Google Maps fastest route where roads have different travel times | Network delay time, cheapest flight with K stops |
| ☐ | 19 | **Union-Find (DSU)** | Track connected groups with path compression | Merging friend circles / connected accounts after linking IDs | Redundant connection, accounts merge, Kruskal MST |
| ☐ | 20 | **Dynamic programming & greedy** | Reuse subproblem answers; greedy only when local choice is provably safe | Coin change at a cash counter; packing a bag for max value | Knapsack, LIS, coin change + prove greedy fails for some coin sets |

## System Design

**Code:** [examples/02-system-design/SystemDesignExamples.java](examples/02-system-design/SystemDesignExamples.java) — 20 runnable simulations (cache, rate limiter, saga, fan-out…).

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **Requirements & estimation** | Clarify functional/non-functional needs; estimate QPS, storage, bandwidth | Designing WhatsApp: messages/day decides servers before coding | Back-of-envelope for URL shortener and chat |
| ☐ | 2 | **Load balancing** | Spread traffic across healthy servers | Airport counters: passengers sent to shortest open counter | Compare round-robin, least-connections, consistent hashing |
| ☐ | 3 | **Caching & CDN** | Serve hot data close/fast; TTL and invalidation | Menu photo cached near user instead of origin server every time | Design cache for product page; stampede protection |
| ☐ | 4 | **Database choice SQL vs NoSQL** | Pick by access pattern, consistency, scale, joins | Bank ledger needs transactions; product catalog needs flexible documents | Model orders in Postgres vs Dynamo-style key-value |
| ☐ | 5 | **Sharding & partitioning** | Split data by key so one machine is not the limit | Library split by surname ranges across floors | Shard users by ID; handle hot shard / celebrity problem |
| ☐ | 6 | **Replication & failover** | Copies for availability/read scale; leader election | Two pilots: if captain is unwell, co-pilot takes over | Primary-replica lag, read-your-writes, split-brain |
| ☐ | 7 | **Consistency models CAP/PACELC** | Trade consistency vs availability during partition/latency | Two bank branches offline cannot both safely debit last ₹100 | Choose CP vs AP for payments, feed, inventory |
| ☐ | 8 | **Message queues & pub-sub** | Async decoupling, buffering spikes, retries | Restaurant order tickets: kitchen works at its pace, waiter not blocked | Design order pipeline with DLQ and idempotent consumer |
| ☐ | 9 | **Rate limiting & throttling** | Protect system and fairness per user/API key | Only 5 OTP requests/hour stops SMS abuse and cost blow-up | Token bucket vs sliding window; distributed limiter |
| ☐ | 10 | **Idempotency & exactly-once illusion** | Retries must not duplicate money/orders | Double-tapping Pay must charge once, not twice | Idempotency-Key design for payment API |
| ☐ | 11 | **API gateway & BFF** | Single entry: auth, routing, limits; backend-for-frontend shapes data | Hotel reception routes guests, checks ID, calls housekeeping | Gateway responsibilities vs service responsibilities |
| ☐ | 12 | **Search & indexing systems** | Inverted index for text search at scale | Book index finds every page containing 'refund' instantly | Design product search with filters, ranking, freshness |
| ☐ | 13 | **File/media storage & processing** | Object storage + async transcode/thumbnail pipeline | Instagram upload: original stored, sizes generated in background | Presigned upload, virus scan, CDN delivery |
| ☐ | 14 | **Notifications system** | Email/SMS/push with preferences, templates, retries | Flight delay alert must reach once, on preferred channel, urgently | Priority queues, provider failover, deduplication |
| ☐ | 15 | **Feed / timeline design** | Fan-out on write vs read, ranking, pagination | Celebrity post to 10M followers cannot copy to all inboxes blindly | Hybrid fan-out; cursor pagination |
| ☐ | 16 | **Geo / location systems** | Geohash/quadtree for nearby search | Cab app finds drivers within 2 km without scanning whole city | Nearby restaurants, driver location updates |
| ☐ | 17 | **Distributed transactions & sagas** | Multi-service workflow with compensating actions | Trip booking: flight ok, hotel fails -> cancel flight / refund | Saga for order-payment-inventory-shipping |
| ☐ | 18 | **Observability & SLOs** | Metrics/logs/traces, error budgets, alerting on symptoms | Hospital monitors: pulse alerts matter more than every heartbeat log | Define SLI/SLO for checkout; trace one slow request |
| ☐ | 19 | **Security & abuse prevention** | AuthN/Z, encryption, secrets, OWASP, bot defence | Bank vault + ID check + camera: layers, not one lock | Threat model login, payment, file upload |
| ☐ | 20 | **Cost, capacity & evolution** | Design for today's scale, plan seams for 10x; cost per request | Small cafe first, expand kitchen when queues prove demand | Re-design MVP at 1x/10x/100x with cost table |

## SQL & Databases

**Code:** [examples/03-sql/sql-examples.sql](examples/03-sql/sql-examples.sql) — 20 sections, runs end-to-end on SQLite; Postgres notes in comments.

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **Tables, keys & relationships** | Primary/foreign keys model real entities and integrity | Customer -> many orders; order cannot point to missing customer | Schema for shop; enforce FK and unique constraints |
| ☐ | 2 | **SELECT, WHERE, ORDER BY, LIMIT** | Filter, sort, paginate deterministically | Top 10 latest unpaid invoices for follow-up calls | Write queries with stable tie-breaker pagination |
| ☐ | 3 | **JOINs inner/left/right/full** | Combine tables; left join keeps unmatched rows | All customers even those with zero orders for a win-back list | Find customers with no orders; orders with customer+items |
| ☐ | 4 | **GROUP BY & HAVING** | Aggregate per group, filter after aggregation | Sales per city, only cities above ₹10 lakh this month | Revenue by month/category; HAVING vs WHERE proof |
| ☐ | 5 | **Subqueries & CTEs** | Break complex logic into readable steps | First find top customers, then their latest order | Rewrite nested query as CTE; recursive CTE org chart |
| ☐ | 6 | **Window functions** | Row-wise analytics without collapsing rows: RANK, LAG, running total | Each month's sales vs previous month in same report | Top earner per department, running balance |
| ☐ | 7 | **Indexes B-tree & composite** | Speed lookups; column order and selectivity matter | Book index vs reading every page to find a name | EXPLAIN before/after index on email and (status, created_at) |
| ☐ | 8 | **Query plans EXPLAIN ANALYZE** | Read scans, joins, sorts, actual rows/time | Doctor's report shows where time actually went, not guesswork | Fix a slow query; document plan change |
| ☐ | 9 | **Transactions ACID & isolation** | Atomicity/consistency/isolation/durability; anomalies | Bank transfer debit+credit both happen or neither | Reproduce dirty/non-repeatable/phantom read scenarios |
| ☐ | 10 | **Locking & deadlocks** | Row/table locks, lock ordering, retry strategy | Two people editing same seat booking; one must wait | Book last seat concurrently; resolve deadlock by ordering |
| ☐ | 11 | **Normalization 1NF-BCNF** | Remove duplication/update anomalies, then denormalize deliberately | Changing customer address in one place, not 500 order rows | Normalize messy spreadsheet; justify one denormalization |
| ☐ | 12 | **Constraints & data integrity** | NOT NULL, CHECK, UNIQUE, FK as last line of defence | Age cannot be -5 even if app bug sends it | Add constraints; test invalid inserts fail |
| ☐ | 13 | **Views & materialized views** | Saved query vs stored result refreshed on schedule | Manager dashboard view vs nightly sales snapshot table | Create view + materialized view; refresh strategy |
| ☐ | 14 | **Stored procedures, triggers, functions** | DB-side logic: power vs hidden behaviour trade-off | Auto-update updated_at; audit trigger on salary change | Audit trigger + discuss when app code is better |
| ☐ | 15 | **Pagination offset vs keyset** | Offset slows deep; keyset uses last seen key | Scrolling 1M orders: page 5000 must stay fast | Benchmark OFFSET vs cursor pagination |
| ☐ | 16 | **Full-text search & JSON columns** | Indexed text search; semi-structured data with GIN | Search product descriptions; store flexible attributes safely | tsvector/GIN query; JSONB path query with index |
| ☐ | 17 | **Partitioning & archiving** | Split huge table by date/range; cold data cheaper | Old bills in storage room, current year on desk | Monthly partition orders; query pruning proof |
| ☐ | 18 | **Backup, restore & replication** | PITR, RPO/RTO, replica lag, failover drills | Spare key + fire drill: backup untested is not backup | Restore dump to new DB; measure RPO/RTO |
| ☐ | 19 | **Migrations & zero-downtime changes** | Expand-contract: add, backfill, switch, drop | Renaming a road while traffic still flows | Add column safely with backfill + dual-write plan |
| ☐ | 20 | **SQL performance & anti-patterns** | N+1, SELECT *, implicit casts, functions on indexed columns | Ordering 100 items one-by-one vs one bulk order | Fix N+1; rewrite 5 anti-pattern queries |

## APIs

**Code:** [examples/04-apis/ApiExamples.java](examples/04-apis/ApiExamples.java) — 20 JDK-only Java demos (JWT, idempotency, ETag, webhooks…).

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **REST resources & HTTP methods** | Nouns + GET/POST/PUT/PATCH/DELETE semantics | Library: GET book, POST new book, DELETE book record | Design CRUD for orders; PUT vs PATCH examples |
| ☐ | 2 | **Status codes & error format** | 2xx/4xx/5xx with machine-readable problem details | Courier status: delivered, wrong address, warehouse fire differ | RFC 9457 error body for validation/auth/not-found |
| ☐ | 3 | **Request/response design & DTOs** | Never expose DB entity directly; shape for client | Menu shows dish+price, not kitchen inventory table | DTO mapping, field filtering, sparse fields |
| ☐ | 4 | **Validation & input sanitization** | Validate type/range/format at boundary; reject early | Form rejects phone with letters before saving | Bean Validation + custom validator; error per field |
| ☐ | 5 | **Authentication JWT & OAuth2/OIDC** | Identity proof, tokens, scopes, refresh rotation | Hotel key card expires; reception ID check issues it | Login flow diagram; access vs refresh token storage |
| ☐ | 6 | **Authorization RBAC/ABAC & ownership** | Who may do what on which resource | Customer sees own orders; admin sees all; support refunds limited | Policy tests: owner, other user, admin, anonymous |
| ☐ | 7 | **Pagination, filtering, sorting** | Cursor/offset, allow-listed sort/filter fields | Product list page 2 sorted price low-high, brand filter | Implement cursor pagination with stable sort |
| ☐ | 8 | **Versioning & backward compatibility** | Evolve without breaking old mobile apps in wild | Add new field safely; removing field breaks old app version | v1->v2 plan with deprecation headers/sunset date |
| ☐ | 9 | **Idempotency, retries & timeouts** | Safe retry for POST payments; bounded waiting | Pay button double-tap / network retry charges once | Idempotency-Key store with TTL and response replay |
| ☐ | 10 | **Rate limiting & quotas** | Per key/user/IP limits with Retry-After | Free API 100 calls/day, paid 100k; abuse blocked | 429 response design; burst vs sustained limits |
| ☐ | 11 | **Caching HTTP ETag & Cache-Control** | Conditional requests save bandwidth/server work | Browser asks 'menu changed?' server says 304 Not Modified | Add ETag to product API; measure bytes saved |
| ☐ | 12 | **OpenAPI / Swagger contract-first** | Machine-readable contract, generated clients/docs | Restaurant menu contract: kitchen and waiter agree items/prices | OpenAPI spec + contract tests in CI |
| ☐ | 13 | **GraphQL vs REST vs gRPC** | Query flexibility vs simplicity vs binary performance | Buffet pick exact items vs fixed thali vs internal kitchen shorthand | Same feature in REST+GraphQL; gRPC service-to-service case |
| ☐ | 14 | **Webhooks & event APIs** | Server pushes events; sign, retry, deduplicate | Payment success webhook like courier delivery notification | Signed webhook receiver with replay protection |
| ☐ | 15 | **File upload/download APIs** | Multipart, presigned URLs, size/type checks, resumable | Uploading passport scan in VaultFind-style private vault | Presigned upload flow; virus/type validation |
| ☐ | 16 | **API security OWASP API Top 10** | BOLA, mass assignment, excessive data exposure etc. | Changing order ID in URL must not show stranger's order | Security test checklist per endpoint |
| ☐ | 17 | **Testing APIs unit/contract/integration** | Test layers: logic, contract, real DB/HTTP | Taste dish, check menu matches, full restaurant rehearsal | MockMvc + Testcontainers + contract test suite |
| ☐ | 18 | **Observability for APIs** | Logs/metrics/traces with correlation ID, RED metrics | Parcel tracking ID follows request across services | Add trace ID propagation; dashboard p95/error rate |
| ☐ | 19 | **API gateway, BFF & aggregation** | Compose multiple services for one screen efficiently | Travel app one screen: flight+hotel+weather in one call | BFF aggregation with partial failure handling |
| ☐ | 20 | **API lifecycle & developer experience** | Docs, sandbox, SDKs, changelog, deprecation policy | New joiner integrates in one day using sandbox + examples | Publish docs, Postman collection, changelog discipline |

## Microservices

**Code:** [examples/05-microservices/MicroservicesExamples.java](examples/05-microservices/MicroservicesExamples.java) — 20 runnable simulations (outbox, circuit breaker, CQRS…).

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **Monolith vs microservices** | Start simple; split by business capability when pain is proven | One small shop vs separate bakery/dairy/meat counters with coordination cost | Modular monolith first; extract one service with reasons |
| ☐ | 2 | **Bounded contexts & DDD basics** | Same word means different things in different contexts | 'Customer' for billing vs support vs shipping are different models | Context map for e-commerce; ubiquitous language glossary |
| ☐ | 3 | **Service decomposition & data ownership** | Each service owns its DB; no shared-table shortcuts | Each department keeps own register; ask via API, never peek at another register | Split order/payment/inventory data; no cross-DB joins |
| ☐ | 4 | **Sync communication REST/gRPC** | Request-response, timeouts, retries, circuit breaker | Phone call: answer now or timeout; don't wait forever | Timeout+retry budget; gRPC vs REST decision table |
| ☐ | 5 | **Async messaging events & queues** | Publish facts, consumers react independently | Notice board: order placed, kitchen/billing/delivery each act | OrderPlaced event flow with schema versioning |
| ☐ | 6 | **Saga & distributed transactions** | Local transactions + compensations across services | Trip booking rollback when hotel fails after flight booked | Choreography vs orchestration saga implementation sketch |
| ☐ | 7 | **Outbox pattern & reliable publishing** | Write DB + event atomically, relay publishes | Write cheque and diary entry together so neither is lost | Transactional outbox with polling/CDC relay |
| ☐ | 8 | **API gateway & service discovery** | Routing, auth, discovery of healthy instances | Mall directory + security desk directing to open shops | Gateway routes; discovery health checks explained |
| ☐ | 9 | **Config, secrets & feature flags** | Externalize config; rotate secrets; toggle features safely | Same recipe, different spice per city; flag = trial menu item | Spring Cloud Config / env + flag rollout plan |
| ☐ | 10 | **Resilience circuit breaker bulkhead** | Fail fast, isolate pools, degrade gracefully | Ship compartments: one leak does not sink whole ship | Resilience4j breaker, bulkhead, fallback per dependency |
| ☐ | 11 | **Observability distributed tracing** | Trace ID across services, metrics, structured logs | Parcel tracking across warehouses to find delay point | OpenTelemetry trace checkout across 4 services |
| ☐ | 12 | **Deployment containers & Kubernetes basics** | Image, pod, deployment, service, ingress, probes | Standard shipping container runs anywhere; port manages stacks | Dockerize service; k8s manifest with readiness/liveness |
| ☐ | 13 | **CI/CD & progressive delivery** | Build-test-deploy pipeline, canary/blue-green, rollback | New menu in one outlet first, then all outlets if loved | Pipeline stages; canary metrics and auto-rollback rules |
| ☐ | 14 | **Testing microservices** | Unit, contract (Pact), integration, e2e sparingly | Check each counter, handshakes between counters, full meal rarely | Consumer-driven contract test between order/payment |
| ☐ | 15 | **Security zero trust & mTLS** | Authenticate every hop, least privilege, network policy | Every internal door needs badge, not just building entry | mTLS + service identity + policy example |
| ☐ | 16 | **Data consistency & CQRS/event sourcing** | Separate write/read models; events as source of truth where fit | Bank statement derived from transaction ledger entries | CQRS order read model; event sourcing pros/cons |
| ☐ | 17 | **Caching & performance per service** | Local vs distributed cache, invalidation, stampede | Counter keeps today's menu handy; update when price changes | Redis cache-aside with TTL jitter and lock |
| ☐ | 18 | **Scaling & load testing** | Horizontal scale, stateless services, find bottleneck | Add counters at rush hour; kitchen may still be bottleneck | k6 load test; scale one service, measure p95/cost |
| ☐ | 19 | **Failure modes & chaos basics** | Assume dependency dies, disk fills, clock skews | Fire drill before real fire: practice evacuation | Game day: kill instance, delay DB, verify alerts |
| ☐ | 20 | **Platform engineering & golden paths** | Templates, paved roads so teams ship safely fast | Franchise kit: standard setup every new outlet follows | Service template repo checklist: logs, health, CI, docs |

## Computer Networks

**Code:** [examples/06-networks/NetworksExamples.java](examples/06-networks/NetworksExamples.java) — 20 deterministic Java demos (CIDR, DNS TTL, TCP, TLS…).

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **OSI & TCP/IP models** | Layers separate concerns: app to physical signals | Postal system: letter, envelope, sorting, truck, road | Map one HTTPS request through every layer |
| ☐ | 2 | **IP addressing, subnetting, CIDR** | Networks split into ranges; private vs public IP | Building/flat numbering: area + house within area | Subnet 192.168.1.0/24 into 4; calculate hosts |
| ☐ | 3 | **DNS resolution** | Names to IPs, record types A/AAAA/CNAME/MX/TXT, TTL cache | Phonebook lookup before calling; cached number reused till expiry | dig trace for a domain; explain TTL propagation myth |
| ☐ | 4 | **TCP handshake & reliability** | 3-way handshake, ACK, retransmit, ordering, flow control | Registered post with delivery confirmation and resend if lost | Wireshark/tcpdump handshake; sequence numbers explained |
| ☐ | 5 | **UDP & when loss is okay** | No delivery guarantee, low latency | Live cricket commentary: late packet is useless, skip it | DNS/video/voice over UDP vs file over TCP choice |
| ☐ | 6 | **HTTP/1.1, HTTP/2, HTTP/3** | Keep-alive, multiplexing, QUIC over UDP | One counter many orders vs many counters; HTTP/3 new road | Compare page load waterfalls; HOL blocking |
| ☐ | 7 | **HTTPS TLS handshake & certificates** | Encryption, identity via CA, SNI, ALPN | Sealed envelope + verified ID of receiver before secrets | TLS 1.3 steps; expired/wrong-host cert errors |
| ☐ | 8 | **WebSockets & SSE & polling** | Full-duplex vs server push vs repeated asking | Phone call vs radio broadcast vs checking mailbox every minute | Chat with WebSocket; stock ticker with SSE design |
| ☐ | 9 | **Load balancing L4 vs L7** | IP/port routing vs HTTP-aware routing | Traffic police by vehicle vs by destination board inside | Sticky sessions, health checks, TLS termination trade-offs |
| ☐ | 10 | **CDN & edge caching** | Content near users, cache hit/miss, purge | Newspaper printed in each city, not shipped from one press | Cache headers for images/API; purge strategy |
| ☐ | 11 | **NAT, ports & firewalls** | Private devices share public IP; rules allow/deny traffic | Office reception: one public number, extensions inside | Port forwarding, stateful firewall, security groups |
| ☐ | 12 | **Routing & BGP basics** | Routers choose paths; BGP between autonomous systems | Highway signboards between cities; detours when road closes | Traceroute reading; why BGP hijack matters |
| ☐ | 13 | **Latency, bandwidth, throughput, jitter** | Delay vs capacity vs actual rate vs variation | Wide highway (bandwidth) still long drive (latency) | Measure ping/iperf; bufferbloat explanation |
| ☐ | 14 | **Congestion control & backpressure** | TCP windows, slow start, receiver protection | Crowd entering stadium gates controlled to avoid crush | Graph throughput; app-level backpressure in streaming |
| ☐ | 15 | **Proxies forward vs reverse** | Forward hides client; reverse hides servers | Travel agent books for you vs hotel front desk for rooms | Squid forward proxy vs nginx reverse proxy config |
| ☐ | 16 | **VPN & private networking VPC** | Encrypted tunnel, subnets, route tables, peering | Private corridor between offices over public road | VPC design public/private subnet; VPN vs Direct Connect idea |
| ☐ | 17 | **Email & messaging protocols SMTP/IMAP** | Send vs retrieve, SPF/DKIM/DMARC anti-spoof | Post office sending vs mailbox collection; ID stamps | Trace email headers; fix SPF/DKIM/DMARC records |
| ☐ | 18 | **Network troubleshooting toolbox** | ping, traceroute, dig, curl, netstat/ss, tcpdump | Doctor checks pulse, X-ray, blood test in order | Diagnose 'site down': DNS->TCP->TLS->HTTP checklist |
| ☐ | 19 | **Network security attacks & defence** | DDoS, MITM, DNS spoofing, port scanning, segmentation | Fake signboard diverting traffic; guards at each gate | Threat table with mitigation per attack |
| ☐ | 20 | **5G/Wi-Fi & last-mile basics** | Radio access, interference, roaming, channel width | Many people talking in room: channels reduce crosstalk | Wi-Fi survey: channel, RSSI, roaming sticky client |

## Linux & DevOps Foundations

**Code:** [examples/07-linux/linux-examples.sh](examples/07-linux/linux-examples.sh) — 20 safe Bash sections; privileged commands are print-only.

| Done | # | Concept | Plain-English meaning | Real-life example | Practice / proof |
|---|---:|---|---|---|---|
| ☐ | 1 | **Filesystem hierarchy & permissions** | /etc /var /home, rwx for owner/group/other, chmod/chown | House rooms with keys: who may enter/read/change | Fix permission denied; explain 755 vs 644 vs 600 |
| ☐ | 2 | **Shell navigation & file operations** | cd/ls/cp/mv/rm/mkdir/find, wildcards, quoting | Organizing files in cabinets quickly and safely | Find large/old files; safe rm habits, trash alternative |
| ☐ | 3 | **Text processing grep sed awk cut sort uniq** | Pipelines transform logs into answers | Assembly line: filter, extract, count, sort error codes | Top IPs/status codes from access log one-liner explained |
| ☐ | 4 | **Pipes, redirection & exit codes** | stdout/stderr, > >> 2>&1, $? , set -euo pipefail | Water pipes between machines; error bucket separate | Script that fails loudly instead of silently continuing |
| ☐ | 5 | **Users, groups, sudo & SSH keys** | Least privilege, key auth, ssh config, agent | Separate keys per person; master key only when needed | Create user, sudo rule, SSH key login, disable password |
| ☐ | 6 | **Processes, signals & systemd** | PID, ps/top, kill signals, services, journalctl | Factory workers and supervisor restarting crashed machine | Write systemd unit; restart policy and logs |
| ☐ | 7 | **Package management & repositories** | apt/dnf, dependencies, updates, pinning | App store for OS with verified packages and versions | Install/update safely; hold version; check changelog |
| ☐ | 8 | **Disk, mounts & storage df du lsblk** | Filesystems, inodes, LVM basics, full-disk triage | Cupboard full vs too many small items (inodes) | Diagnose disk full: space vs inodes vs deleted-open file |
| ☐ | 9 | **Memory, CPU & performance top vmstat iostat** | Load average, swap, IO wait, saturation | Kitchen: cooks busy vs waiting for ingredients delivery | Explain load 8 on 4 cores; find memory hog |
| ☐ | 10 | **Networking tools ip ss curl dig tcpdump** | Interfaces, routes, listening ports, packet capture | Check address, open doors, phonebook, listen on line | Debug connection refused vs timeout vs DNS failure |
| ☐ | 11 | **Logs & journald log rotation** | /var/log, journalctl filters, rsyslog, rotation/compression | CCTV recordings kept 30 days, older overwritten | Find errors since boot; configure logrotate |
| ☐ | 12 | **Cron & timers scheduling** | crontab syntax, systemd timers, locking, logging | Alarm clock for backups/reports; avoid overlapping runs | Nightly backup cron with flock and failure alert |
| ☐ | 13 | **Bash scripting functions & error handling** | Variables, loops, conditionals, traps, quoting discipline | Recipe with steps, checks, cleanup if interrupted | Backup script with trap, dry-run, set -euo pipefail |
| ☐ | 14 | **Environment variables & PATH** | Shell vs exported vars, profile files, secrets caution | Name tags visible to child processes; PATH = search streets | Debug command not found; .bashrc vs .profile |
| ☐ | 15 | **Archives, compression & rsync** | tar/gzip/zstd, rsync incremental sync, checksums | Packing suitcase compressed; sync only changed clothes | Backup+restore with tar; rsync dry-run then real |
| ☐ | 16 | **Git on Linux daily workflow** | clone/branch/commit/rebase/stash, SSH keys, hooks | Track changes in a shared notebook with branches | Resolve merge conflict; interactive rebase safely |
| ☐ | 17 | **Docker basics images containers volumes** | Image layers, container isolation, ports, volumes, compose | Standard tiffin box runs same meal anywhere; volume = fridge | Dockerize Java app; compose app+DB with healthcheck |
| ☐ | 18 | **Firewall & hardening ufw/fail2ban** | Default deny, allow needed ports, updates, audit | Lock all doors, open only reception; ban repeated wrong keys | Harden fresh VPS checklist and verify with ss/nmap own host |
| ☐ | 19 | **Monitoring & alerting basics** | Metrics, thresholds, uptime checks, dashboards | Watchman + alarm only when action needed, not noise | Node exporter style checks; alert on disk>85% with runbook |
| ☐ | 20 | **Backup, restore & disaster recovery** | 3-2-1 rule, tested restores, RPO/RTO | Copies at home, bank locker, cloud; practice opening locker | Restore drill timed; document gaps and fix |


## Capstone: prove all 7 tracks together

Build **Order Platform** end-to-end:

- **DSA:** top-K products (heap), search suggestions (trie), delivery route (Dijkstra).
- **System Design:** estimation, cache, queue, rate limiter, SLO dashboard.
- **SQL:** normalized schema, indexes, window-function reports, transactions.
- **APIs:** REST + OpenAPI, JWT/RBAC, idempotent payment, cursor pagination.
- **Microservices:** order/payment/inventory, outbox + saga, circuit breaker, tracing.
- **Networks:** DNS + HTTPS, reverse proxy, CDN for images, troubleshooting runbook.
- **Linux:** systemd/Docker deploy, logs, cron backup, firewall, monitoring alerts.

Done when: a stranger can clone, run, test, and understand the system from the README alone.

## Interview readiness checklist

- [ ] Explain any 20 random concepts in plain English in under 2 minutes each.
- [ ] Give a real-life example and one failure mode per concept.
- [ ] Whiteboard 5 systems: URL shortener, chat, feed, payment, notifications.
- [ ] Write SQL joins/window functions/index fixes without searching.
- [ ] Debug live: DNS failure, TLS error, disk full, slow query, N+1, deadlock.
- [ ] Defend trade-offs: consistency vs availability, monolith vs microservices, cache vs DB.

## Contributing

Improvements welcome: clearer examples, corrections, proof tasks, translations. See [CONTRIBUTING.md](CONTRIBUTING.md). Keep examples original and practical.

## License

MIT — see [LICENSE](LICENSE). Learn it, teach it, build with it.

---

**CodeWithJazz** · Learn simply. Build honestly. Prove it in public.
