import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Microservices track (README concepts 1-20) as small, runnable simulations.
 *
 * <p>Run with Java 21: {@code java MicroservicesExamples.java}
 * No external dependencies, no network, no file I/O, no randomness, no sleeping.
 * Timeouts, latency and failures are simulated with counters, so the output
 * is identical on every run. Real-life flavour: orders, payments, delivery.
 */
public class MicroservicesExamples {

    public static void main(String[] args) {
        System.out.println("=== Microservices: 20 concept demos ===");
        monolithVsMicroservices();
        boundedContextsAndDdd();
        serviceDecompositionAndDataOwnership();
        syncCommunicationRestGrpc();
        asyncMessagingEventsAndQueues();
        sagaAndDistributedTransactions();
        outboxPattern();
        apiGatewayAndServiceDiscovery();
        configSecretsAndFeatureFlags();
        resilienceCircuitBreakerBulkhead();
        observabilityDistributedTracing();
        deploymentContainersAndKubernetes();
        cicdAndProgressiveDelivery();
        testingMicroservices();
        securityZeroTrustAndMtls();
        dataConsistencyCqrsEventSourcing();
        cachingAndPerformancePerService();
        scalingAndLoadTesting();
        failureModesAndChaosBasics();
        platformEngineeringGoldenPaths();
        System.out.println("\nDone: all 20 microservices demos ran.");
    }

    private static void header(int number, String title) {
        System.out.println("\n--- " + number + ". " + title + " ---");
    }

    // ------------------------------------------------------------------
    // 1. Monolith vs microservices
    // Plain English: start with one well-structured (modular) application;
    // split into services only when a real pain is proven - independent
    // scaling, team contention, or very different release cadences.
    // Real life: one small shop first; separate bakery/dairy/meat counters
    // only when queues and coordination justify them.
    // ------------------------------------------------------------------
    private static void monolithVsMicroservices() {
        header(1, "Monolith vs microservices");
        // A modular monolith: clear module boundaries, in-process calls.
        Map<String, List<String>> modules = new LinkedHashMap<>();
        modules.put("orders", List.of("createOrder", "cancelOrder"));
        modules.put("payments", List.of("charge", "refund"));
        modules.put("inventory", List.of("reserve", "release"));
        modules.forEach((name, api) ->
                System.out.println("Module " + name + " exposes only " + api));

        // Decision score: split only when the pain signals add up.
        Map<String, Boolean> painSignals = new LinkedHashMap<>();
        painSignals.put("one module needs 10x more scale than the rest", true);
        painSignals.put("teams block each other's releases weekly", true);
        painSignals.put("different compliance boundary for payments", true);
        painSignals.put("we just read a blog post about microservices", false);
        long score = painSignals.values().stream().filter(Boolean::booleanValue).count();
        System.out.println("Split signals     : " + score + "/4 real pains -> "
                + (score >= 3 ? "extract payments first, keep the rest modular"
                              : "stay a modular monolith for now"));
        System.out.println("Microservices trade code complexity for network/ops complexity.");
    }

    // ------------------------------------------------------------------
    // 2. Bounded contexts & DDD basics
    // Plain English: the same word means different things in different
    // parts of the business. Model each context separately and translate
    // at the boundary instead of forcing one giant shared model.
    // Real life: 'Customer' for billing (tax id, credit limit) is not
    // 'Customer' for shipping (address, delivery slot).
    // ------------------------------------------------------------------
    private static void boundedContextsAndDdd() {
        header(2, "Bounded contexts & DDD basics");
        Map<String, Map<String, String>> customerByContext = new LinkedHashMap<>();
        customerByContext.put("billing", Map.of(
                "id", "C-42", "taxId", "29ABCDE1234F", "creditLimit", "Rs.50000"));
        customerByContext.put("shipping", Map.of(
                "id", "C-42", "address", "Al Muteena, Dubai", "slot", "18:00-20:00"));
        customerByContext.put("support", Map.of(
                "id", "C-42", "language", "Hindi", "openTickets", "1"));
        customerByContext.forEach((context, model) ->
                System.out.println("Customer in " + context + " context: " + model.keySet()));
        System.out.println("Same id, different models. Context map: billing ->(CustomerId)-> "
                + "shipping; no shared Customer table, no 60-column god object.");
        System.out.println("Use each context's own language (ubiquitous language) in its code.");
    }

    // ------------------------------------------------------------------
    // 3. Service decomposition & data ownership
    // Plain English: each service owns its data and its database. Other
    // services ask through its API/events - never by reading its tables.
    // Real life: each department keeps its own register; you request a
    // copy, you do not sneak into their cupboard and edit pages.
    // ------------------------------------------------------------------
    private static void serviceDecompositionAndDataOwnership() {
        header(3, "Service decomposition & data ownership");
        Map<String, Map<String, String>> privateDatabases = new LinkedHashMap<>();
        privateDatabases.put("order-service", new HashMap<>(Map.of("order-1", "PLACED")));
        privateDatabases.put("payment-service", new HashMap<>(Map.of("pay-1", "CAPTURED")));
        privateDatabases.put("inventory-service", new HashMap<>(Map.of("sku-9", "stock=14")));

        // Allowed: ask the owning service through its API.
        String paymentStatus = paymentApiGetStatus(privateDatabases.get("payment-service"), "pay-1");
        System.out.println("Via API           : order-service asks payment-service -> " + paymentStatus);
        // Not allowed (shown for contrast, never do this in real code):
        System.out.println("Direct DB peek    : FORBIDDEN - a schema change in payment-service "
                + "would silently break order-service");
        System.out.println("No cross-service joins: compose in the caller, or replicate a "
                + "small read model from events (see concept 16).");
    }

    private static String paymentApiGetStatus(Map<String, String> paymentDb, String paymentId) {
        return paymentDb.getOrDefault(paymentId, "NOT_FOUND");
    }

    // ------------------------------------------------------------------
    // 4. Sync communication REST/gRPC
    // Plain English: request-response is simple but couples caller and
    // callee in time. Always set a timeout, retry only idempotent calls,
    // and keep a total retry budget so retries cannot melt the callee.
    // Real life: a phone call - answer now or hang up; never wait forever.
    // REST = JSON over HTTP, easy to debug. gRPC = binary protobuf,
    // generated stubs, faster - common service-to-service inside.
    // ------------------------------------------------------------------
    private static void syncCommunicationRestGrpc() {
        header(4, "Sync communication REST/gRPC");
        // Same contract, two transports: an interface hides the difference.
        InventoryClient restClient = sku -> "REST GET /stock/" + sku + " -> {\"qty\":14}";
        InventoryClient grpcClient = sku -> "gRPC GetStock(sku=" + sku + ") -> qty=14 (binary)";
        System.out.println(restClient.getStock("sku-9"));
        System.out.println(grpcClient.getStock("sku-9"));

        // Simulated timeout + bounded retry: callee takes 800 ms, budget 500 ms.
        int timeoutMs = 500;
        int[] attemptLatenciesMs = {800, 820, 120}; // first two time out, third answers
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            int latency = attemptLatenciesMs[attempt - 1];
            if (latency <= timeoutMs) {
                System.out.println("Attempt " + attempt + "        : answered in " + latency + " ms -> OK");
                break;
            }
            System.out.println("Attempt " + attempt + "        : " + latency + " ms > timeout "
                    + timeoutMs + " ms -> abort"
                    + (attempt < maxAttempts ? ", retry with backoff + jitter" : ", give up"));
        }
        System.out.println("Retry only safe/idempotent calls; a retried POST charge needs an "
                + "idempotency key.");
    }

    @FunctionalInterface
    private interface InventoryClient {
        String getStock(String sku);
    }

    // ------------------------------------------------------------------
    // 5. Async messaging events & queues
    // Plain English: publish a fact ('OrderPlaced') and let interested
    // services react independently. Producer does not wait, consumers
    // can be added later, and spikes are buffered by the queue.
    // Real life: a notice board - kitchen, billing and delivery each
    // read the same order note and act at their own pace.
    // ------------------------------------------------------------------
    private static void asyncMessagingEventsAndQueues() {
        header(5, "Async messaging events & queues");
        record Event(String type, int version, String orderId, int amountRupees) { }
        Deque<Event> queue = new ArrayDeque<>();
        queue.add(new Event("OrderPlaced", 2, "order-1", 499));
        queue.add(new Event("OrderPlaced", 2, "order-2", 1299));

        List<String> consumers = List.of("kitchen", "billing", "delivery", "analytics");
        while (!queue.isEmpty()) {
            Event event = queue.poll();
            System.out.println("Published         : " + event.type() + " v" + event.version()
                    + " " + event.orderId() + " Rs." + event.amountRupees());
            for (String consumer : consumers) {
                System.out.println("  consumed by     : " + consumer
                        + " (idempotent handler, dedup on " + event.orderId() + ")");
            }
        }
        System.out.println("Version your event schema; consumers must tolerate new fields.");
    }

    // ------------------------------------------------------------------
    // 6. Saga & distributed transactions
    // Plain English: a multi-service workflow is a chain of local
    // transactions. If a later step fails, earlier steps are undone by
    // compensating actions - there is no global rollback.
    // Orchestration = one coordinator drives the steps (shown here).
    // Choreography = services react to each other's events.
    // Real life: flight booked, hotel fails -> cancel flight, refund.
    // ------------------------------------------------------------------
    private static void sagaAndDistributedTransactions() {
        header(6, "Saga & distributed transactions");
        List<String> done = new ArrayList<>();
        Map<String, String> compensation = new LinkedHashMap<>();
        compensation.put("create-order", "cancel-order");
        compensation.put("reserve-stock", "release-stock");
        compensation.put("charge-card", "refund-card");
        compensation.put("book-shipment", "cancel-shipment");

        for (String step : compensation.keySet()) {
            boolean succeeds = !step.equals("book-shipment"); // courier unavailable
            if (succeeds) {
                done.add(step);
                System.out.println("Saga step OK      : " + step);
            } else {
                System.out.println("Saga step FAILED  : " + step + " -> compensating in reverse");
                for (int i = done.size() - 1; i >= 0; i--) {
                    System.out.println("  compensate      : " + compensation.get(done.get(i)));
                }
                System.out.println("Saga state        : COMPENSATED (customer sees a clean failure)");
            }
        }
        System.out.println("Every step and compensation must be idempotent and retryable.");
    }

    // ------------------------------------------------------------------
    // 7. Outbox pattern & reliable publishing
    // Plain English: writing the DB and publishing an event are two
    // systems - a crash between them loses or duplicates the event.
    // Fix: write the event into an outbox table in the SAME local
    // transaction; a relay publishes it afterwards (at-least-once).
    // Real life: write the cheque and the diary entry together.
    // ------------------------------------------------------------------
    private static void outboxPattern() {
        header(7, "Outbox pattern & reliable publishing");
        Map<String, String> ordersTable = new LinkedHashMap<>();
        Deque<String> outboxTable = new ArrayDeque<>();

        // One local transaction: both writes succeed or neither does.
        ordersTable.put("order-1", "PLACED");
        outboxTable.add("OrderPlaced(order-1)");
        System.out.println("Local transaction : orders=" + ordersTable + ", outbox=" + outboxTable);

        // Relay (poller/CDC) publishes, then marks the row sent. If it
        // crashes after publishing, it republishes - consumers dedup.
        List<String> published = new ArrayList<>();
        while (!outboxTable.isEmpty()) {
            String event = outboxTable.poll();
            published.add(event);
            System.out.println("Relay published   : " + event + " (consumer dedups on order id)");
        }
        System.out.println("Guarantee         : at-least-once delivery, never silently lost.");
    }

    // ------------------------------------------------------------------
    // 8. API gateway & service discovery
    // Plain English: clients call one gateway; it authenticates, routes
    // and rate-limits. Behind it, service discovery tracks which
    // instances are healthy so traffic only goes to live ones.
    // Real life: mall directory + security desk directing you to open shops.
    // ------------------------------------------------------------------
    private static void apiGatewayAndServiceDiscovery() {
        header(8, "API gateway & service discovery");
        Map<String, List<String>> registry = new LinkedHashMap<>();
        registry.put("order-service", List.of("order-1:8080 (healthy)", "order-2:8080 (healthy)"));
        registry.put("payment-service", List.of("pay-1:8080 (healthy)", "pay-2:8080 (UNHEALTHY)"));

        Map<String, String> routes = Map.of(
                "/api/orders", "order-service",
                "/api/payments", "payment-service");
        int roundRobin = 0;
        for (Map.Entry<String, String> route : routes.entrySet()) {
            List<String> healthy = registry.get(route.getValue()).stream()
                    .filter(instance -> instance.contains("(healthy)"))
                    .toList();
            String chosen = healthy.get(roundRobin++ % healthy.size());
            System.out.println("Gateway " + route.getKey() + " -> " + route.getValue()
                    + " instance " + chosen);
        }
        System.out.println("pay-2 failed its health check, so discovery removed it from rotation.");
        System.out.println("Gateway also owns: auth, TLS, rate limits, request logging.");
    }

    // ------------------------------------------------------------------
    // 9. Config, secrets & feature flags
    // Plain English: same build everywhere; behaviour changes via
    // external config. Secrets come from a secret manager, never code.
    // Feature flags decouple deploy from release and allow gradual
    // rollout with an instant kill switch.
    // Real life: same recipe, spice level per city; a flag is a trial
    // menu item served to 5% of tables first.
    // ------------------------------------------------------------------
    private static void configSecretsAndFeatureFlags() {
        header(9, "Config, secrets & feature flags");
        Map<String, String> config = new LinkedHashMap<>();
        config.put("db.url", "jdbc:postgresql://db-prod:5432/orders");
        config.put("payment.timeout.ms", "2000");
        config.put("db.password", "******** (from secret manager, rotated, never in git)");
        config.forEach((key, value) -> System.out.println("Config " + key + " = " + value));

        // Deterministic percentage rollout: hash of user id decides bucket.
        int rolloutPercent = 25;
        for (String userId : List.of("user-1", "user-2", "user-3", "user-4", "user-5")) {
            int bucket = Math.floorMod(userId.hashCode(), 100);
            System.out.println("Flag new-checkout : " + userId + " bucket=" + bucket
                    + " enabled=" + (bucket < rolloutPercent));
        }
        System.out.println("Bad release? Flip the flag off - no redeploy, no rollback drama.");
    }

    // ------------------------------------------------------------------
    // 10. Resilience circuit breaker bulkhead
    // Plain English: if a dependency keeps failing, stop calling it for
    // a while (circuit breaker) and fail fast with a fallback. Isolate
    // thread/connection pools per dependency (bulkhead) so one slow
    // dependency cannot starve everything else.
    // Real life: ship compartments - one leak does not sink the ship.
    // ------------------------------------------------------------------
    private static void resilienceCircuitBreakerBulkhead() {
        header(10, "Resilience circuit breaker bulkhead");
        int failureThreshold = 3;
        int consecutiveFailures = 0;
        String state = "CLOSED"; // CLOSED = calls flow, OPEN = fail fast
        boolean[] dependencyHealthy = {false, false, false, false, true};
        for (int call = 1; call <= dependencyHealthy.length; call++) {
            if (state.equals("OPEN")) {
                System.out.println("Call " + call + "           : breaker OPEN -> fallback "
                        + "'recommendations unavailable', dependency not hammered");
                // After a cool-down a trial call (HALF-OPEN) tests recovery.
                state = "HALF-OPEN";
                continue;
            }
            boolean ok = dependencyHealthy[call - 1];
            if (ok) {
                consecutiveFailures = 0;
                state = "CLOSED";
                System.out.println("Call " + call + "           : trial succeeded -> breaker CLOSED");
            } else {
                consecutiveFailures++;
                if (consecutiveFailures >= failureThreshold) {
                    state = "OPEN";
                }
                System.out.println("Call " + call + "           : failed (" + consecutiveFailures
                        + "/" + failureThreshold + ") -> breaker " + state);
            }
        }
        // Bulkhead: separate pools, sized per dependency.
        Map<String, Integer> pools = Map.of("payment-pool", 20, "recommendation-pool", 5);
        System.out.println("Bulkheads         : " + pools
                + " - slow recommendations can only exhaust their own 5 threads");
    }

    // ------------------------------------------------------------------
    // 11. Observability distributed tracing
    // Plain English: one correlation/trace id follows a request across
    // every service, so logs and spans stitch into a single story and
    // the slow hop is obvious.
    // Real life: parcel tracking across warehouses to find the delay.
    // ------------------------------------------------------------------
    private static void observabilityDistributedTracing() {
        header(11, "Observability distributed tracing");
        String traceId = "trace-7f3a9c";
        // Simulated spans: service, start offset ms, duration ms.
        record Span(String service, int startMs, int durationMs) { }
        List<Span> spans = List.of(
                new Span("gateway", 0, 420),
                new Span("order-service", 10, 400),
                new Span("payment-service", 40, 90),
                new Span("inventory-service", 150, 240));
        for (Span span : spans) {
            System.out.printf("[%s] %-18s start=%3d ms duration=%3d ms%n",
                    traceId, span.service(), span.startMs(), span.durationMs());
        }
        Span slowest = spans.stream()
                .max(java.util.Comparator.comparingInt(Span::durationMs))
                .orElseThrow();
        System.out.println("Bottleneck        : " + slowest.service() + " tree shows inventory "
                + "is the slow child (240 ms) - investigate there first");
        System.out.println("Structured logs carry traceId + service + level; metrics alert on "
                + "rate/errors/duration (RED).");
    }

    // ------------------------------------------------------------------
    // 12. Deployment containers & Kubernetes basics
    // Plain English: package the service as a container image so it runs
    // the same everywhere. Kubernetes keeps N replicas alive, routes
    // traffic via a Service, and uses probes to know what is healthy.
    // Real life: a standard shipping container; the port manages stacks.
    // The manifest below is text only - nothing is deployed here.
    // ------------------------------------------------------------------
    private static void deploymentContainersAndKubernetes() {
        header(12, "Deployment containers & Kubernetes basics");
        String manifest = """
                apiVersion: apps/v1
                kind: Deployment
                metadata:
                  name: order-service
                spec:
                  replicas: 3
                  selector:
                    matchLabels: { app: order-service }
                  template:
                    metadata:
                      labels: { app: order-service }
                    spec:
                      containers:
                        - name: order-service
                          image: registry.example.com/order-service:1.4.2
                          ports: [{ containerPort: 8080 }]
                          readinessProbe:   # ready to receive traffic?
                            httpGet: { path: /actuator/health/readiness, port: 8080 }
                          livenessProbe:    # alive, or restart me?
                            httpGet: { path: /actuator/health/liveness, port: 8080 }
                          resources:
                            requests: { cpu: "250m", memory: "512Mi" }
                            limits:   { cpu: "1",    memory: "1Gi" }
                """;
        System.out.println(manifest);
        System.out.println("Readiness != liveness: not-ready pods get no traffic but are "
                + "not restarted; dead pods are replaced to keep replicas=3.");
    }

    // ------------------------------------------------------------------
    // 13. CI/CD & progressive delivery
    // Plain English: every change flows build -> test -> deploy
    // automatically. Release gradually (canary/blue-green), watch the
    // metrics, and roll back automatically if they turn bad.
    // Real life: new menu in one outlet first, then everywhere if loved.
    // ------------------------------------------------------------------
    private static void cicdAndProgressiveDelivery() {
        header(13, "CI/CD & progressive delivery");
        List<String> pipeline = List.of(
                "build + unit tests", "contract tests", "image scan",
                "deploy to staging", "smoke tests", "canary 5%", "promote or rollback");
        for (int i = 0; i < pipeline.size(); i++) {
            System.out.println("Pipeline stage " + (i + 1) + "  : " + pipeline.get(i));
        }
        // Canary decision from observed metrics (simulated numbers).
        double baselineErrorPercent = 0.20;
        double canaryErrorPercent = 0.90;
        double canaryP95Ms = 640;
        double baselineP95Ms = 310;
        boolean healthy = canaryErrorPercent <= baselineErrorPercent * 2
                && canaryP95Ms <= baselineP95Ms * 1.5;
        System.out.printf("Canary metrics    : errors %.2f%% vs baseline %.2f%%, p95 %.0f ms vs %.0f ms%n",
                canaryErrorPercent, baselineErrorPercent, canaryP95Ms, baselineP95Ms);
        System.out.println("Decision          : " + (healthy
                ? "PROMOTE to 25%, then 100%"
                : "AUTO-ROLLBACK - canary is hurting users, keep the old version"));
    }

    // ------------------------------------------------------------------
    // 14. Testing microservices
    // Plain English: many fast unit tests, contract tests for the
    // handshakes between services, a few integration tests, and very
    // few slow end-to-end tests (the testing pyramid/trophy).
    // Consumer-driven contracts: the consumer states what it needs;
    // the provider's CI fails if it breaks that promise.
    // Real life: check each counter, the handshakes between counters,
    // and only rarely rehearse the full meal.
    // ------------------------------------------------------------------
    private static void testingMicroservices() {
        header(14, "Testing microservices");
        // What order-service (consumer) expects from payment-service.
        Map<String, String> expectedContract = new LinkedHashMap<>();
        expectedContract.put("paymentId", "string");
        expectedContract.put("status", "string:CAPTURED|FAILED|PENDING");
        expectedContract.put("amountRupees", "number");
        // What payment-service (provider) actually returns today.
        Map<String, Object> providerResponse = new LinkedHashMap<>();
        providerResponse.put("paymentId", "pay-1");
        providerResponse.put("status", "CAPTURED");
        providerResponse.put("amountRupees", 499);
        providerResponse.put("extraNewField", "tolerated - adding fields is compatible");

        boolean contractHolds = true;
        for (String field : expectedContract.keySet()) {
            boolean present = providerResponse.containsKey(field);
            contractHolds &= present;
            System.out.println("Contract field    : " + field + " present=" + present);
        }
        System.out.println("Contract test     : " + (contractHolds
                ? "PASS - provider may deploy"
                : "FAIL - provider broke the consumer, block the release"));
        System.out.println("Pyramid           : unit >> contract/integration >> e2e (few, critical paths)");
    }

    // ------------------------------------------------------------------
    // 15. Security zero trust & mTLS
    // Plain English: 'inside the network' is not trusted. Every service
    // proves its identity on every hop (mTLS certificates), is allowed
    // only what it needs (least privilege), and user identity/context
    // is propagated and re-checked, not assumed.
    // Real life: every internal door needs a badge, not just the gate.
    // ------------------------------------------------------------------
    private static void securityZeroTrustAndMtls() {
        header(15, "Security zero trust & mTLS");
        // Policy: which caller identity may invoke which service action.
        Map<String, Set<String>> allowedCallers = new HashMap<>();
        allowedCallers.put("payment-service.charge", Set.of("order-service"));
        allowedCallers.put("payment-service.refund", Set.of("order-service", "support-service"));
        allowedCallers.put("inventory-service.adjustStock", Set.of("warehouse-service"));

        String[][] attempts = {
                {"order-service", "payment-service.charge", "valid-cert"},
                {"recommendation-service", "payment-service.charge", "valid-cert"},
                {"order-service", "inventory-service.adjustStock", "valid-cert"},
                {"order-service", "payment-service.charge", "expired-cert"}};
        for (String[] attempt : attempts) {
            String caller = attempt[0];
            String action = attempt[1];
            boolean certValid = attempt[2].equals("valid-cert");
            boolean allowed = certValid
                    && allowedCallers.getOrDefault(action, Set.of()).contains(caller);
            System.out.println(caller + " -> " + action + " : "
                    + (allowed ? "ALLOW" : "DENY")
                    + (certValid ? "" : " (mTLS handshake failed: expired certificate)"));
        }
        System.out.println("Zero trust = authenticate + authorise every hop, encrypt in transit, "
                + "short-lived credentials, audit everything.");
    }

    // ------------------------------------------------------------------
    // 16. Data consistency & CQRS/event sourcing
    // Plain English: CQRS separates the write model (commands, rules)
    // from read models shaped for queries. Event sourcing stores the
    // sequence of facts; current state is derived by replaying them.
    // Real life: a bank statement is derived from ledger entries.
    // ------------------------------------------------------------------
    private static void dataConsistencyCqrsEventSourcing() {
        header(16, "Data consistency & CQRS/event sourcing");
        // Events are the source of truth for this order aggregate.
        List<String> events = List.of(
                "OrderPlaced(order-1, Rs.499)",
                "PaymentCaptured(order-1)",
                "ItemShipped(order-1)",
                "OrderDelivered(order-1)");
        String status = "NONE";
        for (String event : events) {
            if (event.startsWith("OrderPlaced")) {
                status = "PLACED";
            } else if (event.startsWith("PaymentCaptured")) {
                status = "PAID";
            } else if (event.startsWith("ItemShipped")) {
                status = "SHIPPED";
            } else if (event.startsWith("OrderDelivered")) {
                status = "DELIVERED";
            }
            System.out.println("Replay event      : " + event + " -> status=" + status);
        }
        // CQRS read model: denormalised view built from the same events,
        // optimised for the 'my orders' screen. Eventually consistent.
        Map<String, String> myOrdersView = Map.of("order-1", "Delivered - Rs.499 - rate your order");
        System.out.println("Read model        : " + myOrdersView
                + " (rebuildable from events at any time)");
        System.out.println("Use event sourcing where audit/history truly matters - it is not free.");
    }

    // ------------------------------------------------------------------
    // 17. Caching & performance per service
    // Plain English: cache-aside - check cache, on miss load from DB and
    // populate the cache with a TTL. Add jitter so entries do not all
    // expire together, and guard hot keys against stampedes.
    // Real life: the counter keeps today's menu handy and updates it
    // when prices change.
    // ------------------------------------------------------------------
    private static void cachingAndPerformancePerService() {
        header(17, "Caching & performance per service");
        Map<String, String> database = Map.of("menu:biryani", "Rs.299", "menu:dosa", "Rs.149");
        Map<String, String> cache = new HashMap<>();
        Map<String, Long> expirySecond = new HashMap<>();
        long nowSecond = 1_000;
        int[] dbHits = {0};

        for (String key : List.of("menu:biryani", "menu:biryani", "menu:dosa", "menu:biryani")) {
            boolean fresh = cache.containsKey(key) && expirySecond.get(key) > nowSecond;
            if (fresh) {
                System.out.println("Cache HIT         : " + key + " = " + cache.get(key));
            } else {
                dbHits[0]++;
                String value = database.get(key);
                long ttlWithJitter = 300 + Math.floorMod(key.hashCode(), 60); // 300-359 s
                cache.put(key, value);
                expirySecond.put(key, nowSecond + ttlWithJitter);
                System.out.println("Cache MISS        : " + key + " loaded from DB = " + value
                        + " (TTL " + ttlWithJitter + " s incl. jitter)");
            }
        }
        System.out.println("DB hits           : " + dbHits[0] + " for 4 reads - cache absorbed the rest");
        System.out.println("On price change, delete/update the key; never cache private data "
                + "in a shared cache without a per-user key.");
    }

    // ------------------------------------------------------------------
    // 18. Scaling & load testing
    // Plain English: stateless services scale horizontally by adding
    // replicas; the bottleneck usually moves (often to the database).
    // Load-test to find the breaking point before users do, and watch
    // p95 latency and cost per request, not just raw throughput.
    // Real life: add counters at rush hour; the kitchen may still limit.
    // ------------------------------------------------------------------
    private static void scalingAndLoadTesting() {
        header(18, "Scaling & load testing");
        int requestsPerSecondPerReplica = 400;
        int targetRps = 2_000;
        double headroomFactor = 1.5; // survive a replica loss + spike
        int replicasNeeded = (int) Math.ceil(
                targetRps * headroomFactor / requestsPerSecondPerReplica);
        System.out.println("Target            : " + targetRps + " rps, one replica handles "
                + requestsPerSecondPerReplica + " rps");
        System.out.println("Replicas needed   : " + replicasNeeded
                + " (includes 1.5x headroom; autoscale on CPU/rps, not hope)");

        // Simulated load-test ramp: latency stays flat, then knees upward.
        int[][] ramp = {{500, 90}, {1000, 110}, {1500, 150}, {2000, 260}, {2500, 720}};
        for (int[] step : ramp) {
            System.out.println("Load test         : " + step[0] + " rps -> p95 " + step[1] + " ms"
                    + (step[1] > 500 ? "  <-- knee: bottleneck found, fix before launch" : ""));
        }
        System.out.println("Little's Law      : concurrency = throughput x latency; "
                + "2000 rps x 0.25 s = 500 requests in flight.");
    }

    // ------------------------------------------------------------------
    // 19. Failure modes & chaos basics
    // Plain English: assume dependencies die, disks fill and clocks
    // skew. Practise failures deliberately (game days) in a controlled
    // way and verify fallbacks, alerts and recovery actually work.
    // Real life: a fire drill before a real fire.
    // ------------------------------------------------------------------
    private static void failureModesAndChaosBasics() {
        header(19, "Failure modes & chaos basics");
        // Simulated checkout with one dependency killed, then degraded.
        Map<String, Boolean> dependencyUp = new LinkedHashMap<>();
        dependencyUp.put("payment", true);
        dependencyUp.put("inventory", true);
        dependencyUp.put("recommendations", false); // chaos: killed on purpose

        boolean checkoutWorks = dependencyUp.get("payment") && dependencyUp.get("inventory");
        System.out.println("Chaos experiment  : recommendations killed; checkout still works="
                + checkoutWorks + " (non-critical path degrades to 'no suggestions')");
        System.out.println("Blast radius      : 1 of 3 replicas, off-peak, auto-abort if error "
                + "rate > 1% - chaos is controlled, never reckless");

        List<String> failureChecklist = List.of(
                "dependency timeout -> fallback shown, threads not exhausted",
                "instance killed -> load balancer drains, replicas replace it",
                "disk 90% full -> alert fires with a runbook link",
                "clock skew -> token expiry uses leeway, logs stay orderable");
        failureChecklist.forEach(item -> System.out.println("Verify            : " + item));
        System.out.println("Steady-state hypothesis first: 'checkout success stays >= 99.9%'.");
    }

    // ------------------------------------------------------------------
    // 20. Platform engineering & golden paths
    // Plain English: give teams a paved road - a service template with
    // logging, health checks, CI, dashboards and docs already wired -
    // so the easy way is also the safe, standard way.
    // Real life: a franchise kit every new outlet follows.
    // ------------------------------------------------------------------
    private static void platformEngineeringGoldenPaths() {
        header(20, "Platform engineering & golden paths");
        Map<String, Boolean> templateChecklist = new LinkedHashMap<>();
        templateChecklist.put("health/readiness endpoints", true);
        templateChecklist.put("structured logs with traceId", true);
        templateChecklist.put("metrics + starter dashboard + alerts", true);
        templateChecklist.put("CI: tests, contract tests, image scan", true);
        templateChecklist.put("Dockerfile + k8s manifest with probes/limits", true);
        templateChecklist.put("README: run, deploy, on-call runbook", true);
        templateChecklist.put("secrets via secret manager, no keys in git", true);
        templateChecklist.put("owner + on-call rotation recorded", false);

        long done = templateChecklist.values().stream().filter(Boolean::booleanValue).count();
        templateChecklist.forEach((item, present) ->
                System.out.println((present ? "[x] " : "[ ] ") + item));
        System.out.println("Golden path score : " + done + "/" + templateChecklist.size()
                + " - fix the missing owner/on-call before this service ships");
        System.out.println("Platform team's product is developer speed with guardrails, "
                + "measured by lead time and change-failure rate.");
    }
}
