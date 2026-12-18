import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * APIs track — all 20 concepts from the README, in order, as runnable demos.
 *
 * <p>Single file, Java 21, JDK only, no external network: every demo is pure
 * logic with fixed inputs (deterministic output), except concept 1 which also
 * starts a throwaway HTTP server on 127.0.0.1 with an ephemeral port, calls
 * itself once, and stops. If even localhost is unavailable it prints a
 * fallback line instead of failing.
 *
 * <p>Run: {@code java ApiExamples.java}   (or: javac ApiExamples.java && java ApiExamples)
 */
public class ApiExamples {

    public static void main(String[] args) throws Exception {
        System.out.println("=== APIs: 20 concept demos (offline, deterministic) ===");
        concept01RestResourcesAndHttpMethods();
        concept02StatusCodesAndErrorFormat();
        concept03RequestResponseDesignAndDtos();
        concept04ValidationAndInputSanitization();
        concept05AuthenticationJwtAndOauth2();
        concept06AuthorizationRbacAbacOwnership();
        concept07PaginationFilteringSorting();
        concept08VersioningAndBackwardCompatibility();
        concept09IdempotencyRetriesTimeouts();
        concept10RateLimitingAndQuotas();
        concept11CachingEtagAndCacheControl();
        concept12OpenApiContractFirst();
        concept13GraphQlVsRestVsGrpc();
        concept14WebhooksAndEventApis();
        concept15FileUploadDownloadApis();
        concept16ApiSecurityOwaspTop10();
        concept17TestingApis();
        concept18ObservabilityForApis();
        concept19ApiGatewayBffAggregation();
        concept20ApiLifecycleAndDeveloperExperience();
        System.out.println("\nAll 20 API demos finished.");
    }

    // ---------------------------------------------------------------- helpers

    private static void heading(int n, String title) {
        System.out.printf("%n--- %d. %s ---%n", n, title);
    }

    private static String jsonEscape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static String b64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] hmacSha256(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private static String hmacHex(String secret, String data) throws Exception {
        return HexFormat.of().formatHex(hmacSha256(secret, data));
    }

    private static String sha256Hex(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(md.digest(data.getBytes(StandardCharsets.UTF_8)));
    }

    // ------------------------------------------------- 1. REST resources & HTTP methods

    private record Route(String method, String pattern, String handler) {}

    /** Matches "/orders/{id}" style patterns; returns captured vars or null. */
    private static Map<String, String> matchPattern(String pattern, String path) {
        String[] p = pattern.split("/");
        String[] a = path.split("/");
        if (p.length != a.length) return null;
        Map<String, String> vars = new LinkedHashMap<>();
        for (int i = 0; i < p.length; i++) {
            if (p[i].startsWith("{") && p[i].endsWith("}")) {
                vars.put(p[i].substring(1, p[i].length() - 1), a[i]);
            } else if (!p[i].equals(a[i])) {
                return null;
            }
        }
        return vars;
    }

    private static void concept01RestResourcesAndHttpMethods() {
        heading(1, "REST resources & HTTP methods");
        System.out.println("Rule: URL = noun (resource), method = verb. No /getOrder, /deleteOrder URLs.");
        List<Route> routes = List.of(
                new Route("GET",    "/orders",      "listOrders      (safe, idempotent)"),
                new Route("POST",   "/orders",      "createOrder     (not idempotent -> see concept 9)"),
                new Route("GET",    "/orders/{id}", "getOrder        (safe, idempotent)"),
                new Route("PUT",    "/orders/{id}", "replaceOrder    (full replace, idempotent)"),
                new Route("PATCH",  "/orders/{id}", "patchOrder      (partial update)"),
                new Route("DELETE", "/orders/{id}", "deleteOrder     (idempotent: 2nd call still 'gone')"));
        routes.forEach(r -> System.out.printf("  %-6s %-14s -> %s%n", r.method(), r.pattern(), r.handler()));

        // Dispatch two sample requests through the routing table (pure logic).
        for (String[] req : new String[][]{{"GET", "/orders/42"}, {"PATCH", "/orders/42"}, {"GET", "/users/7"}}) {
            String result = "404 (no route)";
            for (Route r : routes) {
                if (!r.method().equals(req[0])) continue;
                Map<String, String> vars = matchPattern(r.pattern(), req[1]);
                if (vars != null) { result = r.handler() + " vars=" + vars; break; }
            }
            System.out.printf("  dispatch %-5s %-12s -> %s%n", req[0], req[1], result);
        }
        System.out.println("PUT vs PATCH: PUT sends the WHOLE order; PATCH sends only {\"status\":\"SHIPPED\"}.");

        // Optional real-HTTP proof: localhost server on an ephemeral port, self-call, stop.
        HttpServer server = null;
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/orders/42", exchange -> {
                byte[] body = "{\"id\":42,\"status\":\"SHIPPED\"}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream out = exchange.getResponseBody()) { out.write(body); }
            });
            server.start();
            int port = server.getAddress().getPort();
            HttpURLConnection conn = (HttpURLConnection) URI
                    .create("http://127.0.0.1:" + port + "/orders/42").toURL()
                    .openConnection(Proxy.NO_PROXY);
            conn.setConnectTimeout(2_000);
            conn.setReadTimeout(2_000);
            String body = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            System.out.printf("  localhost HttpServer self-call: GET /orders/42 -> %d %s%n",
                    conn.getResponseCode(), body);
            conn.disconnect();
        } catch (IOException e) {
            System.out.println("  localhost HttpServer unavailable (" + e.getMessage()
                    + ") - routing-table demo above already proved the concept.");
        } finally {
            if (server != null) server.stop(0);
        }
    }

    // ------------------------------------------------- 2. Status codes & error format

    private static String statusClass(int code) {
        return switch (code / 100) {
            case 2 -> "2xx success";
            case 3 -> "3xx redirect / not-modified";
            case 4 -> "4xx client error (fix the request, do not retry as-is)";
            case 5 -> "5xx server error (retry later may help)";
            default -> "unknown";
        };
    }

    /** RFC 9457 "problem details" body: type/title/status/detail/instance + extensions. */
    private static String problemJson(int status, String title, String detail,
                                      String instance, List<String> fieldErrors) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"type\": \"https://api.example.com/problems/")
          .append(title.toLowerCase().replace(' ', '-')).append("\",\n");
        sb.append("  \"title\": \"").append(jsonEscape(title)).append("\",\n");
        sb.append("  \"status\": ").append(status).append(",\n");
        sb.append("  \"detail\": \"").append(jsonEscape(detail)).append("\",\n");
        sb.append("  \"instance\": \"").append(jsonEscape(instance)).append("\"");
        if (!fieldErrors.isEmpty()) {
            sb.append(",\n  \"errors\": [");
            for (int i = 0; i < fieldErrors.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append("\"").append(jsonEscape(fieldErrors.get(i))).append("\"");
            }
            sb.append("]");
        }
        sb.append("\n}");
        return sb.toString();
    }

    private static void concept02StatusCodesAndErrorFormat() {
        heading(2, "Status codes & error format");
        int[][] codes = {{200}, {201}, {204}, {304}, {400}, {401}, {403}, {404}, {409}, {422}, {429}, {500}, {503}};
        Map<Integer, String> meaning = new LinkedHashMap<>();
        meaning.put(200, "OK");            meaning.put(201, "Created (+ Location header)");
        meaning.put(204, "No Content");    meaning.put(304, "Not Modified (ETag hit, concept 11)");
        meaning.put(400, "Bad Request");   meaning.put(401, "Unauthenticated (who are you?)");
        meaning.put(403, "Forbidden (known, but not allowed)");
        meaning.put(404, "Not Found");     meaning.put(409, "Conflict (version/state clash)");
        meaning.put(422, "Unprocessable (valid JSON, invalid business data)");
        meaning.put(429, "Too Many Requests (+ Retry-After, concept 10)");
        meaning.put(500, "Internal Server Error"); meaning.put(503, "Service Unavailable");
        for (int[] c : codes) {
            System.out.printf("  %d %-52s [%s]%n", c[0], meaning.get(c[0]), statusClass(c[0]));
        }
        System.out.println("One error shape for every failure (RFC 9457), never a bare string or stack trace:");
        System.out.println(problemJson(422, "Validation failed",
                "2 fields are invalid", "/orders", List.of("email: must be a valid email",
                        "quantity: must be >= 1")));
        System.out.println("401 vs 403: 401 = no/invalid credentials; 403 = authenticated but not permitted.");
    }

    // ------------------------------------------------- 3. Request/response design & DTOs

    /** DB entity: internal fields (cost price, fraud note) must never leave the server. */
    private record OrderEntity(long id, String customer, String status, long totalPaise,
                               long costPaise, String internalFraudNote) {}

    /** What the client sees: only the fields the contract promises. */
    private record OrderDto(long id, String customer, String status, String totalRupees) {
        static OrderDto from(OrderEntity e) {
            return new OrderDto(e.id(), e.customer(), e.status(),
                    "Rs." + (e.totalPaise() / 100) + "." + String.format("%02d", e.totalPaise() % 100));
        }
        String toJson(Set<String> fields) { // sparse fields: ?fields=id,status
            List<String> parts = new ArrayList<>();
            if (fields.contains("id")) parts.add("\"id\":" + id);
            if (fields.contains("customer")) parts.add("\"customer\":\"" + jsonEscape(customer) + "\"");
            if (fields.contains("status")) parts.add("\"status\":\"" + status + "\"");
            if (fields.contains("total")) parts.add("\"total\":\"" + totalRupees + "\"");
            return "{" + String.join(",", parts) + "}";
        }
    }

    private static void concept03RequestResponseDesignAndDtos() {
        heading(3, "Request/response design & DTOs");
        OrderEntity entity = new OrderEntity(42, "Asha", "SHIPPED", 129_900, 80_000,
                "watch: 2 chargebacks last year");
        OrderDto dto = OrderDto.from(entity);
        System.out.println("  entity (internal, NEVER serialized): " + entity);
        System.out.println("  DTO full:        " + dto.toJson(Set.of("id", "customer", "status", "total")));
        System.out.println("  DTO sparse:      " + dto.toJson(Set.of("id", "status"))
                + "   <- ?fields=id,status saves bytes on mobile lists");
        System.out.println("  Money as integer paise internally (129900), formatted only at the edge.");
        System.out.println("  Separate CreateOrderRequest / OrderResponse DTOs: clients cannot set");
        System.out.println("  server-owned fields like id/status/total (mass assignment, concept 16).");
    }

    // ------------------------------------------------- 4. Validation & input sanitization

    private record CreateOrderInput(String email, int quantity, String coupon) {}

    private static List<String> validate(CreateOrderInput in) {
        List<String> errors = new ArrayList<>();
        String email = in.email() == null ? "" : in.email().trim().toLowerCase();
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            errors.add("email: must be a valid email address");
        }
        if (in.quantity() < 1 || in.quantity() > 100) {
            errors.add("quantity: must be between 1 and 100");
        }
        if (in.coupon() != null && !in.coupon().matches("[A-Z0-9]{4,12}")) {
            errors.add("coupon: 4-12 chars, A-Z and digits only");
        }
        return errors;
    }

    private static void concept04ValidationAndInputSanitization() {
        heading(4, "Validation & input sanitization");
        List<CreateOrderInput> samples = List.of(
                new CreateOrderInput("  Asha@Example.com ", 2, "WELCOME10"),
                new CreateOrderInput("not-an-email", 0, "drop;table"),
                new CreateOrderInput("b@example.com", 500, null));
        for (CreateOrderInput in : samples) {
            List<String> errors = validate(in);
            System.out.printf("  %-55s -> %s%n", in,
                    errors.isEmpty() ? "OK (email normalized: trim + lowercase)"
                                     : "422 " + errors);
        }
        System.out.println("Validate at the boundary, report ALL field errors at once (concept 2 shape),");
        System.out.println("allow-list formats instead of block-listing 'bad words', and still use");
        System.out.println("parameterized SQL / output encoding downstream - validation is not escaping.");
    }

    // ------------------------------------------------- 5. Authentication JWT & OAuth2/OIDC

    private static String createJwt(String secret, String subject, long issuedAt, long expiresAt)
            throws Exception {
        String header = b64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = b64Url(("{\"sub\":\"" + subject + "\",\"iss\":\"https://auth.example.com\""
                + ",\"iat\":" + issuedAt + ",\"exp\":" + expiresAt
                + ",\"scope\":\"orders:read orders:write\"}").getBytes(StandardCharsets.UTF_8));
        String signingInput = header + "." + payload;
        return signingInput + "." + b64Url(hmacSha256(secret, signingInput));
    }

    /** Returns the payload JSON if signature + expiry check out, else the failure reason. */
    private static String verifyJwt(String secret, String token, long nowEpochSec) throws Exception {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return "REJECT: not header.payload.signature";
        byte[] expected = hmacSha256(secret, parts[0] + "." + parts[1]);
        byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
        if (!MessageDigest.isEqual(expected, actual)) return "REJECT: bad signature (tampered)";
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = Long.parseLong(payload.replaceAll(".*\"exp\":(\\d+).*", "$1"));
        if (nowEpochSec >= exp) return "REJECT: expired at " + exp;
        return "OK payload=" + payload;
    }

    private static void concept05AuthenticationJwtAndOauth2() throws Exception {
        heading(5, "Authentication JWT & OAuth2/OIDC");
        long now = 1_700_000_000L; // fixed clock -> deterministic output
        String secret = "demo-secret-do-not-use-in-prod";
        String token = createJwt(secret, "user-7", now, now + 900); // 15-minute access token
        String[] parts = token.split("\\.");
        System.out.println("  JWT = base64url(header) . base64url(payload) . base64url(HMAC-SHA256)");
        System.out.println("  header : " + new String(Base64.getUrlDecoder().decode(parts[0]),
                StandardCharsets.UTF_8));
        System.out.println("  payload: " + new String(Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8));
        System.out.println("  verify now:        " + verifyJwt(secret, token, now));
        String tampered = parts[0] + "." + b64Url("{\"sub\":\"admin\",\"exp\":9999999999}"
                .getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
        System.out.println("  verify tampered:   " + verifyJwt(secret, tampered, now));
        System.out.println("  verify after exp:  " + verifyJwt(secret, token, now + 901));
        System.out.println("  Payload is readable by anyone (base64 is NOT encryption): no secrets inside.");
        System.out.println("OAuth2/OIDC flow (authorization code + PKCE):");
        List.of("1. App redirects user to IdP login (never collects the password itself)",
                "2. IdP returns a one-time code; app exchanges code+PKCE verifier for tokens",
                "3. Access token (short-lived, scoped) calls APIs; ID token proves who logged in",
                "4. Refresh token (long-lived, rotating) mints new access tokens; reuse of an",
                "   old refresh token = theft signal -> revoke the whole token family")
                .forEach(s -> System.out.println("  " + s));
        // Refresh-token rotation with reuse detection, in miniature:
        Set<String> usedRefreshTokens = new LinkedHashSet<>(List.of("refresh-A"));
        String presented = "refresh-A";
        System.out.println("  presented already-rotated " + presented + " -> "
                + (usedRefreshTokens.contains(presented)
                        ? "REUSE DETECTED: revoke family, force re-login" : "rotate to refresh-B"));
    }

    // ------------------------------------------------- 6. Authorization RBAC/ABAC & ownership

    private record Principal(String userId, String role, String department) {}

    private static void concept06AuthorizationRbacAbacOwnership() {
        heading(6, "Authorization RBAC/ABAC & ownership");
        Map<String, Set<String>> rolePermissions = new LinkedHashMap<>();
        rolePermissions.put("CUSTOMER", Set.of("order:read-own", "order:create"));
        rolePermissions.put("SUPPORT",  Set.of("order:read-any", "order:refund"));
        rolePermissions.put("ADMIN",    Set.of("order:read-any", "order:refund", "user:manage"));

        // RBAC says what the role may do; ABAC/ownership says on WHICH resource.
        // Refund rule: SUPPORT only within own department and up to Rs.5,000.
        record OrderRef(String ownerId, String department, long amountRupees) {}
        OrderRef order = new OrderRef("user-7", "books", 3_000);
        List<Principal> people = List.of(
                new Principal("user-7", "CUSTOMER", "-"),
                new Principal("user-9", "CUSTOMER", "-"),
                new Principal("sup-1", "SUPPORT", "books"),
                new Principal("sup-2", "SUPPORT", "electronics"),
                new Principal("root", "ADMIN", "-"));
        for (Principal p : people) {
            Set<String> perms = rolePermissions.getOrDefault(p.role(), Set.of());
            boolean canRead = perms.contains("order:read-any")
                    || (perms.contains("order:read-own") && p.userId().equals(order.ownerId()));
            boolean canRefund = perms.contains("order:refund")
                    && (p.role().equals("ADMIN")
                        || (p.department().equals(order.department()) && order.amountRupees() <= 5_000));
            System.out.printf("  %-7s %-8s dept=%-11s readOrder=%-5s refund=%-5s%n",
                    p.userId(), p.role(), p.department(), canRead, canRefund);
        }
        System.out.println("Check authorization on EVERY request server-side; hiding a button in the");
        System.out.println("UI is not security. Anonymous (no principal) gets 401 before any of this.");
    }

    // ------------------------------------------------- 7. Pagination, filtering, sorting

    private record Product(long id, String name, String category, long pricePaise) {}

    private static void concept07PaginationFilteringSorting() {
        heading(7, "Pagination, filtering, sorting");
        List<Product> catalog = new ArrayList<>(List.of(
                new Product(1, "Keyboard", "tech", 299_900), new Product(2, "Mouse", "tech", 99_900),
                new Product(3, "Novel", "books", 49_900),    new Product(4, "Monitor", "tech", 1_499_900),
                new Product(5, "Poems", "books", 29_900),   new Product(6, "Cable", "tech", 49_900),
                new Product(7, "Atlas", "books", 79_900)));
        Set<String> allowedSorts = Set.of("price", "name", "id");
        String requestedSort = "price;DROP TABLE"; // attacker-controlled input
        String sort = allowedSorts.contains(requestedSort) ? requestedSort : "price";
        System.out.println("  requested sort '" + requestedSort + "' not allow-listed -> using '" + sort + "'");

        // Filter category=tech, stable sort by (price, id) - the id tie-breaker is
        // what makes cursor pagination exact when prices repeat.
        List<Product> filtered = catalog.stream()
                .filter(p -> p.category().equals("tech"))
                .sorted(Comparator.comparingLong(Product::pricePaise).thenComparingLong(Product::id))
                .toList();
        int pageSize = 2;
        String cursor = null; // opaque to clients: base64url("price:id") of last row seen
        for (int page = 1; page <= 2; page++) {
            List<Product> remaining = filtered;
            if (cursor != null) {
                String[] kv = new String(Base64.getUrlDecoder().decode(cursor),
                        StandardCharsets.UTF_8).split(":");
                long lastPrice = Long.parseLong(kv[0]);
                long lastId = Long.parseLong(kv[1]);
                remaining = filtered.stream()
                        .filter(p -> p.pricePaise() > lastPrice
                                || (p.pricePaise() == lastPrice && p.id() > lastId))
                        .toList();
            }
            List<Product> slice = remaining.stream().limit(pageSize).toList();
            Product last = slice.get(slice.size() - 1);
            cursor = b64Url((last.pricePaise() + ":" + last.id()).getBytes(StandardCharsets.UTF_8));
            boolean hasNext = remaining.size() > pageSize;
            System.out.printf("  page %d: %s  nextCursor=%s hasNext=%s%n", page,
                    slice.stream().map(p -> p.name() + "@" + p.pricePaise()).toList(),
                    hasNext ? cursor : "(none)", hasNext);
        }
        System.out.println("Cursor beats OFFSET at depth: no scanning/skipping 100k rows, and rows");
        System.out.println("inserted mid-scroll do not duplicate or hide items. Cap pageSize (max 100).");
    }

    // ------------------------------------------------- 8. Versioning & backward compatibility

    private static void concept08VersioningAndBackwardCompatibility() {
        heading(8, "Versioning & backward compatibility");
        // Same order, two contract versions. v2 ADDS fields; it must not remove/rename.
        Map<String, Object> v1 = new LinkedHashMap<>();
        v1.put("id", 42); v1.put("total", 1299);
        Map<String, Object> v2 = new LinkedHashMap<>(v1);
        v2.put("currency", "INR"); v2.put("totalPaise", 129_900);
        System.out.println("  v1 response: " + v1);
        System.out.println("  v2 response: " + v2 + "   (additive only -> old apps keep working)");

        // Compatibility check a CI job could run against the published contract:
        for (String field : v1.keySet()) {
            System.out.printf("  field '%s' still present in v2? %s%n", field, v2.containsKey(field));
        }
        System.out.println("Breaking (needs new major version): remove/rename field, change type,");
        System.out.println("tighten validation, change meaning. Safe: add optional field/endpoint.");
        System.out.println("Version via URL (/v2/orders) or header (Accept: application/vnd.shop.v2+json);");
        System.out.println("pick one, document it, and announce removal with headers (concept 20):");
        System.out.println("  Deprecation: true");
        System.out.println("  Sunset: Wed, 01 Jul 2026 00:00:00 GMT");
        System.out.println("  Link: <https://docs.example.com/migrate-v2>; rel=\"deprecation\"");
    }

    // ------------------------------------------------- 9. Idempotency, retries & timeouts

    private static void concept09IdempotencyRetriesTimeouts() throws Exception {
        heading(9, "Idempotency, retries & timeouts");
        // Store: Idempotency-Key -> (hash of request body, stored response, expiry).
        record Stored(String bodyHash, String response, long expiresAt) {}
        Map<String, Stored> store = new LinkedHashMap<>();
        long now = 1_700_000_000L;
        String[][] attempts = {
                {"pay-key-123", "{\"amount\":1299}"},   // first tap: charge happens
                {"pay-key-123", "{\"amount\":1299}"},   // retry/double-tap: replay, no 2nd charge
                {"pay-key-123", "{\"amount\":9999}"}};  // same key, different body: reject
        int charges = 0;
        for (String[] a : attempts) {
            String hash = sha256Hex(a[1]);
            Stored s = store.get(a[0]);
            String outcome;
            if (s == null || now >= s.expiresAt()) {
                charges++;
                String response = "201 {\"paymentId\":\"pay_" + charges + "\"}";
                store.put(a[0], new Stored(hash, response, now + 86_400)); // 24h TTL
                outcome = response + "  (charged)";
            } else if (s.bodyHash().equals(hash)) {
                outcome = s.response() + "  (replayed from store, NOT charged again)";
            } else {
                outcome = "422 Idempotency-Key reused with a different body";
            }
            System.out.printf("  key=%s body=%s -> %s%n", a[0], a[1], outcome);
        }
        System.out.println("  total real charges: " + charges + " (double-tap + retry charged once)");

        // Retry only what is safe: GET/PUT/DELETE always; POST only with idempotency key.
        // Exponential backoff with deterministic jitter (seeded by attempt here).
        System.out.print("  backoff schedule ms (base 100, x2, jitter): ");
        for (int attempt = 0; attempt < 4; attempt++) {
            long base = 100L << attempt;
            long jitter = (attempt * 37L) % 50; // real code: random jitter spreads load
            System.out.print((base + jitter) + (attempt < 3 ? ", " : "\n"));
        }
        // Timeout budget: the caller's deadline must exceed the sum of hop timeouts.
        int gatewayMs = 2_000, serviceMs = 800, dbMs = 300;
        System.out.printf("  timeout budget: gateway %dms > service %dms > db %dms -> %s%n",
                gatewayMs, serviceMs, dbMs,
                gatewayMs > serviceMs && serviceMs > dbMs
                        ? "OK, inner calls fail first with a useful error"
                        : "BROKEN: outer call dies while inner work continues");
        System.out.println("Retry budget too: cap retries (e.g. 3) + overall deadline, else retry storms.");
    }

    // ------------------------------------------------- 10. Rate limiting & quotas

    private static void concept10RateLimitingAndQuotas() {
        heading(10, "Rate limiting & quotas");
        // Token bucket: capacity 5 (burst), refill 1 token/second (sustained rate).
        double tokens = 5, capacity = 5, refillPerSec = 1.0;
        long lastRefillSec = 0;
        long[] requestTimesSec = {0, 0, 0, 0, 0, 0, 0, 2, 2, 2, 10}; // fixed timeline
        for (long t : requestTimesSec) {
            tokens = Math.min(capacity, tokens + (t - lastRefillSec) * refillPerSec);
            lastRefillSec = t;
            if (tokens >= 1) {
                tokens -= 1;
                System.out.printf("  t=%2ds -> 200 OK            (tokens left %.0f)%n", t, tokens);
            } else {
                long retryAfter = (long) Math.ceil((1 - tokens) / refillPerSec);
                System.out.printf("  t=%2ds -> 429 Too Many Requests, Retry-After: %ds%n", t, retryAfter);
            }
        }
        System.out.println("Headers clients need: X-RateLimit-Limit / -Remaining / -Reset, Retry-After on 429.");
        System.out.println("Limit per API key/user/IP (not just IP: offices share NAT), separate quotas");
        System.out.println("per plan (free 100/day vs paid 100k/day), and stricter limits on login/OTP.");
    }

    // ------------------------------------------------- 11. Caching HTTP ETag & Cache-Control

    private static void concept11CachingEtagAndCacheControl() throws Exception {
        heading(11, "Caching HTTP ETag & Cache-Control");
        String body = "{\"id\":42,\"name\":\"Keyboard\",\"pricePaise\":299900}";
        String etag = "\"" + sha256Hex(body).substring(0, 16) + "\""; // strong validator
        System.out.println("  GET /products/42 -> 200, ETag: " + etag);
        System.out.println("                      Cache-Control: public, max-age=60, stale-while-revalidate=30");
        for (String ifNoneMatch : new String[]{etag, "\"stale-etag-value\""}) {
            boolean unchanged = ifNoneMatch.equals(etag);
            System.out.printf("  GET with If-None-Match: %-20s -> %s%n", ifNoneMatch,
                    unchanged ? "304 Not Modified, 0 body bytes (saved " + body.length() + " bytes)"
                              : "200 with fresh body");
        }
        // Freshness arithmetic a cache does:
        int ageSec = 75, maxAgeSec = 60, swrSec = 30;
        String decision = ageSec <= maxAgeSec ? "serve fresh from cache"
                : ageSec <= maxAgeSec + swrSec ? "serve stale now, revalidate in background (SWR)"
                : "must revalidate before serving";
        System.out.printf("  cached copy age=%ds, max-age=%ds, SWR=%ds -> %s%n",
                ageSec, maxAgeSec, swrSec, decision);
        System.out.println("private = browser only (user data); public = CDN may cache; no-store = never");
        System.out.println("cache (banking/OTP responses). Vary: Accept-Encoding when body differs by header.");
    }

    // ------------------------------------------------- 12. OpenAPI / Swagger contract-first

    private static void concept12OpenApiContractFirst() {
        heading(12, "OpenAPI / Swagger contract-first");
        // A contract-first snippet: agree this BEFORE writing handler code, then
        // generate docs/clients/validators from it and diff it in CI.
        String openApi = """
                  openapi: 3.1.0
                  info: { title: Orders API, version: 2.0.0 }
                  paths:
                    /orders/{id}:
                      get:
                        operationId: getOrder
                        parameters:
                          - { name: id, in: path, required: true, schema: { type: integer } }
                        responses:
                          '200':
                            description: The order
                            content:
                              application/json:
                                schema: { $ref: '#/components/schemas/Order' }
                          '404': { description: No such order }
                  components:
                    schemas:
                      Order:
                        type: object
                        required: [id, status, totalPaise]
                        properties:
                          id:         { type: integer, example: 42 }
                          status:     { type: string, enum: [PLACED, SHIPPED, DELIVERED] }
                          totalPaise: { type: integer, minimum: 0 }""";
        System.out.println(openApi);
        // Contract test in miniature: a real response must contain required fields,
        // with the promised types/enum - checked in CI so contract drift fails the build.
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", 42); response.put("status", "SHIPPED"); response.put("totalPaise", 129_900);
        List<String> required = List.of("id", "status", "totalPaise");
        Set<String> statusEnum = Set.of("PLACED", "SHIPPED", "DELIVERED");
        boolean ok = response.keySet().containsAll(required)
                && statusEnum.contains(response.get("status"))
                && response.get("totalPaise") instanceof Integer;
        System.out.println("  contract check on sample response " + response + " -> " + (ok ? "PASS" : "FAIL"));
    }

    // ------------------------------------------------- 13. GraphQL vs REST vs gRPC

    private static void concept13GraphQlVsRestVsGrpc() {
        heading(13, "GraphQL vs REST vs gRPC");
        String[][] table = {
                {"", "REST", "GraphQL", "gRPC"},
                {"Shape", "resources + methods", "one endpoint, client picks fields", "RPC methods, .proto contract"},
                {"Payload", "JSON, fixed per endpoint", "JSON, exactly requested fields", "Protobuf binary (small, fast)"},
                {"Caching", "HTTP cache/ETag native", "hard (POST, one URL)", "no HTTP cache; own deadlines"},
                {"Streaming", "SSE/WebSocket add-on", "subscriptions", "built-in bi-directional streams"},
                {"Best for", "public CRUD APIs", "varied clients, nested data", "internal service-to-service"}};
        for (String[] row : table) {
            System.out.printf("  %-10s | %-26s | %-32s | %s%n", row[0], row[1], row[2], row[3]);
        }
        // Over-fetching arithmetic: mobile list needs 2 of 12 fields.
        int fullBytes = 1_200, neededBytes = 180, items = 50;
        System.out.printf("  list of %d: REST full objects %d bytes vs GraphQL picked fields %d bytes%n",
                items, fullBytes * items, neededBytes * items);
        Map<String, String> choice = new LinkedHashMap<>();
        choice.put("public partner API, cacheable product pages", "REST");
        choice.put("mobile+web screens needing different nested fields", "GraphQL");
        choice.put("internal pricing service, 50k calls/sec, streaming", "gRPC");
        choice.forEach((need, pick) -> System.out.printf("  %-52s -> %s%n", need, pick));
        System.out.println("They compose: REST/GraphQL at the edge, gRPC between your own services.");
    }

    // ------------------------------------------------- 14. Webhooks & event APIs

    private static void concept14WebhooksAndEventApis() throws Exception {
        heading(14, "Webhooks & event APIs");
        String secret = "whsec_demo_secret";
        String payload = "{\"id\":\"evt_1001\",\"type\":\"payment.succeeded\",\"orderId\":42}";
        long sentAt = 1_700_000_000L;
        // Sign "timestamp.payload" so an attacker cannot replay an old capture later.
        String signature = hmacHex(secret, sentAt + "." + payload);
        System.out.println("  sender POSTs payload with headers:");
        System.out.println("    X-Event-Id: evt_1001");
        System.out.println("    X-Timestamp: " + sentAt);
        System.out.println("    X-Signature: sha256=" + signature);

        Set<String> processedEventIds = new LinkedHashSet<>();
        // Receiver checks, in order: signature, freshness window, deduplication.
        for (int delivery = 1; delivery <= 3; delivery++) {
            long receivedAt = sentAt + (delivery == 3 ? 3_600 : 5); // 3rd = replayed 1h later
            String expected = hmacHex(secret, sentAt + "." + payload);
            boolean sigOk = MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
            boolean fresh = Math.abs(receivedAt - sentAt) <= 300;
            boolean duplicate = !processedEventIds.add("evt_1001");
            String verdict = !sigOk ? "reject: bad signature"
                    : !fresh ? "reject: timestamp outside 5-min window (replay?)"
                    : duplicate ? "200 OK but skip: event already processed (dedupe)"
                    : "200 OK: process payment.succeeded once";
            System.out.printf("  delivery #%d -> %s%n", delivery, verdict);
        }
        System.out.println("Receiver rules: verify on the RAW body, answer 2xx fast, process async,");
        System.out.println("expect duplicates + out-of-order events; sender retries with backoff (concept 9).");
    }

    // ------------------------------------------------- 15. File upload/download APIs

    /** Sniff the real type from magic bytes; never trust the client's Content-Type. */
    private static String sniffType(byte[] head) {
        if (head.length >= 4 && (head[0] & 0xFF) == 0x89 && head[1] == 'P'
                && head[2] == 'N' && head[3] == 'G') return "image/png";
        if (head.length >= 4 && head[0] == '%' && head[1] == 'P'
                && head[2] == 'D' && head[3] == 'F') return "application/pdf";
        if (head.length >= 2 && head[0] == 'M' && head[1] == 'Z') return "application/x-executable";
        return "application/octet-stream";
    }

    private static void concept15FileUploadDownloadApis() throws Exception {
        heading(15, "File upload/download APIs");
        record Upload(String filename, String declaredType, byte[] head, long sizeBytes) {}
        long maxBytes = 10L * 1024 * 1024;
        Set<String> allowed = Set.of("image/png", "application/pdf");
        List<Upload> uploads = List.of(
                new Upload("passport.png", "image/png",
                        new byte[]{(byte) 0x89, 'P', 'N', 'G'}, 2_400_000),
                new Upload("invoice.pdf", "application/pdf",
                        "%PDF".getBytes(StandardCharsets.UTF_8), 180_000),
                new Upload("photo.png", "image/png",          // lying: really an .exe
                        new byte[]{'M', 'Z', 0, 0}, 90_000),
                new Upload("../../etc/passwd", "application/pdf",
                        "%PDF".getBytes(StandardCharsets.UTF_8), 12_000),
                new Upload("huge.pdf", "application/pdf",
                        "%PDF".getBytes(StandardCharsets.UTF_8), 40_000_000));
        for (Upload u : uploads) {
            String realType = sniffType(u.head());
            String safeName = u.filename().replaceAll(".*[/\\\\]", ""); // strip any path
            String verdict;
            if (u.sizeBytes() > maxBytes) verdict = "413 file too large (max 10 MB)";
            else if (!allowed.contains(realType)) verdict = "415 real type " + realType + " not allowed";
            else if (!realType.equals(u.declaredType())) verdict = "415 declared type does not match content";
            else verdict = "accept, store as uploads/" + safeName + " (random id in real systems)";
            System.out.printf("  %-18s declared=%-16s real=%-26s -> %s%n",
                    u.filename(), u.declaredType(), realType, verdict);
        }
        // Presigned URL: client uploads straight to object storage; API only signs.
        long now = 1_700_000_000L, expires = now + 600;
        String objectKey = "vault/user-7/passport.png";
        String sig = hmacHex("storage-secret", "PUT\n" + objectKey + "\n" + expires).substring(0, 16);
        System.out.println("  presigned PUT https://storage.example.com/" + objectKey
                + "?expires=" + expires + "&sig=" + sig);
        System.out.printf("  used at t+%ds -> %s; used at t+%ds -> %s%n", 60, "OK (within 10 min)",
                900, (now + 900 > expires) ? "403 expired signature" : "OK");
        System.out.println("Plus: virus scan before serving, Content-Disposition: attachment on download,");
        System.out.println("resumable/chunked uploads for big files, per-user storage quotas.");
    }

    // ------------------------------------------------- 16. API security OWASP API Top 10

    private static void concept16ApiSecurityOwaspTop10() {
        heading(16, "API security OWASP API Top 10");
        // BOLA (Broken Object Level Authorization) - the #1 API risk: changing the
        // id in GET /orders/{id} must not reveal someone else's order.
        Map<Long, String> orderOwners = new LinkedHashMap<>();
        orderOwners.put(42L, "user-7"); orderOwners.put(43L, "user-9");
        for (String[] attempt : new String[][]{{"user-7", "42"}, {"user-7", "43"}, {"user-9", "43"}}) {
            long id = Long.parseLong(attempt[1]);
            boolean owner = attempt[0].equals(orderOwners.get(id));
            System.out.printf("  %s GET /orders/%d -> %s%n", attempt[0], id,
                    owner ? "200 own order"
                          : "404 (hide existence; 403 would confirm the order exists)");
        }
        // Mass assignment: bind only allow-listed fields from the request body.
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("name", "Asha"); requestBody.put("isAdmin", true);
        requestBody.put("balancePaise", 999_999_999);
        Set<String> bindable = Set.of("name", "email", "address");
        Map<String, Object> applied = new LinkedHashMap<>();
        requestBody.forEach((k, v) -> { if (bindable.contains(k)) applied.put(k, v); });
        System.out.println("  PATCH /profile body " + requestBody);
        System.out.println("  fields actually applied: " + applied + "  (isAdmin/balance ignored)");
        System.out.println("Checklist per endpoint (OWASP API Top 10, condensed):");
        List.of("BOLA: ownership check on every object id (above)",
                "Broken auth: strong tokens, expiry, rotation (concept 5)",
                "Excessive data exposure: DTOs, sparse fields (concept 3)",
                "Unrestricted resource use: rate limits, page-size caps (concepts 7, 10)",
                "Broken function-level auth: admin routes checked server-side (concept 6)",
                "Mass assignment: allow-list bindable fields (above)",
                "SSRF: allow-list outbound URLs, block metadata IPs (169.254.169.254)",
                "Security misconfig: no stack traces, secure headers, patched deps",
                "Improper inventory: kill old /v1 endpoints, know every deployed API",
                "Unsafe third-party consumption: validate webhook/API responses too (concept 14)")
                .forEach(s -> System.out.println("   - " + s));
    }

    // ------------------------------------------------- 17. Testing APIs unit/contract/integration

    private static void assertEquals(Object expected, Object actual, String what) {
        if (!expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected + " but got " + actual);
        }
    }

    private static void concept17TestingApis() {
        heading(17, "Testing APIs unit/contract/integration");
        // A tiny test runner: real projects use JUnit + MockMvc + Testcontainers,
        // but the three layers and the pass/fail discipline are the same.
        record TestCase(String layer, String name, Runnable body) {}
        List<TestCase> tests = List.of(
                new TestCase("unit", "discount math: 10% off Rs.1299",
                        () -> assertEquals(116_910L, 129_900L * 90 / 100, "discounted paise")),
                new TestCase("unit", "validation rejects quantity 0",
                        () -> assertEquals(1, validate(new CreateOrderInput("a@b.com", 0, null)).size(),
                                "error count")),
                new TestCase("contract", "response has required fields id/status/totalPaise",
                        () -> assertEquals(true,
                                Set.of("id", "status", "totalPaise")
                                        .containsAll(List.of("id", "status")),
                                "required subset present")),
                new TestCase("integration", "routing GET /orders/42 captures id=42",
                        () -> assertEquals("42", matchPattern("/orders/{id}", "/orders/42").get("id"),
                                "path var")),
                new TestCase("integration", "unknown route matches nothing (404 path)",
                        () -> assertEquals(true, matchPattern("/orders/{id}", "/users/7") == null,
                                "no match")));
        int passed = 0;
        for (TestCase t : tests) {
            try {
                t.body().run();
                passed++;
                System.out.printf("  PASS [%-11s] %s%n", t.layer(), t.name());
            } catch (AssertionError e) {
                System.out.printf("  FAIL [%-11s] %s -> %s%n", t.layer(), t.name(), e.getMessage());
            }
        }
        System.out.printf("  %d/%d tests passed. Pyramid: many unit, fewer contract, fewest e2e.%n",
                passed, tests.size());
        System.out.println("Integration = real HTTP + real DB (Testcontainers), not mocks of your own code;");
        System.out.println("contract tests run in CI so a renamed field breaks the build, not a client.");
    }

    // ------------------------------------------------- 18. Observability for APIs

    private static void concept18ObservabilityForApis() {
        heading(18, "Observability for APIs");
        // One correlation/trace id per request, propagated to every downstream call.
        String traceId = UUID.nameUUIDFromBytes("demo-request-1".getBytes(StandardCharsets.UTF_8))
                .toString();
        System.out.println("  incoming header X-Request-Id: (absent) -> generated " + traceId);
        System.out.println("  propagate downstream: traceparent: 00-" + traceId.replace("-", "")
                + "-00f067aa0ba902b7-01");
        System.out.println("  structured log line (JSON, searchable - not free text):");
        System.out.println("  {\"level\":\"INFO\",\"traceId\":\"" + traceId
                + "\",\"method\":\"GET\",\"path\":\"/orders/42\",\"status\":200,\"durationMs\":38}");

        // RED metrics from a fixed sample of 20 requests: Rate, Errors, Duration.
        int[] statuses = {200, 200, 201, 200, 404, 200, 200, 500, 200, 200,
                          200, 200, 429, 200, 201, 200, 200, 200, 503, 200};
        int[] latencyMs = {12, 18, 25, 30, 9, 42, 55, 900, 22, 31,
                           28, 35, 4, 48, 60, 27, 33, 120, 1500, 24};
        long errors = java.util.Arrays.stream(statuses).filter(s -> s >= 500).count();
        int[] sorted = latencyMs.clone();
        java.util.Arrays.sort(sorted);
        int p50 = sorted[(int) Math.ceil(0.50 * sorted.length) - 1];
        int p95 = sorted[(int) Math.ceil(0.95 * sorted.length) - 1];
        System.out.printf("  RED over %d requests: rate=%d/min, errors(5xx)=%d (%.0f%%), p50=%dms, p95=%dms%n",
                statuses.length, statuses.length, errors,
                100.0 * errors / statuses.length, p50, p95);
        System.out.println("Alert on symptoms (error rate, p95 vs SLO), not on every 404; never log");
        System.out.println("passwords/tokens/full card numbers - mask before the log line is written.");
    }

    // ------------------------------------------------- 19. API gateway, BFF & aggregation

    private static void concept19ApiGatewayBffAggregation() {
        heading(19, "API gateway, BFF & aggregation");
        System.out.println("Gateway (edge): TLS, auth check, rate limit, routing, request logging.");
        System.out.println("BFF (per client type): one call shaped for one screen, aggregating services.");
        // One travel screen = flight + hotel + weather. Weather is down: degrade,
        // do not fail the whole screen (partial failure handling).
        Map<String, java.util.function.Supplier<String>> sections = new LinkedHashMap<>();
        sections.put("flight", () -> "{\"from\":\"DXB\",\"to\":\"BOM\",\"price\":18450}");
        sections.put("hotel", () -> "{\"name\":\"Sea View\",\"nights\":3}");
        sections.put("weather", () -> { throw new IllegalStateException("weather svc timeout 800ms"); });
        List<String> parts = new ArrayList<>();
        List<String> degraded = new ArrayList<>();
        sections.forEach((name, call) -> {
            try {
                parts.add("\"" + name + "\":" + call.get());
            } catch (RuntimeException e) {
                parts.add("\"" + name + "\":null");
                degraded.add(name + " (" + e.getMessage() + ")");
            }
        });
        System.out.println("  GET /bff/trip-home -> 200 {" + String.join(",", parts) + "}");
        System.out.println("  degraded sections: " + degraded
                + " -> UI hides weather widget, screen still works");
        System.out.println("Each downstream call gets its own timeout + circuit breaker; the BFF");
        System.out.println("must not become a monolith - it composes, business rules stay in services.");
    }

    // ------------------------------------------------- 20. API lifecycle & developer experience

    private static void concept20ApiLifecycleAndDeveloperExperience() {
        heading(20, "API lifecycle & developer experience");
        LocalDate today = LocalDate.of(2026, 1, 1);          // fixed "today": deterministic
        LocalDate sunset = LocalDate.of(2026, 7, 1);
        long daysLeft = ChronoUnit.DAYS.between(today, sunset);
        System.out.println("  GET /v1/orders (deprecated) response headers:");
        System.out.println("    Deprecation: true");
        System.out.println("    Sunset: " + sunset + "   (" + daysLeft + " days from " + today + ")");
        System.out.println("    Link: <https://docs.example.com/migrate-v2>; rel=\"deprecation\"");
        System.out.println("  Changelog entry (what integrators actually read):");
        System.out.println("    ## 2026-01-01 - v2.1.0");
        System.out.println("    - Added: GET /orders/{id} returns currency + totalPaise (additive)");
        System.out.println("    - Deprecated: /v1/*, sunset " + sunset + ", migration guide linked above");
        System.out.println("    - Fixed: cursor pagination skipped rows when prices tied");
        System.out.println("DX checklist - a new developer should succeed in one sitting:");
        List.of("sandbox with test keys + fake data (no real money, no approval queue)",
                "copy-paste curl examples that actually run, for every endpoint",
                "error messages that say how to fix it (concept 2), request id in every error",
                "SDKs / generated clients from the OpenAPI contract (concept 12)",
                "status page + changelog + deprecation policy published before you need them",
                "versioning promise in writing: additive changes anytime, breaking = new major")
                .forEach(s -> System.out.println("   [ ] " + s));
        System.out.println("Lifecycle: design -> beta -> GA -> deprecated (headers) -> sunset -> removed,");
        System.out.println("with usage metrics per version so removal day has zero surprise callers.");
    }
}
