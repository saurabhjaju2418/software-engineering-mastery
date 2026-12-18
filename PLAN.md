# Software Engineering Mastery — Full Detailed Plan

![Tracks](https://img.shields.io/badge/Tracks-7-blue) ![Concepts](https://img.shields.io/badge/Concepts-140-success) ![Level](https://img.shields.io/badge/Level-Beginner%20to%20Advanced-orange) ![Java](https://img.shields.io/badge/Java-21-red) ![License](https://img.shields.io/badge/License-MIT-green) ![Status](https://img.shields.io/badge/Status-Active-brightgreen) ![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-purple)

## Goal
In 14 weeks, move 140 core concepts across 7 tracks from 'heard of it' to 'can explain, apply, and defend trade-offs' — with visible proof for every concept.

## Principles
1. Plain English first, jargon second.
2. Every concept needs a real-life example.
3. No tick without proof (code/query/diagram/command/design note).
4. Trade-offs and failure modes are part of mastery, not extra.
5. Spaced review at 1/7/30 days; teach to retain.
6. Build one capstone integrating all tracks.

## Weekly schedule (10 concepts/week, ~90 min/day, 6 days/week)
| Week | Track A (5) | Track B (5) | Proof of week |
|---|---|---|---|
| 1 | DSA 1-5 | SQL 1-5 | Arrays/hash/window problems; shop schema+joins |
| 2 | DSA 6-10 | APIs 1-5 | Stack/queue/binary search; REST CRUD+errors |
| 3 | DSA 11-15 | Linux 1-5 | Recursion/tree/heap; shell+text pipelines |
| 4 | DSA 16-20 | Networks 1-5 | Trie/graph/DP; OSI/IP/DNS/TCP labs |
| 5 | System Design 1-5 | APIs 6-10 | Estimation/cache/sharding; auth/pagination/idempotency |
| 6 | System Design 6-10 | SQL 6-10 | Replication/queues; window/index/transactions |
| 7 | Microservices 1-5 | Linux 6-10 | Contexts/saga intro; systemd/disk/network debug |
| 8 | Microservices 6-10 | Networks 6-10 | Outbox/resilience; HTTP/TLS/WebSocket/CDN |
| 9 | SQL 11-15 | APIs 11-15 | Normalization/pagination; caching/OpenAPI/webhooks |
| 10 | System Design 11-15 | Linux 11-15 | Search/feed/geo; logs/cron/bash/git |
| 11 | Microservices 11-15 | Networks 11-15 | Tracing/k8s/CI-CD; NAT/routing/proxies/VPN |
| 12 | System Design 16-20 | SQL 16-20 + APIs 16-20* | Saga/observability/security; performance+API security |
| 13 | Microservices 16-20 + Networks 16-20 + Linux 16-20* | Revision | CQRS/scaling; troubleshooting drills; 5 mocks |
| 14 | Capstone | Capstone | Order Platform demo + README + design review |

*Weeks 12-13 are consolidation weeks: remaining concepts are review-heavy; extend to 16 weeks if work schedule demands — consistency beats speed.

## Daily template
- 0-20 min: learn 1-2 concepts, write plain-English note + own example.
- 20-60 min: proof task.
- 60-75 min: spaced review of due concepts.
- 75-90 min: teach-note / LinkedIn-style summary / commit proof.

## Proof standards
- DSA: solution + complexity + edge cases.
- System Design: diagram + estimation + trade-off table + failure modes.
- SQL: schema/query + EXPLAIN or result proof.
- APIs: endpoint + OpenAPI + tests + error cases.
- Microservices: sequence diagram + failure/compensation path.
- Networks: command output (dig/curl/tcpdump) + explanation.
- Linux: command transcript + what broke/how fixed.

## Assessment gates
- End Week 4: 40 concepts ticked, DSA+SQL+API basics mock.
- End Week 8: design one system end-to-end, debug Linux/network drill.
- End Week 12: full mock loop (DSA + design + SQL + API).
- End Week 14: capstone demo; random-20 concept teach-back.

## Risks & fixes
| Risk | Fix |
|---|---|
| Tutorial hell | Proof task same day, no passive binge |
| Forgetting | 1/7/30 review + teach notes |
| Too broad | 10/week cap; depth via capstone |
| Work overload | 45-min minimum day: 1 concept + review |
| Fake ticking | Checkbox only after proof linked |

## After mastery
Pick one specialization (distributed systems / data / platform / AI engineering), contribute open source, publish weekly teach-notes, and repeat capstone at 10x scale assumptions.
