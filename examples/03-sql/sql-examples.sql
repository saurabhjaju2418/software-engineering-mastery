-- =====================================================================
-- Software Engineering Mastery - Track 3: SQL & Databases (20 concepts)
-- Runnable end-to-end on SQLite:   sqlite3 :memory: < sql-examples.sql
-- No dot-commands are used, so the file also runs from any SQLite driver.
-- PostgreSQL differences are shown in comments where they matter.
-- Money is stored as whole rupees in a NUMERIC column for readability;
-- in production prefer integer minor units (paise/cents) or DECIMAL.
-- Dates are ISO text ('YYYY-MM-DD') in SQLite; PostgreSQL has real
-- DATE/TIMESTAMPTZ types - use those there.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Tables, keys & relationships
--    Customer -> many orders; an order cannot point to a missing
--    customer/product. PK = identity, FK = relationship, UNIQUE and
--    CHECK protect the data even if the app has a bug.
--    PostgreSQL: same DDL works, but use BIGINT GENERATED ALWAYS AS
--    IDENTITY (or UUID) instead of INTEGER PRIMARY KEY, and enable FKs
--    are always on (SQLite needs the PRAGMA below, per connection).
-- ---------------------------------------------------------------------
SELECT '--- 1. Tables, keys & relationships ---';
PRAGMA foreign_keys = ON;

CREATE TABLE customers (
    id         INTEGER PRIMARY KEY,
    name       TEXT NOT NULL,
    email      TEXT NOT NULL UNIQUE,
    city       TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT '2026-01-01'
);

CREATE TABLE products (
    id          INTEGER PRIMARY KEY,
    name        TEXT NOT NULL,
    category    TEXT NOT NULL,
    price       NUMERIC NOT NULL CHECK (price >= 0),
    stock       INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    description TEXT NOT NULL DEFAULT '',
    attrs       TEXT NOT NULL DEFAULT '{}'   -- JSON text; JSONB in PostgreSQL
);

CREATE TABLE orders (
    id          INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(id),
    product_id  INTEGER NOT NULL REFERENCES products(id),
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    total       NUMERIC NOT NULL CHECK (total >= 0),
    status      TEXT NOT NULL CHECK (status IN ('pending','shipped','delivered','cancelled')),
    ordered_at  TEXT NOT NULL
);

INSERT INTO customers (id, name, email, city) VALUES
    (1, 'Aarav',  'aarav@example.com',  'Dubai'),
    (2, 'Zoya',   'zoya@example.com',   'Dubai'),
    (3, 'Meera',  'meera@example.com',  'Mumbai'),
    (4, 'Kabir',  'kabir@example.com',  'Delhi'),
    (5, 'Isha',   'isha@example.com',   'Mumbai'),
    (6, 'Rohan',  'rohan@example.com',  'Bengaluru'),
    (7, 'Sara',   'sara@example.com',   'Abu Dhabi'),  -- no orders yet (used in JOIN demo)
    (8, 'Vikram', 'vikram@example.com', 'Dubai');

INSERT INTO products (id, name, category, price, stock, description, attrs) VALUES
    (1, 'Wireless Headphones', 'Electronics', 4999, 50, 'Noise cancelling wireless headphones with long battery', '{"brand":"Sony","color":"black"}'),
    (2, 'Mechanical Keyboard', 'Electronics', 7499, 30, 'Hot-swappable mechanical keyboard for developers',       '{"brand":"Keychron","layout":"75%"}'),
    (3, 'Yoga Mat',            'Fitness',     1299, 80, 'Anti-slip yoga mat, 6mm thick',                            '{"color":"teal"}'),
    (4, 'Running Shoes',       'Fitness',     5999, 40, 'Lightweight running shoes for daily training',             '{"brand":"Nike","size":9}'),
    (5, 'Coffee Beans 500g',   'Grocery',      899, 200,'Single-origin arabica coffee beans, medium roast',        '{"origin":"Coorg"}'),
    (6, 'Almonds 1kg',         'Grocery',     1199, 120,'Premium California almonds',                               '{"origin":"California"}'),
    (7, 'Desk Lamp',           'Home',        1899, 60, 'LED desk lamp with adjustable brightness',                 '{"color":"white"}'),
    (8, 'Travel Backpack',     'Travel',      2999, 45, 'Water-resistant travel backpack with laptop sleeve',       '{"capacity_litres":25}');

INSERT INTO orders (id, customer_id, product_id, quantity, total, status, ordered_at) VALUES
    (1,  1, 1, 1, 4999, 'delivered', '2026-10-05'),
    (2,  1, 5, 2, 1798, 'delivered', '2026-10-20'),
    (3,  2, 4, 1, 5999, 'delivered', '2026-11-02'),
    (4,  3, 3, 2, 2598, 'shipped',   '2026-11-10'),
    (5,  3, 6, 1, 1199, 'delivered', '2026-11-15'),
    (6,  4, 2, 1, 7499, 'delivered', '2026-11-18'),
    (7,  5, 7, 1, 1899, 'pending',   '2026-12-01'),
    (8,  5, 1, 1, 4999, 'delivered', '2026-12-03'),
    (9,  6, 8, 1, 2999, 'shipped',   '2026-12-05'),
    (10, 2, 5, 3, 2697, 'delivered', '2026-12-08'),
    (11, 8, 2, 1, 7499, 'pending',   '2026-12-10'),
    (12, 4, 6, 2, 2398, 'cancelled', '2026-12-12'),
    (13, 1, 8, 1, 2999, 'delivered', '2026-12-15'),
    (14, 6, 3, 1, 1299, 'delivered', '2026-12-16');

-- Inspect the relationships SQLite recorded for orders:
PRAGMA foreign_key_list(orders);
SELECT 'seeded customers/products/orders:',
       (SELECT COUNT(*) FROM customers),
       (SELECT COUNT(*) FROM products),
       (SELECT COUNT(*) FROM orders);

-- ---------------------------------------------------------------------
-- 2. SELECT, WHERE, ORDER BY, LIMIT
--    Top latest pending orders for follow-up calls. Always add a
--    stable tie-breaker (id) so pagination order never shuffles.
-- ---------------------------------------------------------------------
SELECT '--- 2. SELECT, WHERE, ORDER BY, LIMIT ---';
SELECT id, customer_id, total, status, ordered_at
FROM orders
WHERE status = 'pending' AND total >= 1000
ORDER BY ordered_at DESC, id DESC
LIMIT 10;

-- Page 2 of delivered orders (2 per page): LIMIT + OFFSET.
SELECT id, ordered_at, total
FROM orders
WHERE status = 'delivered'
ORDER BY ordered_at DESC, id DESC
LIMIT 2 OFFSET 2;

-- ---------------------------------------------------------------------
-- 3. JOINs inner/left/right/full
--    INNER: only matches. LEFT: keep every customer, even with zero
--    orders (win-back list). RIGHT/FULL: keep unmatched rows from the
--    other/both sides (SQLite >= 3.39 and PostgreSQL support these;
--    older SQLite: swap tables and use LEFT JOIN).
-- ---------------------------------------------------------------------
SELECT '--- 3. JOINs inner/left/right/full ---';
-- Inner join: orders with customer and product names.
SELECT o.id AS order_id, c.name AS customer, p.name AS product, o.total
FROM orders o
JOIN customers c ON c.id = o.customer_id
JOIN products  p ON p.id = o.product_id
ORDER BY o.id
LIMIT 5;

-- Left join + IS NULL: customers who never ordered.
SELECT c.id, c.name, c.city
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
WHERE o.id IS NULL;

-- Full outer join: every customer and every order, matched where possible.
SELECT c.name AS customer, o.id AS order_id
FROM customers c
FULL OUTER JOIN orders o ON o.customer_id = c.id
ORDER BY c.name, o.id;

-- Self join: pairs of customers living in the same city.
SELECT a.name AS customer_a, b.name AS customer_b, a.city
FROM customers a
JOIN customers b ON b.city = a.city AND b.id > a.id
ORDER BY a.city, a.name, b.name;

-- ---------------------------------------------------------------------
-- 4. GROUP BY & HAVING
--    WHERE filters rows BEFORE grouping; HAVING filters groups AFTER
--    aggregation (e.g. only cities with revenue above a threshold).
-- ---------------------------------------------------------------------
SELECT '--- 4. GROUP BY & HAVING ---';
SELECT c.city,
       COUNT(*)        AS orders_count,
       SUM(o.total)    AS revenue,
       ROUND(AVG(o.total), 2) AS avg_order_value
FROM orders o
JOIN customers c ON c.id = o.customer_id
WHERE o.status <> 'cancelled'
GROUP BY c.city
HAVING SUM(o.total) > 5000
ORDER BY revenue DESC;

-- Revenue by month and category.
SELECT substr(o.ordered_at, 1, 7) AS month,  -- PostgreSQL: date_trunc('month', ordered_at)
       p.category,
       SUM(o.total) AS revenue
FROM orders o
JOIN products p ON p.id = o.product_id
WHERE o.status <> 'cancelled'
GROUP BY month, p.category
ORDER BY month, revenue DESC;

-- ---------------------------------------------------------------------
-- 5. Subqueries & CTEs
--    Break complex logic into readable steps. A recursive CTE walks a
--    hierarchy (org chart) without knowing its depth in advance.
-- ---------------------------------------------------------------------
SELECT '--- 5. Subqueries & CTEs ---';
-- Subquery: products priced above the average product price.
SELECT name, price
FROM products
WHERE price > (SELECT AVG(price) FROM products)
ORDER BY price DESC;

-- CTE: first find top customers by spend, then show their latest order.
WITH spend AS (
    SELECT customer_id, SUM(total) AS lifetime_spend
    FROM orders
    WHERE status <> 'cancelled'
    GROUP BY customer_id
),
top_customers AS (
    SELECT customer_id, lifetime_spend FROM spend
    ORDER BY lifetime_spend DESC LIMIT 3
)
SELECT c.name, t.lifetime_spend,
       (SELECT MAX(o.ordered_at) FROM orders o WHERE o.customer_id = c.id) AS latest_order
FROM top_customers t
JOIN customers c ON c.id = t.customer_id
ORDER BY t.lifetime_spend DESC;

-- Recursive CTE: org chart with depth and reporting path.
CREATE TABLE employees (
    id INTEGER PRIMARY KEY, name TEXT NOT NULL, manager_id INTEGER REFERENCES employees(id)
);
INSERT INTO employees (id, name, manager_id) VALUES
    (1, 'CEO', NULL), (2, 'Eng Lead', 1), (3, 'Ops Lead', 1),
    (4, 'Dev One', 2), (5, 'Dev Two', 2), (6, 'Agent One', 3);

WITH RECURSIVE org(id, name, depth, path) AS (
    SELECT id, name, 0, name FROM employees WHERE manager_id IS NULL
    UNION ALL
    SELECT e.id, e.name, o.depth + 1, o.path || ' > ' || e.name
    FROM employees e JOIN org o ON e.manager_id = o.id
)
SELECT depth, path FROM org ORDER BY path;

-- ---------------------------------------------------------------------
-- 6. Window functions
--    Row-wise analytics WITHOUT collapsing rows: RANK within a group,
--    LAG for previous-row comparison, running totals. Window functions
--    work the same in SQLite (>= 3.25) and PostgreSQL.
-- ---------------------------------------------------------------------
SELECT '--- 6. Window functions ---';
-- Rank customers by spend inside their city; ROW_NUMBER picks the top 1.
WITH spend AS (
    SELECT c.name, c.city, SUM(o.total) AS lifetime_spend
    FROM orders o JOIN customers c ON c.id = o.customer_id
    WHERE o.status <> 'cancelled'
    GROUP BY c.id, c.name, c.city
)
SELECT name, city, lifetime_spend,
       RANK()       OVER (PARTITION BY city ORDER BY lifetime_spend DESC) AS rank_in_city,
       ROW_NUMBER() OVER (PARTITION BY city ORDER BY lifetime_spend DESC) AS rn_in_city
FROM spend
ORDER BY city, rank_in_city;

-- Monthly revenue, previous month (LAG), and running total.
WITH monthly AS (
    SELECT substr(ordered_at, 1, 7) AS month, SUM(total) AS revenue
    FROM orders WHERE status <> 'cancelled'
    GROUP BY month
)
SELECT month, revenue,
       LAG(revenue) OVER (ORDER BY month) AS prev_month_revenue,
       revenue - LAG(revenue) OVER (ORDER BY month) AS change_vs_prev,
       SUM(revenue) OVER (ORDER BY month) AS running_total
FROM monthly
ORDER BY month;

-- ---------------------------------------------------------------------
-- 7. Indexes B-tree & composite
--    An index is a book index: find rows without reading every page.
--    Composite index column order matters: (status, ordered_at) serves
--    "pending orders, newest first" in one lookup. Indexes speed reads
--    but cost write time and disk - index what you actually query.
-- ---------------------------------------------------------------------
SELECT '--- 7. Indexes B-tree & composite ---';
-- Plan BEFORE the index (expect SCAN orders):
EXPLAIN QUERY PLAN
SELECT * FROM orders WHERE customer_id = 1 ORDER BY ordered_at DESC;

CREATE INDEX idx_orders_customer   ON orders(customer_id);
CREATE INDEX idx_orders_status_date ON orders(status, ordered_at DESC);
CREATE INDEX idx_customers_city    ON customers(city);
-- customers(email) is already indexed by its UNIQUE constraint.
-- PostgreSQL extras: CREATE INDEX CONCURRENTLY (no write lock),
-- partial indexes WHERE status='pending', expression/GIN indexes.

-- Plan AFTER the index (expect SEARCH orders USING INDEX):
EXPLAIN QUERY PLAN
SELECT * FROM orders WHERE customer_id = 1 ORDER BY ordered_at DESC;

-- ---------------------------------------------------------------------
-- 8. Query plans EXPLAIN ANALYZE
--    Read the plan, do not guess: SCAN vs SEARCH, which index, sorting.
--    SQLite: EXPLAIN QUERY PLAN (no timings). PostgreSQL:
--      EXPLAIN (ANALYZE, BUFFERS) SELECT ...;  -- actually runs it and
--      reports real rows/time; compare estimated vs actual rows to spot
--      stale statistics, then ANALYZE the table.
-- ---------------------------------------------------------------------
SELECT '--- 8. Query plans EXPLAIN ANALYZE ---';
EXPLAIN QUERY PLAN
SELECT c.city, SUM(o.total) AS revenue
FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE o.status = 'pending'
GROUP BY c.city
ORDER BY revenue DESC;

-- Keep planner statistics fresh after bulk loads (both engines):
ANALYZE;

-- ---------------------------------------------------------------------
-- 9. Transactions ACID & isolation
--    Bank transfer rule: debit + credit both happen or neither does.
--    BEGIN ... COMMIT is atomic; ROLLBACK undoes everything.
--    PostgreSQL isolation levels: READ COMMITTED (default),
--    REPEATABLE READ, SERIALIZABLE - trade anomalies (dirty /
--    non-repeatable / phantom reads) against concurrency.
--    SQLite: one writer at a time; WAL mode improves reader/writer
--    concurrency (PRAGMA journal_mode = WAL; on a file database).
-- ---------------------------------------------------------------------
SELECT '--- 9. Transactions ACID & isolation ---';
-- Place an order and reduce stock atomically.
BEGIN;
INSERT INTO orders (id, customer_id, product_id, quantity, total, status, ordered_at)
VALUES (15, 7, 5, 1, 899, 'pending', '2026-12-17');
UPDATE products SET stock = stock - 1 WHERE id = 5 AND stock >= 1;
COMMIT;
SELECT 'after COMMIT, order 15 exists:', COUNT(*) FROM orders WHERE id = 15;

-- A failed checkout must leave no trace.
BEGIN;
INSERT INTO orders (id, customer_id, product_id, quantity, total, status, ordered_at)
VALUES (16, 7, 5, 1, 899, 'pending', '2026-12-17');
ROLLBACK;
SELECT 'after ROLLBACK, order 16 exists (expect 0):', COUNT(*) FROM orders WHERE id = 16;

-- ---------------------------------------------------------------------
-- 10. Locking & deadlocks
--     Two people booking the last seat: one must wait. SQLite takes a
--     write lock for the whole database (BEGIN IMMEDIATE reserves it
--     early; busy_timeout makes contenders wait instead of erroring).
--     PostgreSQL locks ROWS: SELECT ... FOR UPDATE, and
--     FOR UPDATE SKIP LOCKED for job queues. Deadlock rule everywhere:
--     always lock rows/tables in the same order, keep transactions
--     short, and retry on deadlock/serialization errors.
-- ---------------------------------------------------------------------
SELECT '--- 10. Locking & deadlocks ---';
PRAGMA busy_timeout = 5000;
BEGIN IMMEDIATE;
-- Reserve one backpack only if stock remains (check-and-set in one step):
UPDATE products SET stock = stock - 1 WHERE id = 8 AND stock > 0;
SELECT 'backpack stock after reservation:', stock FROM products WHERE id = 8;
COMMIT;
-- PostgreSQL equivalent of the seat-booking critical section:
--   BEGIN;
--   SELECT stock FROM products WHERE id = 8 FOR UPDATE;
--   UPDATE products SET stock = stock - 1 WHERE id = 8 AND stock > 0;
--   COMMIT;

-- ---------------------------------------------------------------------
-- 11. Normalization 1NF-BCNF
--     Remove duplication so a fact lives in ONE place: changing a
--     customer's city updates 1 row, not 500 order rows. Denormalize
--     later only deliberately (e.g. a cached revenue column) with a
--     plan to keep the copy correct.
-- ---------------------------------------------------------------------
SELECT '--- 11. Normalization 1NF-BCNF ---';
-- The messy flat version: city repeated on every order row.
CREATE TEMP TABLE messy_flat_orders (
    order_id INTEGER, customer_name TEXT, customer_city TEXT, product_name TEXT
);
INSERT INTO messy_flat_orders VALUES
    (1, 'Aarav', 'Dubai', 'Wireless Headphones'),
    (2, 'Aarav', 'Dubai', 'Coffee Beans 500g'),
    (13, 'Aarav', 'Dubai', 'Travel Backpack');
SELECT 'flat rows repeating city Dubai:', COUNT(*) FROM messy_flat_orders WHERE customer_city = 'Dubai';
DROP TABLE messy_flat_orders;

-- Normalized version: city stored once in customers, joined when needed.
UPDATE customers SET city = 'Dubai' WHERE id = 1;  -- one row fixes every report
SELECT o.id AS order_id, c.name, c.city
FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE c.id = 1 ORDER BY o.id;

-- ---------------------------------------------------------------------
-- 12. Constraints & data integrity
--     NOT NULL, CHECK, UNIQUE, FK are the last line of defence: the
--     database rejects bad data even if an app bug sends it. Plain
--     INSERTs below that violate a constraint would ERROR; INSERT OR
--     IGNORE is used here so this script keeps running - note how the
--     bad rows are silently skipped (row count stays 1).
--     PostgreSQL: INSERT ... ON CONFLICT DO NOTHING is the equivalent.
-- ---------------------------------------------------------------------
SELECT '--- 12. Constraints & data integrity ---';
CREATE TABLE payments (
    id       INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL REFERENCES orders(id),
    txn_ref  TEXT NOT NULL UNIQUE,
    amount   NUMERIC NOT NULL CHECK (amount > 0),
    method   TEXT NOT NULL CHECK (method IN ('card','upi','cod'))
);
INSERT INTO payments (id, order_id, txn_ref, amount, method)
VALUES (1, 1, 'TXN-1001', 4999, 'card');
INSERT OR IGNORE INTO payments (id, order_id, txn_ref, amount, method)
VALUES (2, 1, 'TXN-1001', 4999, 'card');      -- duplicate txn_ref: ignored
INSERT OR IGNORE INTO payments (id, order_id, txn_ref, amount, method)
VALUES (3, 1, 'TXN-1002', -500, 'card');      -- CHECK amount > 0: ignored
-- These would fail loudly without OR IGNORE (try them by hand):
--   INSERT INTO payments VALUES (4, 999, 'TXN-1003', 100, 'card');  -- FK violation
--   INSERT INTO payments VALUES (5, 1, NULL, 100, 'card');          -- NOT NULL violation
SELECT 'payments rows (expect 1):', COUNT(*) FROM payments;

-- ---------------------------------------------------------------------
-- 13. Views & materialized views
--     A view is a saved query (always fresh, computed on read). A
--     materialized view stores the result (fast reads, stale until
--     refreshed) - manager dashboard vs nightly sales snapshot.
--     SQLite has no materialized views: use a snapshot TABLE refreshed
--     by DELETE + INSERT (below). PostgreSQL:
--       CREATE MATERIALIZED VIEW sales_snapshot AS SELECT ...;
--       REFRESH MATERIALIZED VIEW CONCURRENTLY sales_snapshot;
-- ---------------------------------------------------------------------
SELECT '--- 13. Views & materialized views ---';
CREATE VIEW customer_revenue AS
SELECT c.id AS customer_id, c.name, c.city,
       COUNT(o.id) AS orders_count,
       COALESCE(SUM(o.total), 0) AS lifetime_spend
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id AND o.status <> 'cancelled'
GROUP BY c.id, c.name, c.city;

SELECT name, city, orders_count, lifetime_spend
FROM customer_revenue ORDER BY lifetime_spend DESC LIMIT 5;

-- SQLite "materialized view": snapshot table + explicit refresh.
CREATE TABLE sales_snapshot AS
SELECT city, SUM(lifetime_spend) AS city_revenue FROM customer_revenue GROUP BY city;
SELECT 'snapshot before refresh:', city, city_revenue FROM sales_snapshot ORDER BY city_revenue DESC;
BEGIN;
DELETE FROM sales_snapshot;
INSERT INTO sales_snapshot SELECT city, SUM(lifetime_spend) FROM customer_revenue GROUP BY city;
COMMIT;
SELECT 'snapshot rows after refresh:', COUNT(*) FROM sales_snapshot;

-- ---------------------------------------------------------------------
-- 14. Stored procedures, triggers, functions
--     DB-side logic: powerful, but hidden behaviour - use sparingly.
--     Good fit: audit trails and updated_at stamps that must happen no
--     matter which app writes. SQLite has triggers but no stored
--     procedures/functions; PostgreSQL adds PL/pgSQL functions, e.g.
--       CREATE FUNCTION touch_updated_at() RETURNS trigger AS $$
--       BEGIN NEW.updated_at := now(); RETURN NEW; END; $$ LANGUAGE plpgsql;
--       CREATE TRIGGER trg_touch BEFORE UPDATE ON customers
--       FOR EACH ROW EXECUTE FUNCTION touch_updated_at();
-- ---------------------------------------------------------------------
SELECT '--- 14. Stored procedures, triggers, functions ---';
CREATE TABLE order_status_audit (
    id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL,
    old_status TEXT NOT NULL,
    new_status TEXT NOT NULL,
    changed_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE TRIGGER trg_orders_status_audit
AFTER UPDATE OF status ON orders
WHEN OLD.status <> NEW.status
BEGIN
    INSERT INTO order_status_audit (order_id, old_status, new_status)
    VALUES (OLD.id, OLD.status, NEW.status);
END;

UPDATE orders SET status = 'shipped' WHERE id = 7;  -- pending -> shipped
SELECT order_id, old_status, new_status FROM order_status_audit;

-- ---------------------------------------------------------------------
-- 15. Pagination offset vs keyset
--     OFFSET scans and discards rows, so page 5000 is slow. Keyset
--     (cursor) pagination remembers the last seen (ordered_at, id) and
--     seeks straight there with an index - same speed on every page.
-- ---------------------------------------------------------------------
SELECT '--- 15. Pagination offset vs keyset ---';
-- Offset page 3 (3 per page):
SELECT id, ordered_at, total FROM orders
ORDER BY ordered_at DESC, id DESC
LIMIT 3 OFFSET 6;

-- Keyset: page after the last row of page 2. Page 1 ends at
-- (2026-12-15, id 13), page 2 ends at (2026-12-08, id 10), so this
-- returns the same rows as the OFFSET page above, without scanning:
SELECT id, ordered_at, total FROM orders
WHERE (ordered_at, id) < ('2026-12-08', 10)   -- row-value comparison; PostgreSQL supports this too
ORDER BY ordered_at DESC, id DESC
LIMIT 3;
-- Supporting index for the sort above:
CREATE INDEX idx_orders_date_id ON orders(ordered_at DESC, id DESC);

-- ---------------------------------------------------------------------
-- 16. Full-text search & JSON columns
--     Indexed text search beats LIKE '%term%' (which cannot use a
--     B-tree index). JSON columns hold flexible attributes; query the
--     paths you need and index them if they become hot.
--     SQLite: FTS5 virtual table + json_extract (JSON1).
--     PostgreSQL: tsvector + GIN index, and JSONB:
--       ALTER TABLE products ADD COLUMN search_doc tsvector
--         GENERATED ALWAYS AS (to_tsvector('english', name || ' ' || description)) STORED;
--       CREATE INDEX idx_products_fts ON products USING GIN (search_doc);
--       SELECT name FROM products WHERE search_doc @@ plainto_tsquery('wireless headphones');
--       SELECT name FROM products WHERE attrs @> '{"brand":"Sony"}';  -- JSONB containment, GIN-indexable
-- ---------------------------------------------------------------------
SELECT '--- 16. Full-text search & JSON columns ---';
CREATE VIRTUAL TABLE product_fts USING fts5(name, description);
INSERT INTO product_fts (rowid, name, description)
SELECT id, name, description FROM products;

SELECT p.id, p.name
FROM product_fts f JOIN products p ON p.id = f.rowid
WHERE product_fts MATCH 'wireless headphones';

-- JSON path query: which products are Sony / what brand is each?
SELECT name, json_extract(attrs, '$.brand') AS brand
FROM products
WHERE json_extract(attrs, '$.brand') IS NOT NULL
ORDER BY name;

-- ---------------------------------------------------------------------
-- 17. Partitioning & archiving
--     Split a huge table by date/range: queries prune to one partition,
--     old data moves to cheaper storage. SQLite has no declarative
--     partitioning: use per-period tables + a UNION ALL view.
--     PostgreSQL:
--       CREATE TABLE orders (...) PARTITION BY RANGE (ordered_at);
--       CREATE TABLE orders_2026_q4 PARTITION OF orders
--         FOR VALUES FROM ('2026-10-01') TO ('2027-01-01');
--       -- planner prunes other partitions automatically (see EXPLAIN)
-- ---------------------------------------------------------------------
SELECT '--- 17. Partitioning & archiving ---';
CREATE TABLE orders_2026_q4 AS
SELECT * FROM orders WHERE ordered_at >= '2026-10-01' AND ordered_at < '2027-01-01';
CREATE TABLE orders_archive AS
SELECT * FROM orders WHERE ordered_at < '2026-10-01';

CREATE VIEW orders_all_periods AS
SELECT * FROM orders_archive
UNION ALL
SELECT * FROM orders_2026_q4;

SELECT 'rows in 2026-Q4 partition:', COUNT(*) FROM orders_2026_q4;
SELECT 'rows in archive partition:', COUNT(*) FROM orders_archive;
-- Pruning in action: this touches only the Q4 table.
SELECT id, ordered_at, total FROM orders_2026_q4
WHERE ordered_at >= '2026-12-01' ORDER BY ordered_at, id;

-- ---------------------------------------------------------------------
-- 18. Backup, restore & replication
--     A backup you have never restored is not a backup. Define RPO
--     (how much data loss is acceptable) and RTO (how fast you must be
--     back), then drill the restore. SQLite: use the online backup API
--     or VACUUM INTO 'backup.db' from a file database; verify with
--     PRAGMA integrity_check. PostgreSQL: pg_dump / pg_basebackup +
--     WAL archiving for point-in-time recovery (PITR); streaming
--     replicas serve reads and failover, watching replica lag.
-- ---------------------------------------------------------------------
SELECT '--- 18. Backup, restore & replication ---';
PRAGMA integrity_check;
PRAGMA page_count;
-- Snapshot-copy stand-in for a backup artifact (NOT a real backup):
CREATE TABLE backup_customers_snapshot AS SELECT * FROM customers;
SELECT 'snapshot rows match customers:',
       (SELECT COUNT(*) FROM backup_customers_snapshot) = (SELECT COUNT(*) FROM customers);
DROP TABLE backup_customers_snapshot;
-- Real commands (run outside this script):
--   sqlite3 shop.db "VACUUM INTO 'shop-backup.db'"
--   pg_dump -Fc shop > shop.dump  &&  pg_restore -d shop_restore shop.dump

-- ---------------------------------------------------------------------
-- 19. Migrations & zero-downtime changes
--     Expand-contract, like renaming a road while traffic flows:
--       1. EXPAND: add the new column (nullable / with default).
--       2. BACKFILL existing rows in small batches.
--       3. SWITCH reads/writes to the new column (dual-write if needed).
--       4. CONTRACT: drop the old column in a later release.
--     PostgreSQL: adding a column with a constant default is metadata-
--     only (fast); build indexes CONCURRENTLY to avoid write locks.
-- ---------------------------------------------------------------------
SELECT '--- 19. Migrations & zero-downtime changes ---';
-- 1+2. Expand and backfill: loyalty tier from lifetime spend.
ALTER TABLE customers ADD COLUMN loyalty_tier TEXT NOT NULL DEFAULT 'standard';
UPDATE customers
SET loyalty_tier = CASE
    WHEN (SELECT COALESCE(SUM(total), 0) FROM orders
          WHERE customer_id = customers.id AND status <> 'cancelled') >= 8000 THEN 'gold'
    WHEN (SELECT COALESCE(SUM(total), 0) FROM orders
          WHERE customer_id = customers.id AND status <> 'cancelled') >= 4000 THEN 'silver'
    ELSE 'standard'
END;
CREATE INDEX idx_customers_loyalty ON customers(loyalty_tier);
SELECT name, city, loyalty_tier FROM customers ORDER BY loyalty_tier, name;
-- 4. Contract step (later release, after app stops using an old column):
--   ALTER TABLE customers DROP COLUMN old_column;  -- SQLite >= 3.35, PostgreSQL: same

-- ---------------------------------------------------------------------
-- 20. SQL performance & anti-patterns
--     Fix list: N+1 queries (one query per row from app code),
--     SELECT * (extra data, breaks when columns change), functions on
--     indexed columns (not sargable), implicit type casts, and
--     filtering in the app what the database can filter with an index.
-- ---------------------------------------------------------------------
SELECT '--- 20. SQL performance & anti-patterns ---';
-- ANTI-PATTERN N+1: 1 query for customers, then 1 per customer for orders.
-- FIX: one JOIN + GROUP BY returns everything in a single round trip.
SELECT c.name, COUNT(o.id) AS orders_count, COALESCE(SUM(o.total), 0) AS spend
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id AND o.status <> 'cancelled'
GROUP BY c.id, c.name
ORDER BY spend DESC;

-- ANTI-PATTERN: WHERE substr(ordered_at, 1, 7) = '2026-12'  (function on column, index unusable)
-- FIX: sargable range predicate that can use idx_orders_date_id:
EXPLAIN QUERY PLAN
SELECT id, ordered_at, total FROM orders
WHERE ordered_at >= '2026-12-01' AND ordered_at < '2027-01-01'
ORDER BY ordered_at DESC, id DESC;

-- ANTI-PATTERN: SELECT * when you need two columns; also IN (SELECT ...)
-- with possible NULLs. FIX: name columns; EXISTS stops at first match.
SELECT c.id, c.name
FROM customers c
WHERE EXISTS (
    SELECT 1 FROM orders o
    WHERE o.customer_id = c.id AND o.status = 'pending'
)
ORDER BY c.id;

SELECT '--- done: all 20 SQL concepts executed ---';
