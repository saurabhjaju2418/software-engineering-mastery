# Code Examples — 140 concepts, runnable

Every one of the 140 concepts in the [main README](../README.md) has a small,
runnable program here. No frameworks, no build tool, no dependencies — clone
and run. Each demo prints labelled output and explains the idea in plain
English with a real-life example in its comments.

## Run everything

```bash
# Java 21 single-file programs (DSA, System Design, APIs, Microservices, Networks)
java examples/01-dsa/DsaExamples.java
java examples/02-system-design/SystemDesignExamples.java
java examples/04-apis/ApiExamples.java
java examples/05-microservices/MicroservicesExamples.java
java examples/06-networks/NetworksExamples.java

# SQL — runs end-to-end on a fresh SQLite database
sqlite3 :memory: < examples/03-sql/sql-examples.sql

# Linux — safe: demos run in a temp sandbox, privileged commands are print-only
bash examples/07-linux/linux-examples.sh
```

## What's inside

| # | Track | File | Language | Concepts |
|---|---|---|---|---:|
| 1 | DSA — Data Structures & Algorithms | [01-dsa/DsaExamples.java](01-dsa/DsaExamples.java) | Java 21 | 20 |
| 2 | System Design | [02-system-design/SystemDesignExamples.java](02-system-design/SystemDesignExamples.java) | Java 21 | 20 |
| 3 | SQL & Databases | [03-sql/sql-examples.sql](03-sql/sql-examples.sql) | SQL (SQLite-runnable, Postgres notes) | 20 |
| 4 | APIs | [04-apis/ApiExamples.java](04-apis/ApiExamples.java) | Java 21 (JDK only) | 20 |
| 5 | Microservices | [05-microservices/MicroservicesExamples.java](05-microservices/MicroservicesExamples.java) | Java 21 | 20 |
| 6 | Computer Networks | [06-networks/NetworksExamples.java](06-networks/NetworksExamples.java) | Java 21 | 20 |
| 7 | Linux & DevOps Foundations | [07-linux/linux-examples.sh](07-linux/linux-examples.sh) | Bash | 20 |

## How each file is organised

- One clearly commented section/method per concept, **in the same order** as
  the track table in the main README — concept #7 in the table is demo #7 in
  the file.
- Real-life flavoured inputs throughout: flight seat maps and PNR lookups
  (DSA), OTP rate limits and double-tap payments (System Design / APIs),
  order-payment-inventory sagas (Microservices), CIDR maths and TLS checks
  (Networks), log pipelines and backup drills (Linux).
- Deterministic output: no randomness, no external network calls, simulated
  clocks where time matters — so you can diff your run against the expected
  output written in the comments.
- System-design and microservice concepts that normally need a cluster
  (load balancing, sharding, circuit breakers, outbox, sagas…) are honest
  in-memory simulations of the real mechanism, not diagrams pretending to be
  code.

## How to learn from them (the 4-step loop)

1. **Understand** — read the concept row in the main README.
2. **Connect** — read the real-life example in the demo's header comment.
3. **Prove** — run the file, then change one input and predict the new output
   before re-running. Break it on purpose; fix it.
4. **Review** — after 1/7/30 days, re-derive the demo from memory in a blank
   file. Tick the checkbox only then.

## Requirements

- JDK 21+ for the Java files (`java --version`). Single-file source launch —
  no `javac`, Maven or Gradle needed.
- `sqlite3` 3.39+ for the SQL file (window functions, RIGHT/FULL JOIN).
  Postgres equivalents are noted in comments where syntax differs.
- Bash + standard Linux tools for the shell file. It never uses `sudo`,
  never touches system files, and cleans up its own temp sandbox.
