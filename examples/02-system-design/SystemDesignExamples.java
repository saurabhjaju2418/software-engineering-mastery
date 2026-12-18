import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * System Design track (README concepts 1-20) as small, runnable simulations.
 *
 * <p>Run with Java 21: {@code java SystemDesignExamples.java}
 * No external dependencies, no network, no file I/O, no randomness, no sleeping.
 * Every demo is deterministic, so the output is identical on every run.
 * Real-life flavour: flights, food delivery, payments, chat and cabs.
 */
public class SystemDesignExamples {

    public static void main(String[] args) {
        System.out.println("=== System Design: 20 concept demos ===");
        requirementsAndEstimation();
        loadBalancing();
        cachingAndCdn();
        databaseChoiceSqlVsNoSql();
        shardingAndPartitioning();
        replicationAndFailover();
        consistencyModelsCapPacelc();
        messageQueuesAndPubSub();
        rateLimitingAndThrottling();
        idempotency();
        apiGatewayAndBff();
        searchAndIndexing();
        fileMediaStorageAndProcessing();
        notificationsSystem();
        feedTimelineDesign();
        geoLocationSystems();
        distributedTransactionsAndSagas();
        observabilityAndSlos();
        securityAndAbusePrevention();
        costCapacityAndEvolution();
        System.out.println("\nDone: all 20 system-design demos ran.");
    }

    private static void header(int number, String title) {
        System.out.println("\n--- " + number + ". " + title + " ---");
    }

    // ------------------------------------------------------------------
    // 1. Requirements & estimation
    // Plain English: decide what the system must do, then estimate load
    // BEFORE choosing servers. Numbers first, architecture second.
    // Real life: a chat app's messages/day decides its server bill.
    // ------------------------------------------------------------------
    private static void requirementsAndEstimation() {
        header(1, "Requirements & estimation");
        // Functional: send/read messages. Non-functional: p95 < 200 ms,
        // 99.9% availability, messages must not be lost.
        long dailyActiveUsers = 10_000_000L;
        long messagesPerUserPerDay = 20;
        long messagesPerDay = dailyActiveUsers * messagesPerUserPerDay;
        double averageQps = messagesPerDay / 86_400.0;
        double peakQps = averageQps * 3; // lunch/evening spike factor
        long bytesPerMessage = 200; // text + metadata, before media
        double storageGbPerDay = messagesPerDay * bytesPerMessage / 1_000_000_000.0;
        double bandwidthMbps = peakQps * bytesPerMessage * 8 / 1_000_000.0;

        System.out.printf("Messages/day      : %,d%n", messagesPerDay);
        System.out.printf("Average / peak QPS: %,.0f / %,.0f%n", averageQps, peakQps);
        System.out.printf("Storage/day       : %.1f GB (x3 replicas = %.1f GB)%n",
                storageGbPerDay, storageGbPerDay * 3);
        System.out.printf("Peak bandwidth    : %.1f Mbps%n", bandwidthMbps);
        System.out.println("Lesson: peak, not average, sizes the fleet; add headroom.");
    }

    // ------------------------------------------------------------------
    // 2. Load balancing
    // Plain English: spread requests over healthy servers so no single
    // machine becomes the bottleneck or the single point of failure.
    // Real life: airport counters - join the shortest open counter.
    // ------------------------------------------------------------------
    private static void loadBalancing() {
        header(2, "Load balancing");
        List<String> servers = List.of("api-1", "api-2", "api-3");

        // Round-robin: simple, fair when requests cost about the same.
        System.out.print("Round-robin       : ");
        for (int i = 0; i < 7; i++) {
            System.out.print(servers.get(i % servers.size()) + " ");
        }
        System.out.println();

        // Least-connections: better when request costs vary a lot.
        Map<String, Integer> active = new LinkedHashMap<>();
        active.put("api-1", 12);
        active.put("api-2", 3);
        active.put("api-3", 8);
        String leastBusy = active.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElseThrow().getKey();
        System.out.println("Least-connections : next request -> " + leastBusy
                + " (only " + active.get(leastBusy) + " active)");

        // Consistent hashing: same key -> same server, and removing one
        // server remaps only its slice of keys (great for caches/shards).
        TreeMap<Integer, String> ring = new TreeMap<>();
        for (String server : servers) {
            for (int vnode = 0; vnode < 50; vnode++) { // virtual nodes smooth load
                ring.put(hash(server + "#" + vnode), server);
            }
        }
        for (String userId : List.of("user-42", "user-42", "user-7")) {
            int point = hash(userId);
            Map.Entry<Integer, String> owner = ring.ceilingEntry(point);
            if (owner == null) {
                owner = ring.firstEntry(); // wrap around the ring
            }
            System.out.println("Consistent hash   : " + userId + " -> " + owner.getValue());
        }
    }

    private static int hash(String key) {
        return Math.floorMod(key.hashCode(), 1_000_000);
    }

    // ------------------------------------------------------------------
    // 3. Caching & CDN
    // Plain English: keep hot data close and fast; accept slightly stale
    // data in exchange for speed, and plan how entries expire (TTL).
    // Real life: the menu photo is served from a nearby CDN edge, not
    // from the origin kitchen server on every single view.
    // ------------------------------------------------------------------
    private static void cachingAndCdn() {
        header(3, "Caching & CDN");
        int capacity = 3;
        // LRU cache: access-order LinkedHashMap evicting the eldest entry.
        Map<String, String> lru = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > capacity;
            }
        };
        lru.put("biryani", "Rs.299");
        lru.put("pizza", "Rs.499");
        lru.put("dosa", "Rs.149");
        lru.get("biryani");          // touch -> biryani becomes most-recent
        lru.put("burger", "Rs.199"); // evicts pizza (least recently used)
        System.out.println("LRU cache contents: " + lru.keySet() + " (pizza evicted)");

        // TTL: an entry is only valid until its expiry time (simulated clock).
        Map<String, Long> expiryByKey = Map.of("flight-price", 100L);
        long nowSeconds = 120L;
        boolean fresh = nowSeconds < expiryByKey.get("flight-price");
        System.out.println("TTL check         : flight-price fresh=" + fresh
                + " -> refetch from origin, never serve stale fares silently");

        // CDN: pick the edge location nearest to the user.
        Map<String, Integer> edgeLatencyMs = Map.of("Mumbai", 18, "Frankfurt", 95, "Virginia", 210);
        String nearest = edgeLatencyMs.entrySet().stream()
                .min(Map.Entry.comparingByValue()).orElseThrow().getKey();
        System.out.println("CDN edge for user : " + nearest + " (" + edgeLatencyMs.get(nearest)
                + " ms) instead of origin in Virginia (210 ms)");
        System.out.println("Watch out: cache stampede - use a lock/request coalescing on miss.");
    }

    // ------------------------------------------------------------------
    // 4. Database choice SQL vs NoSQL
    // Plain English: choose by access pattern and consistency needs,
    // not by fashion. Joins/transactions -> SQL; flexible documents and
    // simple key lookups at huge scale -> NoSQL.
    // Real life: bank ledger needs transactions; a product catalog with
    // wildly different attributes per product suits documents.
    // ------------------------------------------------------------------
    private static void databaseChoiceSqlVsNoSql() {
        header(4, "Database choice SQL vs NoSQL");
        // SQL model: normalised tables joined at read time.
        Map<Integer, String> customers = Map.of(1, "Asha", 2, "Ravi");
        List<int[]> orderRows = List.of(new int[]{101, 1}, new int[]{102, 2}); // orderId, customerId
        for (int[] row : orderRows) {
            System.out.println("SQL join          : order " + row[0] + " -> " + customers.get(row[1]));
        }
        // NoSQL document model: everything for one product in one document,
        // attributes differ per product, read in a single key lookup.
        Map<String, Map<String, String>> catalog = new LinkedHashMap<>();
        catalog.put("phone-1", Map.of("brand", "Acme", "ram", "8GB", "camera", "50MP"));
        catalog.put("shoes-1", Map.of("brand", "RunFast", "size", "UK9", "colour", "red"));
        catalog.forEach((id, doc) -> System.out.println("NoSQL document    : " + id + " " + doc));
        System.out.println("Rule: need multi-row transactions/joins? SQL. "
                + "Known key, flexible shape, massive write scale? NoSQL.");
    }

    // ------------------------------------------------------------------
    // 5. Sharding & partitioning
    // Plain English: split data by a shard key so one machine is not the
    // ceiling. The hard parts: hot shards and cross-shard queries.
    // Real life: a library split by surname ranges across floors.
    // ------------------------------------------------------------------
    private static void shardingAndPartitioning() {
        header(5, "Sharding & partitioning");
        int shardCount = 4;
        Map<Integer, Integer> rowsPerShard = new TreeMap<>();
        for (int userId = 1; userId <= 100; userId++) {
            int shard = Math.floorMod(userId * 31, shardCount); // hash of shard key
            rowsPerShard.merge(shard, 1, Integer::sum);
        }
        System.out.println("Hash sharding     : rows per shard " + rowsPerShard);

        // Celebrity problem: one hot key lands entirely on one shard.
        Map<String, Integer> requestsPerShard = new TreeMap<>();
        for (int i = 0; i < 90; i++) {
            requestsPerShard.merge("shard-of-celebrity", 1, Integer::sum);
        }
        for (int i = 0; i < 10; i++) {
            requestsPerShard.merge("other-shards", 1, Integer::sum);
        }
        System.out.println("Hot shard         : " + requestsPerShard
                + " -> fix: cache the hot key, split it, or fan out reads");
        System.out.println("Choose a shard key with high cardinality and even access.");
    }

    // ------------------------------------------------------------------
    // 6. Replication & failover
    // Plain English: keep copies so reads scale and a dead primary can be
    // replaced. The price is replication lag: replicas may be behind.
    // Real life: captain unwell -> co-pilot takes over the flight.
    // ------------------------------------------------------------------
    private static void replicationAndFailover() {
        header(6, "Replication & failover");
        // Primary accepts writes at version 5; replica has applied up to 3.
        int primaryVersion = 5;
        int replicaVersion = 3;
        System.out.println("Replica lag       : primary v" + primaryVersion
                + ", replica v" + replicaVersion + " (2 writes behind)");
        System.out.println("Read-your-writes  : route the writer's next read to the primary "
                + "until the replica catches up to v" + primaryVersion);

        // Failover: elect the most up-to-date replica, bump the term so the
        // old primary (if it returns) cannot accept writes (split-brain guard).
        Map<String, Integer> replicaVersions = Map.of("replica-a", 5, "replica-b", 3);
        String newPrimary = replicaVersions.entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElseThrow().getKey();
        int term = 2;
        System.out.println("Failover          : " + newPrimary + " promoted, term=" + term
                + "; stale primary with term=1 is fenced off");
    }

    // ------------------------------------------------------------------
    // 7. Consistency models CAP/PACELC
    // Plain English: during a network partition you must choose -
    // stay consistent (reject some writes, CP) or stay available
    // (accept writes and reconcile later, AP). You cannot have both.
    // Real life: two offline bank branches cannot both debit the last Rs.100.
    // ------------------------------------------------------------------
    private static void consistencyModelsCapPacelc() {
        header(7, "Consistency models CAP/PACELC");
        int balanceBranchA = 100;
        int balanceBranchB = 100; // same account, partition between branches

        // CP choice (payments): refuse the second debit while partitioned.
        System.out.println("CP (payments)     : branch A debits Rs.100 OK; branch B must "
                + "REJECT until partition heals - consistency over availability");

        // AP choice (likes/feed): accept both, reconcile afterwards.
        balanceBranchA -= 100;
        balanceBranchB -= 100;
        System.out.println("AP (likes/feed)   : both sides accepted; merged balance would be Rs."
                + (100 - (100 - balanceBranchA) - (100 - balanceBranchB))
                + " -> needs compensation/conflict resolution");
        System.out.println("PACELC adds: even without a partition, trade latency vs consistency.");
    }

    // ------------------------------------------------------------------
    // 8. Message queues & pub-sub
    // Plain English: decouple producer from consumer. The queue buffers
    // spikes, consumers work at their own pace, failures retry and
    // eventually land in a dead-letter queue (DLQ) for inspection.
    // Real life: restaurant order tickets - the kitchen is not blocked
    // by the waiter, and one bad ticket does not stop the line.
    // ------------------------------------------------------------------
    private static void messageQueuesAndPubSub() {
        header(8, "Message queues & pub-sub");
        Deque<String> queue = new ArrayDeque<>(List.of("order-1", "order-2", "bad-order"));
        List<String> deadLetterQueue = new ArrayList<>();
        while (!queue.isEmpty()) {
            String job = queue.poll();
            int attempts = 0;
            boolean done = false;
            while (!done && attempts < 3) { // bounded retries with (simulated) backoff
                attempts++;
                done = !job.equals("bad-order"); // poison message never succeeds
            }
            if (done) {
                System.out.println("Queue consumer    : processed " + job + " in " + attempts + " attempt(s)");
            } else {
                deadLetterQueue.add(job);
                System.out.println("Queue consumer    : " + job + " failed 3x -> DLQ " + deadLetterQueue);
            }
        }
        // Pub-sub: one event, many independent subscribers.
        Map<String, List<String>> subscribers = Map.of(
                "OrderPlaced", List.of("kitchen", "billing", "delivery"));
        subscribers.get("OrderPlaced").forEach(sub ->
                System.out.println("Pub-sub           : OrderPlaced -> " + sub + " reacts independently"));
    }

    // ------------------------------------------------------------------
    // 9. Rate limiting & throttling
    // Plain English: cap how fast a client may call you, to protect the
    // system and keep things fair. Token bucket allows small bursts;
    // sliding window is stricter and smoother.
    // Real life: only 5 OTP requests/hour stops SMS abuse and cost blow-up.
    // ------------------------------------------------------------------
    private static void rateLimitingAndThrottling() {
        header(9, "Rate limiting & throttling");
        // Token bucket: capacity 3, refills 1 token per simulated second.
        double tokens = 3;
        long lastRefillSecond = 0;
        long[] requestTimes = {0, 0, 0, 0, 1, 3}; // simulated clock, no sleeping
        for (long now : requestTimes) {
            tokens = Math.min(3, tokens + (now - lastRefillSecond) * 1.0);
            lastRefillSecond = now;
            if (tokens >= 1) {
                tokens -= 1;
                System.out.println("Token bucket t=" + now + "s: ALLOW (tokens left " + tokens + ")");
            } else {
                System.out.println("Token bucket t=" + now + "s: REJECT 429, Retry-After: 1s");
            }
        }
        // Sliding window: count requests in the last 60 seconds.
        List<Long> hits = new ArrayList<>(List.of(10L, 20L, 30L, 40L, 50L));
        long now = 65;
        hits.removeIf(t -> t <= now - 60);
        System.out.println("Sliding window    : " + hits.size()
                + " hits in last 60s (limit 5) -> next request allowed=" + (hits.size() < 5));
    }

    // ------------------------------------------------------------------
    // 10. Idempotency & exactly-once illusion
    // Plain English: retries are inevitable, so make repeating a request
    // safe. Store the result under the client's idempotency key and
    // replay it instead of charging twice. Exactly-once delivery is an
    // illusion; at-least-once + idempotency is the practical answer.
    // Real life: double-tapping Pay must charge once, not twice.
    // ------------------------------------------------------------------
    private static void idempotency() {
        header(10, "Idempotency & exactly-once illusion");
        Map<String, String> receiptByKey = new HashMap<>();
        int[] chargeCount = {0};
        for (int attempt = 1; attempt <= 3; attempt++) {
            String key = "pay-key-123"; // same key on every retry
            String receipt = receiptByKey.computeIfAbsent(key, k -> {
                chargeCount[0]++;
                return "receipt-9001 for Rs.499";
            });
            System.out.println("Attempt " + attempt + "        : " + receipt
                    + " (real charges so far: " + chargeCount[0] + ")");
        }
        System.out.println("Lesson: same key + same payload = replay; same key + "
                + "different payload = reject as a client bug.");
    }

    // ------------------------------------------------------------------
    // 11. API gateway & BFF
    // Plain English: one front door for auth, routing, rate limits and
    // logging. A Backend-for-Frontend shapes/aggregates data per client
    // so the mobile app makes one call instead of five.
    // Real life: hotel reception checks ID and routes you correctly.
    // ------------------------------------------------------------------
    private static void apiGatewayAndBff() {
        header(11, "API gateway & BFF");
        Map<String, String> routes = Map.of(
                "/flights", "flight-service",
                "/hotels", "hotel-service",
                "/payments", "payment-service");
        List<String[]> requests = List.of(
                new String[]{"/flights", "valid-token"},
                new String[]{"/payments", "no-token"},
                new String[]{"/unknown", "valid-token"});
        for (String[] request : requests) {
            String path = request[0];
            if (!request[1].equals("valid-token")) {
                System.out.println("Gateway " + path + " -> 401 (auth checked at the door)");
            } else if (!routes.containsKey(path)) {
                System.out.println("Gateway " + path + " -> 404 (no route)");
            } else {
                System.out.println("Gateway " + path + " -> " + routes.get(path));
            }
        }
        // BFF aggregation: one screen, three services, partial failure tolerated.
        Map<String, String> tripScreen = new LinkedHashMap<>();
        tripScreen.put("flight", "EK364 04:00");
        tripScreen.put("hotel", "Sea-view room");
        tripScreen.put("weather", "unavailable (degraded, screen still loads)");
        System.out.println("BFF /trip-screen  : " + tripScreen);
    }

    // ------------------------------------------------------------------
    // 12. Search & indexing systems
    // Plain English: an inverted index maps each word to the documents
    // containing it, so search never scans every document.
    // Real life: the index at the back of a book finds 'refund' instantly.
    // ------------------------------------------------------------------
    private static void searchAndIndexing() {
        header(12, "Search & indexing systems");
        Map<Integer, String> docs = new LinkedHashMap<>();
        docs.put(1, "refund for cancelled flight");
        docs.put(2, "flight delay and refund policy");
        docs.put(3, "hotel booking confirmation");
        Map<String, Set<Integer>> invertedIndex = new HashMap<>();
        docs.forEach((docId, text) -> {
            for (String word : text.split(" ")) {
                invertedIndex.computeIfAbsent(word, w -> new HashSet<>()).add(docId);
            }
        });
        System.out.println("Inverted index    : refund -> " + invertedIndex.get("refund")
                + ", flight -> " + invertedIndex.get("flight"));
        // AND query = intersection of posting lists; rank by term frequency.
        Set<Integer> both = new HashSet<>(invertedIndex.get("refund"));
        both.retainAll(invertedIndex.get("flight"));
        System.out.println("Query refund+flight: docs " + both + " (no full scan needed)");
        System.out.println("Production adds: filters, ranking, typo tolerance, freshness.");
    }

    // ------------------------------------------------------------------
    // 13. File/media storage & processing
    // Plain English: upload straight to object storage with a presigned
    // URL, then process asynchronously (scan, thumbnails, transcode)
    // and serve via CDN. Never push big files through your API server.
    // Real life: a photo upload stores the original; sizes are generated
    // in the background while the user keeps scrolling.
    // ------------------------------------------------------------------
    private static void fileMediaStorageAndProcessing() {
        header(13, "File/media storage & processing");
        String file = "holiday-photo.jpg";
        long sizeMb = 8;
        System.out.println("1. Presigned URL  : client uploads " + file + " (" + sizeMb
                + " MB) directly to object storage (expires in 15 min)");
        List<String> pipeline = List.of(
                "virus-scan: clean",
                "thumbnail 200px: created",
                "thumbnail 800px: created",
                "metadata: stripped of GPS for privacy");
        pipeline.forEach(step -> System.out.println("2. Async pipeline : " + step));
        System.out.println("3. Delivery       : CDN URL serves the 800px version; "
                + "original stays private in the bucket");
        System.out.println("Validate type/size server-side; a renamed .exe is not a photo.");
    }

    // ------------------------------------------------------------------
    // 14. Notifications system
    // Plain English: many channels (push/SMS/email), user preferences,
    // priorities, deduplication and provider failover. Urgent flight
    // alerts must not queue behind marketing mail.
    // Real life: a flight-delay alert reaches you once, on your
    // preferred channel, immediately.
    // ------------------------------------------------------------------
    private static void notificationsSystem() {
        header(14, "Notifications system");
        // Priority queue: lower number = more urgent.
        record Notice(int priority, String text) { }
        List<Notice> pending = new ArrayList<>(List.of(
                new Notice(3, "marketing: sale ends soon"),
                new Notice(1, "flight EK364 delayed by 2 hours"),
                new Notice(2, "otp: 482913")));
        pending.sort(Comparator.comparingInt(Notice::priority));
        Set<String> sentKeys = new HashSet<>();
        Map<String, String> preferredChannel = Map.of("asha", "push", "ravi", "sms");
        for (Notice notice : pending) {
            String dedupKey = notice.text();
            if (sentKeys.add(dedupKey)) {
                System.out.println("Send p" + notice.priority() + " via "
                        + preferredChannel.get("asha") + ": " + notice.text());
            }
        }
        // Duplicate retry of the same alert is dropped by the dedup key.
        System.out.println("Retry of delay alert deduplicated: "
                + !sentKeys.add("flight EK364 delayed by 2 hours"));
        System.out.println("If push provider fails, fail over to SMS for p1 only (cost control).");
    }

    // ------------------------------------------------------------------
    // 15. Feed / timeline design
    // Plain English: fan-out on write copies a post into every follower's
    // inbox (fast reads, expensive for celebrities); fan-out on read
    // gathers posts at view time (cheap writes, slower reads). Hybrid
    // systems do both. Paginate with a cursor, not a huge OFFSET.
    // Real life: a celebrity post to 10M followers cannot be copied blindly.
    // ------------------------------------------------------------------
    private static void feedTimelineDesign() {
        header(15, "Feed / timeline design");
        int celebrityFollowers = 10_000_000;
        int normalFollowers = 200;
        int hybridThreshold = 10_000;
        System.out.println("Normal user post  : fan-out on write = " + normalFollowers
                + " inbox copies (fine)");
        System.out.println("Celebrity post    : " + celebrityFollowers + " copies avoided; "
                + "followers pull it on read (hybrid threshold " + hybridThreshold + ")");

        // Cursor pagination: remember the last seen post id, fetch older ones.
        List<Integer> postIds = List.of(105, 104, 103, 102, 101, 100);
        int pageSize = 2;
        int cursor = Integer.MAX_VALUE;
        for (int page = 1; page <= 2; page++) {
            List<Integer> pageItems = new ArrayList<>();
            for (int id : postIds) {
                if (id < cursor && pageItems.size() < pageSize) {
                    pageItems.add(id);
                }
            }
            cursor = pageItems.get(pageItems.size() - 1);
            System.out.println("Feed page " + page + "       : " + pageItems
                    + " nextCursor=" + cursor + " (stable even as new posts arrive)");
        }
    }

    // ------------------------------------------------------------------
    // 16. Geo / location systems
    // Plain English: bucket locations into grid cells (geohash/quadtree)
    // so 'nearby' checks only a few cells instead of the whole city.
    // Real life: a cab app finds drivers within 2 km instantly.
    // ------------------------------------------------------------------
    private static void geoLocationSystems() {
        header(16, "Geo / location systems");
        // Simplified geohash-ish grid: cell = rounded coordinates.
        record Driver(String name, double lat, double lon) { }
        List<Driver> drivers = List.of(
                new Driver("driver-a", 25.276, 55.296), // Dubai, near user
                new Driver("driver-b", 25.279, 55.299), // Dubai, near user
                new Driver("driver-c", 19.076, 72.877)); // Mumbai, far away
        double userLat = 25.276;
        double userLon = 55.297;
        String userCell = cell(userLat, userLon);
        System.out.println("User cell         : " + userCell);
        for (Driver driver : drivers) {
            String driverCell = cell(driver.lat(), driver.lon());
            boolean sameOrNeighbour = Math.abs(driver.lat() - userLat) < 0.02
                    && Math.abs(driver.lon() - userLon) < 0.02;
            System.out.println(driver.name() + " cell " + driverCell
                    + " -> candidate=" + sameOrNeighbour
                    + (sameOrNeighbour ? " (then exact distance check)" : " (skipped, no scan)"));
        }
        System.out.println("Real systems: geohash prefixes / quadtree + live location updates.");
    }

    private static String cell(double lat, double lon) {
        // Two decimal places is roughly a 1 km grid - good enough to demo bucketing.
        return String.format("%.2f:%.2f", lat, lon);
    }

    // ------------------------------------------------------------------
    // 17. Distributed transactions & sagas
    // Plain English: no single transaction spans services, so run local
    // steps and, on failure, run compensating actions in reverse.
    // Real life: flight booked, hotel fails -> cancel flight / refund.
    // ------------------------------------------------------------------
    private static void distributedTransactionsAndSagas() {
        header(17, "Distributed transactions & sagas");
        List<String> completedSteps = new ArrayList<>();
        Map<String, String> compensation = Map.of(
                "reserve-flight", "cancel-flight + refund",
                "charge-card", "refund-card",
                "book-hotel", "cancel-hotel");
        List<String> steps = List.of("reserve-flight", "charge-card", "book-hotel");
        for (String step : steps) {
            boolean succeeds = !step.equals("book-hotel"); // hotel is sold out
            if (succeeds) {
                completedSteps.add(step);
                System.out.println("Saga step OK      : " + step);
            } else {
                System.out.println("Saga step FAILED  : " + step + " -> compensating in reverse");
                for (int i = completedSteps.size() - 1; i >= 0; i--) {
                    System.out.println("  compensate      : " + compensation.get(completedSteps.get(i)));
                }
            }
        }
        System.out.println("Compensations must be idempotent - they may run more than once.");
    }

    // ------------------------------------------------------------------
    // 18. Observability & SLOs
    // Plain English: metrics, logs and traces tell you what the system
    // is doing; an SLO turns that into a promise with an error budget.
    // Alert on user pain (symptoms), not on every internal blip.
    // Real life: hospital monitors alarm on dangerous pulse, not each beat.
    // ------------------------------------------------------------------
    private static void observabilityAndSlos() {
        header(18, "Observability & SLOs");
        List<Integer> latenciesMs = new ArrayList<>(
                List.of(80, 95, 110, 120, 140, 160, 190, 240, 320, 900));
        latenciesMs.sort(Integer::compareTo);
        int p50 = latenciesMs.get(latenciesMs.size() / 2);
        int p95 = latenciesMs.get((int) Math.ceil(0.95 * latenciesMs.size()) - 1);
        System.out.println("Checkout latency  : p50=" + p50 + " ms, p95=" + p95
                + " ms (averages hide the slowest, angriest users)");

        double sloPercent = 99.9;                 // promise over 30 days
        double allowedDowntimeMinutes = (100 - sloPercent) / 100.0 * 30 * 24 * 60;
        double usedMinutes = 20;
        System.out.printf("SLO %.1f%%         : error budget %.1f min/month, used %.0f, "
                        + "remaining %.1f%n",
                sloPercent, allowedDowntimeMinutes, usedMinutes,
                allowedDowntimeMinutes - usedMinutes);
        System.out.println("Budget nearly spent? Freeze risky releases, fix reliability first.");
        System.out.println("Every log line carries a traceId so one request can be followed.");
    }

    // ------------------------------------------------------------------
    // 19. Security & abuse prevention
    // Plain English: layers - authenticate, authorise (ownership!),
    // validate input, hash secrets properly, rate-limit abuse.
    // Real life: bank vault + ID check + camera, not one lock.
    // Note: SHA-256 below only demos hashing; real passwords need a slow
    // password hash such as bcrypt/argon2 with a per-user salt.
    // ------------------------------------------------------------------
    private static void securityAndAbusePrevention() {
        header(19, "Security & abuse prevention");
        String password = "correct-horse-battery";
        String salt = "user-42-salt";
        String storedHash = sha256Hex(salt + password);
        System.out.println("Stored credential : salt + hash " + storedHash.substring(0, 16)
                + "... (never the plain password)");
        System.out.println("Login check       : correct password matches="
                + storedHash.equals(sha256Hex(salt + password))
                + ", wrong password matches=" + storedHash.equals(sha256Hex(salt + "wrong")));

        // Authorisation: changing an ID in the URL must not expose others' data.
        Map<Integer, String> orderOwner = Map.of(101, "asha", 102, "ravi");
        String requester = "asha";
        int requestedOrder = 102;
        boolean allowed = orderOwner.get(requestedOrder).equals(requester);
        System.out.println("Ownership check   : " + requester + " reads order " + requestedOrder
                + " allowed=" + allowed + " -> 403/404 (BOLA defence)");

        // Input validation at the boundary.
        String email = "not-an-email";
        System.out.println("Validation        : '" + email + "' valid=" + email.contains("@")
                + " -> reject early with a clear field error");
    }

    private static String sha256Hex(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    // ------------------------------------------------------------------
    // 20. Cost, capacity & evolution
    // Plain English: design for today's scale with seams for 10x.
    // Over-engineering day one burns money; under-planning burns users.
    // Real life: start as a small cafe, expand the kitchen when queues
    // prove the demand is real.
    // ------------------------------------------------------------------
    private static void costCapacityAndEvolution() {
        header(20, "Cost, capacity & evolution");
        long baseDailyRequests = 1_000_000;
        double costPerMillionRequests = 4.50; // illustrative dollars
        for (int scale : new int[]{1, 10, 100}) {
            long requests = baseDailyRequests * scale;
            double dailyCost = requests / 1_000_000.0 * costPerMillionRequests;
            String design = switch (scale) {
                case 1 -> "single app + one DB + cache";
                case 10 -> "load balancer, replicas, queue for async work";
                default -> "sharding, CDN, multi-region, dedicated platform team";
            };
            System.out.printf("%3dx scale        : %,d req/day, ~$%.2f/day -> %s%n",
                    scale, requests, dailyCost, design);
        }
        System.out.println("Track cost per request; a design you cannot afford is not a design.");
    }
}
