import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Computer Networks track — all 20 concepts from the README, in order, as
 * runnable demos.
 *
 * <p>Single file, Java 21, JDK only, NO real network calls: DNS, TCP, TLS,
 * load balancers etc. are simulated with fixed inputs, so the output is
 * deterministic and it runs anywhere, offline.
 *
 * <p>Run: {@code java NetworksExamples.java}
 * (or: javac NetworksExamples.java && java NetworksExamples)
 */
public class NetworksExamples {

    public static void main(String[] args) {
        System.out.println("=== Computer Networks: 20 concept demos (simulated, offline) ===");
        concept01OsiAndTcpIpModels();
        concept02IpAddressingSubnettingCidr();
        concept03DnsResolution();
        concept04TcpHandshakeAndReliability();
        concept05UdpAndWhenLossIsOkay();
        concept06HttpVersions();
        concept07HttpsTlsHandshakeAndCertificates();
        concept08WebSocketsSsePolling();
        concept09LoadBalancingL4VsL7();
        concept10CdnAndEdgeCaching();
        concept11NatPortsAndFirewalls();
        concept12RoutingAndBgpBasics();
        concept13LatencyBandwidthThroughputJitter();
        concept14CongestionControlAndBackpressure();
        concept15ProxiesForwardVsReverse();
        concept16VpnAndPrivateNetworkingVpc();
        concept17EmailProtocolsSmtpImap();
        concept18NetworkTroubleshootingToolbox();
        concept19NetworkSecurityAttacksAndDefence();
        concept20WifiAndLastMileBasics();
        System.out.println("\nAll 20 network demos finished.");
    }

    // ---------------------------------------------------------------- helpers

    private static void heading(int n, String title) {
        System.out.printf("%n--- %d. %s ---%n", n, title);
    }

    private static long ipToLong(String ip) {
        long value = 0;
        for (String octet : ip.split("\\.")) {
            value = (value << 8) | Long.parseLong(octet);
        }
        return value;
    }

    private static String longToIp(long value) {
        return ((value >> 24) & 0xFF) + "." + ((value >> 16) & 0xFF) + "."
                + ((value >> 8) & 0xFF) + "." + (value & 0xFF);
    }

    private static long maskForPrefix(int prefix) {
        return prefix == 0 ? 0L : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
    }

    private static boolean inCidr(String ip, String cidr) {
        String[] parts = cidr.split("/");
        int prefix = Integer.parseInt(parts[1]);
        long mask = maskForPrefix(prefix);
        return (ipToLong(ip) & mask) == (ipToLong(parts[0]) & mask);
    }

    // ------------------------------------------------- 1. OSI & TCP/IP models

    private static void concept01OsiAndTcpIpModels() {
        heading(1, "OSI & TCP/IP models");
        System.out.println("One HTTPS request, mapped through both models (top = closest to user):");
        String[][] layers = {
                {"7 Application",  "Application", "HTTP request: GET /orders/42"},
                {"6 Presentation", "Application", "TLS encryption, JSON encoding"},
                {"5 Session",      "Application", "TLS session / connection state"},
                {"4 Transport",    "Transport",   "TCP segment, port 443, sequence numbers"},
                {"3 Network",      "Internet",    "IP packet, src/dst IP, routers forward it"},
                {"2 Data Link",    "Link",        "Ethernet/Wi-Fi frame, MAC addresses, one hop"},
                {"1 Physical",     "Link",        "Bits as radio waves / light / voltage"}};
        System.out.printf("  %-16s | %-11s | %s%n", "OSI layer", "TCP/IP", "What happens here");
        for (String[] row : layers) {
            System.out.printf("  %-16s | %-11s | %s%n", row[0], row[1], row[2]);
        }
        // Encapsulation: each layer wraps the payload with its own header.
        int payload = 500, tls = 29, tcp = 20, ip = 20, ethernet = 38;
        System.out.printf("  Encapsulation: %dB HTTP + %dB TLS + %dB TCP + %dB IP + %dB Ethernet = %dB on the wire%n",
                payload, tls, tcp, ip, ethernet, payload + tls + tcp + ip + ethernet);
        System.out.println("Each layer only talks to the same layer on the other side (peer protocols);");
        System.out.println("routers work at layer 3, switches at layer 2, load balancers at 4 or 7 (concept 9).");
    }

    // ------------------------------------------------- 2. IP addressing, subnetting, CIDR

    private static void concept02IpAddressingSubnettingCidr() {
        heading(2, "IP addressing, subnetting, CIDR");
        // Split 192.168.1.0/24 into 4 equal subnets -> borrow 2 bits -> /26 each.
        long base = ipToLong("192.168.1.0");
        int prefix = 26;
        long subnetSize = 1L << (32 - prefix);          // 64 addresses
        long usableHosts = subnetSize - 2;              // minus network + broadcast
        System.out.println("Split 192.168.1.0/24 into 4 subnets (/26 each):");
        for (int i = 0; i < 4; i++) {
            long network = base + i * subnetSize;
            long broadcast = network + subnetSize - 1;
            System.out.printf("  subnet %d: %-15s/%d  usable %s - %s  (%d hosts, broadcast %s)%n",
                    i + 1, longToIp(network), prefix,
                    longToIp(network + 1), longToIp(broadcast - 1),
                    usableHosts, longToIp(broadcast));
        }
        // Which network does an address belong to?
        String ip = "10.0.5.37";
        int p = 20;
        long network = ipToLong(ip) & maskForPrefix(p);
        System.out.printf("%s/%d -> network %s, broadcast %s, %d usable hosts%n",
                ip, p, longToIp(network),
                longToIp(network | (~maskForPrefix(p) & 0xFFFFFFFFL)),
                (1L << (32 - p)) - 2);
        // Private (RFC 1918) vs public: private addresses are never routed on the internet.
        for (String candidate : new String[]{"192.168.1.10", "10.0.5.37", "172.16.0.5", "8.8.8.8"}) {
            boolean priv = inCidr(candidate, "10.0.0.0/8")
                    || inCidr(candidate, "172.16.0.0/12")
                    || inCidr(candidate, "192.168.0.0/16");
            System.out.printf("  %-13s -> %s%n", candidate,
                    priv ? "private (needs NAT to reach internet, concept 11)" : "public");
        }
        System.out.println("CIDR cheat: /24=254 hosts, /25=126, /26=62, /30=2 (router links), /32=1 host.");
    }

    // ------------------------------------------------- 3. DNS resolution

    private static void concept03DnsResolution() {
        heading(3, "DNS resolution");
        record DnsRecord(String type, String value, int ttlSeconds) {}
        // Simulated authoritative zone - no real DNS is queried.
        Map<String, List<DnsRecord>> zone = new LinkedHashMap<>();
        zone.put("shop.example.com", List.of(new DnsRecord("CNAME", "lb-1.example.net", 300)));
        zone.put("lb-1.example.net", List.of(new DnsRecord("A", "203.0.113.10", 60),
                                             new DnsRecord("AAAA", "2001:db8::10", 60)));
        zone.put("example.com", List.of(new DnsRecord("MX", "10 mail.example.com", 3600),
                                        new DnsRecord("TXT", "v=spf1 -all", 3600)));

        System.out.println("Record types: A=IPv4, AAAA=IPv6, CNAME=alias, MX=mail server, TXT=text/SPF.");
        // Chase the CNAME chain like a resolver does.
        String name = "shop.example.com";
        while (true) {
            DnsRecord first = zone.get(name).get(0);
            System.out.printf("  %-18s %s -> %s (TTL %ds)%n", name, first.type(), first.value(),
                    first.ttlSeconds());
            if (!first.type().equals("CNAME")) break;
            name = first.value();
        }
        // TTL cache simulation with a fixed clock.
        Map<String, Long> cacheExpiry = new LinkedHashMap<>(); // name -> expires at second t
        for (long t : new long[]{0, 30, 59, 61, 90}) {
            Long expiry = cacheExpiry.get("lb-1.example.net");
            if (expiry != null && t < expiry) {
                System.out.printf("  t=%3ds lookup lb-1.example.net -> CACHE HIT (expires t=%ds)%n", t, expiry);
            } else {
                cacheExpiry.put("lb-1.example.net", t + 60);
                System.out.printf("  t=%3ds lookup lb-1.example.net -> cache miss, ask authoritative, TTL 60s%n", t);
            }
        }
        System.out.println("Resolution path: browser cache -> OS -> recursive resolver -> root -> TLD ->");
        System.out.println("authoritative. Lower TTL BEFORE a planned IP change, not after: caches that");
        System.out.println("already hold the old answer keep it until their TTL expires ('propagation').");
    }

    // ------------------------------------------------- 4. TCP handshake & reliability

    private static void concept04TcpHandshakeAndReliability() {
        heading(4, "TCP handshake & reliability");
        System.out.println("3-way handshake (client ISN=1000, server ISN=5000):");
        System.out.println("  client -> server  SYN        seq=1000");
        System.out.println("  server -> client  SYN-ACK    seq=5000 ack=1001");
        System.out.println("  client -> server  ACK        seq=1001 ack=5001   (connection ESTABLISHED)");
        // State machine walk, both ends.
        Map<String, String> transitions = new LinkedHashMap<>();
        transitions.put("CLOSED + active open", "SYN-SENT");
        transitions.put("SYN-SENT + SYN-ACK received", "ESTABLISHED");
        transitions.put("ESTABLISHED + close()", "FIN-WAIT-1");
        transitions.put("FIN-WAIT-1 + ACK", "FIN-WAIT-2");
        transitions.put("FIN-WAIT-2 + FIN received", "TIME-WAIT (wait 2*MSL, catch stray packets)");
        transitions.put("TIME-WAIT + timeout", "CLOSED");
        transitions.forEach((event, state) -> System.out.printf("  %-38s -> %s%n", event, state));

        // Reliability: segments arrive out of order + one is lost; receiver buffers,
        // delivers in order, and the sender retransmits what was never ACKed.
        List<Integer> arrived = List.of(1, 3, 4, 2, 5); // segment 2 delayed, none lost here
        Set<Integer> buffer = new LinkedHashSet<>();
        int nextExpected = 1;
        List<Integer> delivered = new ArrayList<>();
        for (int seq : arrived) {
            buffer.add(seq);
            while (buffer.contains(nextExpected)) {
                delivered.add(nextExpected);
                buffer.remove(nextExpected);
                nextExpected++;
            }
            System.out.printf("  segment %d arrives -> delivered to app so far %s, buffered %s%n",
                    seq, delivered, buffer);
        }
        System.out.println("Lost segment = no ACK before timeout -> retransmit. Flow control: receiver");
        System.out.println("advertises a window so a fast sender cannot drown a slow receiver (concept 14).");
    }

    // ------------------------------------------------- 5. UDP & when loss is okay

    private static void concept05UdpAndWhenLossIsOkay() {
        heading(5, "UDP & when loss is okay");
        Map<String, String> choice = new LinkedHashMap<>();
        choice.put("file download / payment API", "TCP - every byte, in order, or fail loudly");
        choice.put("live video call / game state", "UDP - a late packet is useless, skip it");
        choice.put("DNS query (small, retry cheap)", "UDP - one packet each way, retry on timeout");
        choice.put("HTTP/3 (QUIC)", "UDP + reliability rebuilt in user space, per-stream");
        choice.forEach((use, pick) -> System.out.printf("  %-36s -> %s%n", use, pick));

        // Deterministic loss: every 5th packet of 20 is dropped on the wire.
        int sent = 20, dropped = 0;
        List<Integer> voicePlayed = new ArrayList<>();
        for (int i = 1; i <= sent; i++) {
            if (i % 5 == 0) { dropped++; continue; }
            voicePlayed.add(i);
        }
        System.out.printf("  voice over UDP: sent %d, lost %d, played %s (tiny gaps, no stall)%n",
                sent, dropped, voicePlayed);
        System.out.printf("  file over TCP:  same %d losses -> %d retransmissions, app sees all %d in order%n",
                dropped, dropped, sent);
        System.out.println("UDP header is 8 bytes (ports, length, checksum); TCP is 20+ with state per");
        System.out.println("connection. UDP gives no ordering, dedupe or congestion control - app's job.");
    }

    // ------------------------------------------------- 6. HTTP/1.1, HTTP/2, HTTP/3

    private static void concept06HttpVersions() {
        heading(6, "HTTP/1.1, HTTP/2, HTTP/3");
        String[][] table = {
                {"", "HTTP/1.1", "HTTP/2", "HTTP/3"},
                {"Transport", "TCP", "TCP", "QUIC over UDP"},
                {"Parallelism", "1 req/conn (6 conns typical)", "many streams, 1 conn", "many streams, 1 conn"},
                {"Headers", "plain text, repeated", "HPACK compressed", "QPACK compressed"},
                {"Packet loss", "stalls that connection", "stalls ALL streams (TCP HOL)", "stalls only that stream"},
                {"Handshake", "TCP + TLS = 2 RTT", "TCP + TLS = 2 RTT", "1 RTT, 0-RTT on resume"}};
        for (String[] row : table) {
            System.out.printf("  %-12s | %-28s | %-30s | %s%n", row[0], row[1], row[2], row[3]);
        }
        // Simple model: 12 objects, 100ms RTT, each object 1 RTT to fetch.
        int objects = 12, rttMs = 100;
        int http11OneConn = objects * rttMs;                    // strictly serial
        int http11SixConn = (int) Math.ceil(objects / 6.0) * rttMs;
        int http2 = rttMs;                                      // multiplexed (bandwidth aside)
        System.out.printf("  model: %d objects, RTT %dms -> HTTP/1.1 1 conn %dms, 6 conns %dms, HTTP/2 %dms%n",
                objects, rttMs, http11OneConn, http11SixConn, http2);
        System.out.println("Head-of-line blocking: HTTP/1.1 one slow response blocks its connection;");
        System.out.println("HTTP/2 fixes that at HTTP layer but TCP loss still blocks every stream -");
        System.out.println("HTTP/3/QUIC moves streams into UDP so loss blocks only the affected stream.");
    }

    // ------------------------------------------------- 7. HTTPS TLS handshake & certificates

    private static boolean hostnameMatches(String certName, String host) {
        if (certName.startsWith("*.")) {
            String suffix = certName.substring(1); // ".example.com"
            String firstLabel = host.substring(0, Math.max(0, host.length() - suffix.length()));
            return host.endsWith(suffix) && !firstLabel.isEmpty() && !firstLabel.contains(".");
        }
        return certName.equals(host);
    }

    private static void concept07HttpsTlsHandshakeAndCertificates() {
        heading(7, "HTTPS TLS handshake & certificates");
        System.out.println("TLS 1.3 handshake (1 RTT, then encrypted application data):");
        List.of("1. ClientHello: supported versions/ciphers, key share, SNI=shop.example.com,",
                "   ALPN=[h2, http/1.1]  (SNI lets one IP host many sites' certificates)",
                "2. ServerHello: chosen cipher + key share; then encrypted: certificate,",
                "   CertificateVerify (proves it holds the private key), Finished",
                "3. Client verifies chain to a trusted CA + hostname + expiry, sends Finished",
                "4. Both derive session keys (ECDHE = forward secrecy); HTTP flows encrypted")
                .forEach(s -> System.out.println("  " + s));
        // Certificate checks a browser performs, as pure logic with fixed dates.
        LocalDate today = LocalDate.of(2026, 1, 1);
        record Cert(String name, LocalDate expires, boolean chainTrusted) {}
        List<Cert> certs = List.of(
                new Cert("shop.example.com", LocalDate.of(2026, 6, 1), true),
                new Cert("*.example.com", LocalDate.of(2026, 6, 1), true),
                new Cert("shop.example.com", LocalDate.of(2025, 12, 1), true),   // expired
                new Cert("other.example.com", LocalDate.of(2026, 6, 1), true),   // wrong host
                new Cert("shop.example.com", LocalDate.of(2026, 6, 1), false));  // untrusted CA
        for (Cert c : certs) {
            String verdict;
            if (!c.chainTrusted()) verdict = "REJECT: chain does not lead to a trusted CA";
            else if (today.isAfter(c.expires())) verdict = "REJECT: expired "
                    + ChronoUnit.DAYS.between(c.expires(), today) + " days ago";
            else if (!hostnameMatches(c.name(), "shop.example.com")) verdict = "REJECT: name mismatch";
            else verdict = "OK (" + ChronoUnit.DAYS.between(today, c.expires()) + " days left)";
            System.out.printf("  cert for %-18s expires %s trusted=%-5s -> %s%n",
                    c.name(), c.expires(), c.chainTrusted(), verdict);
        }
        System.out.println("Wildcard *.example.com covers shop.example.com, NOT a.b.example.com or example.com.");
        System.out.println("Automate renewal (ACME/Let's Encrypt) and alert at 30/14/7 days - expiry is an outage.");
    }

    // ------------------------------------------------- 8. WebSockets & SSE & polling

    private static void concept08WebSocketsSsePolling() {
        heading(8, "WebSockets & SSE & polling");
        // Cost model: 60 seconds, server has 6 updates; each poll/response overhead ~800B headers.
        int seconds = 60, updates = 6, headerBytes = 800, updateBytes = 120;
        int pollingRequests = seconds / 5; // poll every 5s
        System.out.printf("  polling every 5s: %d requests, %d bytes overhead, avg update delay 2.5s%n",
                pollingRequests, pollingRequests * headerBytes);
        System.out.printf("  long polling:     %d requests (held open until update), delay ~0s%n", updates);
        System.out.printf("  SSE:              1 connection, server pushes %d events (%d bytes), auto-reconnect%n",
                updates, updates * updateBytes);
        System.out.printf("  WebSocket:        1 connection, full-duplex, ~2-14B frame overhead per message%n");
        Map<String, String> choice = new LinkedHashMap<>();
        choice.put("chat / multiplayer game (both sides talk)", "WebSocket");
        choice.put("stock ticker / notifications / live feed (server -> client)", "SSE");
        choice.put("job status page, simple, low frequency", "polling (or long polling)");
        choice.forEach((need, pick) -> System.out.printf("  %-55s -> %s%n", need, pick));
        System.out.println("SSE is plain HTTP (proxies/CDNs friendly, Last-Event-ID resume); WebSocket");
        System.out.println("needs upgrade handling at every proxy and its own heartbeat/reconnect logic.");
    }

    // ------------------------------------------------- 9. Load balancing L4 vs L7

    private static void concept09LoadBalancingL4VsL7() {
        heading(9, "Load balancing L4 vs L7");
        List<String> backends = List.of("app-1", "app-2", "app-3");
        // L4: hash the connection 4-tuple (src IP/port, dst IP/port) - cannot see HTTP.
        System.out.println("L4 (transport): same client connection always lands on the same backend:");
        for (String client : new String[]{"203.0.113.7:51001", "203.0.113.7:51002", "198.51.100.9:40000"}) {
            int idx = Math.floorMod(client.hashCode(), backends.size());
            System.out.printf("  conn %-20s -> %s%n", client, backends.get(idx));
        }
        // L7: route on HTTP host/path/headers; can terminate TLS and retry idempotent GETs.
        System.out.println("L7 (application): route by what the request actually asks for:");
        Map<String, String> l7Rules = new LinkedHashMap<>();
        l7Rules.put("api.example.com/*", "api-pool");
        l7Rules.put("example.com/images/*", "static-pool (or CDN)");
        l7Rules.put("example.com/*", "web-pool");
        l7Rules.forEach((rule, pool) -> System.out.printf("  %-24s -> %s%n", rule, pool));
        // Health checks remove dead backends from rotation (round-robin over healthy only).
        Set<String> healthy = new LinkedHashSet<>(List.of("app-1", "app-3")); // app-2 failed checks
        List<String> healthyList = new ArrayList<>(healthy);
        System.out.print("  round-robin with app-2 unhealthy: ");
        for (int i = 0; i < 6; i++) {
            System.out.print(healthyList.get(i % healthyList.size()) + (i < 5 ? " " : "\n"));
        }
        System.out.println("Sticky sessions pin a user to one backend (stateful apps); stateless apps");
        System.out.println("+ shared session store scale and fail over far better. TLS termination at");
        System.out.println("the LB simplifies certs but means plaintext (or re-encryption) behind it.");
    }

    // ------------------------------------------------- 10. CDN & edge caching

    private static void concept10CdnAndEdgeCaching() {
        heading(10, "CDN & edge caching");
        // Edge cache simulation: URL -> expiry second; origin fetch counted on miss.
        Map<String, Long> edgeCache = new LinkedHashMap<>();
        int originFetches = 0, hits = 0;
        Object[][] requests = { // {timeSec, url, ttlSec}
                {0, "/logo.png", 3600}, {10, "/logo.png", 3600}, {20, "/app.js", 300},
                {40, "/logo.png", 3600}, {400, "/app.js", 300}, {410, "/app.js", 300}};
        for (Object[] r : requests) {
            long t = (Integer) r[0];
            String url = (String) r[1];
            long ttl = (Integer) r[2];
            Long expiry = edgeCache.get(url);
            if (expiry != null && t < expiry) {
                hits++;
                System.out.printf("  t=%4ds GET %-10s -> HIT  (served at edge, origin untouched)%n", t, url);
            } else {
                originFetches++;
                edgeCache.put(url, t + ttl);
                System.out.printf("  t=%4ds GET %-10s -> MISS (fetch origin, cache %ds)%n", t, url, ttl);
            }
        }
        System.out.printf("  hit ratio %d/%d = %.0f%%, origin fetches %d%n",
                hits, requests.length, 100.0 * hits / requests.length, originFetches);
        // Purge + versioned URLs: the two ways to ship a fix before TTL expires.
        edgeCache.remove("/logo.png");
        System.out.println("  purge /logo.png -> next request MISSes and refetches the fixed file");
        System.out.println("Better: fingerprinted URLs (/app.a1b2c3.js) with max-age=31536000, immutable;");
        System.out.println("HTML stays short-TTL and points at the new fingerprint. Never CDN-cache");
        System.out.println("personalized responses unless the cache key includes the user (vary carefully).");
    }

    // ------------------------------------------------- 11. NAT, ports & firewalls

    private static void concept11NatPortsAndFirewalls() {
        heading(11, "NAT, ports & firewalls");
        // NAT table: many private devices share one public IP via unique public ports.
        Map<String, String> natTable = new LinkedHashMap<>(); // public ip:port -> private ip:port
        String publicIp = "203.0.113.1";
        String[][] flows = {{"192.168.1.10", "51001", "93.184.216.34:443"},
                            {"192.168.1.11", "51001", "93.184.216.34:443"},
                            {"192.168.1.10", "51002", "8.8.8.8:53"}};
        int nextPublicPort = 40000;
        for (String[] f : flows) {
            String publicSide = publicIp + ":" + nextPublicPort++;
            natTable.put(publicSide, f[0] + ":" + f[1]);
            System.out.printf("  %s:%s -> %s   seen by server as %s%n",
                    f[0], f[1], f[2], publicSide);
        }
        System.out.println("  reply to " + publicIp + ":40001 -> NAT looks up table -> "
                + natTable.get(publicIp + ":40001") + " (right device, right app)");
        System.out.println("  unsolicited inbound packet, no table entry -> dropped (NAT as accidental firewall)");

        // Stateful firewall: first matching rule wins; return traffic of allowed
        // outbound connections is permitted automatically.
        record Rule(String direction, int port, String action) {}
        List<Rule> rules = List.of(
                new Rule("in", 22, "ALLOW only from office IP"),
                new Rule("in", 443, "ALLOW"),
                new Rule("in", 3306, "DENY (database never faces the internet)"),
                new Rule("out", 443, "ALLOW"));
        for (String[] packet : new String[][]{{"in", "443"}, {"in", "3306"}, {"in", "23"}, {"out", "443"}}) {
            int port = Integer.parseInt(packet[1]);
            String verdict = "DENY (default deny - no rule matched)";
            for (Rule r : rules) {
                if (r.direction().equals(packet[0]) && r.port() == port) { verdict = r.action(); break; }
            }
            System.out.printf("  packet %-3s port %-5d -> %s%n", packet[0], port, verdict);
        }
        System.out.println("Port forwarding = a permanent NAT entry (public 8080 -> 192.168.1.10:80);");
        System.out.println("cloud security groups are the same idea: allow-list, default deny, stateful.");
    }

    // ------------------------------------------------- 12. Routing & BGP basics

    private static void concept12RoutingAndBgpBasics() {
        heading(12, "Routing & BGP basics");
        // Longest-prefix match: the most specific route wins.
        Map<String, String> routeTable = new LinkedHashMap<>();
        routeTable.put("0.0.0.0/0", "default gateway 192.168.1.1");
        routeTable.put("10.0.0.0/8", "VPN tunnel");
        routeTable.put("10.1.2.0/24", "directly connected LAN");
        for (String dest : new String[]{"10.1.2.55", "10.9.9.9", "8.8.8.8"}) {
            String best = null;
            int bestPrefix = -1;
            for (Map.Entry<String, String> e : routeTable.entrySet()) {
                int prefix = Integer.parseInt(e.getKey().split("/")[1]);
                if (inCidr(dest, e.getKey()) && prefix > bestPrefix) {
                    bestPrefix = prefix;
                    best = e.getKey() + " via " + e.getValue();
                }
            }
            System.out.printf("  dest %-10s -> %s%n", dest, best);
        }
        // BGP path selection between autonomous systems (simplified, in priority order).
        record BgpPath(String via, int localPref, int asPathLength, int med) {}
        List<BgpPath> candidates = new ArrayList<>(List.of(
                new BgpPath("ISP-A", 100, 3, 50),
                new BgpPath("ISP-B", 120, 5, 10),   // higher local-pref wins despite longer path
                new BgpPath("ISP-C", 100, 2, 20)));
        candidates.sort(Comparator.comparingInt(BgpPath::localPref).reversed()
                .thenComparingInt(BgpPath::asPathLength)
                .thenComparingInt(BgpPath::med));
        System.out.println("  BGP candidates for 203.0.113.0/24, best first "
                + "(local-pref > AS-path length > MED):");
        candidates.forEach(p -> System.out.printf("    via %-6s localPref=%d asPath=%d med=%d%n",
                p.via(), p.localPref(), p.asPathLength(), p.med()));
        System.out.println("Traceroute reveals hops by expiring TTL one step at a time; a BGP hijack");
        System.out.println("(announcing someone else's prefix) diverts traffic - RPKI/ROA is the defence.");
    }

    // ------------------------------------------------- 13. Latency, bandwidth, throughput, jitter

    private static void concept13LatencyBandwidthThroughputJitter() {
        heading(13, "Latency, bandwidth, throughput, jitter");
        double fileMb = 100;              // 100 MB file
        double bandwidthMbps = 100;       // 100 Mbit/s link
        double rttMs = 80;
        double transferSec = fileMb * 8 / bandwidthMbps; // MB -> Mbit
        System.out.printf("  %s MB over %s Mbps: %.1fs of pure transfer (+ %.0fms RTT to start)%n",
                (int) fileMb, (int) bandwidthMbps, transferSec, rttMs);
        System.out.println("  Doubling bandwidth halves transfer time but does NOTHING for RTT:");
        System.out.println("  a chatty protocol doing 10 sequential round trips still waits "
                + (10 * (int) rttMs) + "ms.");
        // Bandwidth-delay product: how much data must be in flight to fill the pipe.
        double bdpBytes = bandwidthMbps * 1_000_000 / 8 * (rttMs / 1000);
        System.out.printf("  BDP = %.0f Mbps x %.0fms = %.0f KB in flight to saturate the link%n",
                bandwidthMbps, rttMs, bdpBytes / 1000);
        // Throughput cap from a fixed TCP window: window / RTT.
        double windowKb = 64;
        double maxThroughputMbps = windowKb * 1000 * 8 / (rttMs / 1000) / 1_000_000;
        System.out.printf("  with a %.0f KB window at %.0fms RTT, max throughput = %.1f Mbps "
                + "(window scaling fixes this)%n", windowKb, rttMs, maxThroughputMbps);
        // Jitter: variation in delay, the thing that breaks voice/video.
        int[] rtts = {40, 42, 41, 90, 43, 41, 120, 42};
        double jitterSum = 0;
        for (int i = 1; i < rtts.length; i++) jitterSum += Math.abs(rtts[i] - rtts[i - 1]);
        System.out.printf("  RTT samples %s -> avg jitter %.1fms (spikes hurt calls more than steady 80ms)%n",
                java.util.Arrays.toString(rtts), jitterSum / (rtts.length - 1));
        System.out.println("Bandwidth = road width, latency = road length, throughput = what you actually");
        System.out.println("achieve, jitter = how uneven the journey is. Bufferbloat: huge queues trade");
        System.out.println("throughput for terrible latency under load.");
    }

    // ------------------------------------------------- 14. Congestion control & backpressure

    private static void concept14CongestionControlAndBackpressure() {
        heading(14, "Congestion control & backpressure");
        // AIMD: slow-start doubling, then +1 per RTT; loss -> halve (simplified TCP).
        double cwnd = 1;          // congestion window, in segments
        double ssthresh = 16;
        System.out.println("  round  cwnd  event");
        for (int round = 1; round <= 12; round++) {
            String event;
            if (round == 8) {                       // simulated packet loss
                ssthresh = Math.max(2, cwnd / 2);
                cwnd = ssthresh;
                event = "LOSS -> halve window, ssthresh=" + (int) ssthresh;
            } else if (cwnd < ssthresh) {
                cwnd *= 2;
                event = "slow start (exponential)";
            } else {
                cwnd += 1;
                event = "congestion avoidance (+1/RTT)";
            }
            System.out.printf("  %5d  %4.0f  %s%n", round, cwnd, event);
        }
        System.out.println("Effective window = min(cwnd, receiver window): sender respects BOTH the");
        System.out.println("network's capacity and the receiver's buffer. Modern TCP (BBR) models the");
        System.out.println("bottleneck bandwidth/RTT instead of waiting for loss.");
        // Application-level backpressure: bounded queue between producer and consumer.
        int queueCapacity = 3;
        List<String> queue = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            if (queue.size() < queueCapacity) {
                queue.add("job-" + i);
                System.out.printf("  producer offers job-%d -> queued %s%n", i, queue);
            } else {
                System.out.printf("  producer offers job-%d -> queue FULL: apply backpressure "
                        + "(slow down / 429 / shed load, never grow memory forever)%n", i);
            }
        }
    }

    // ------------------------------------------------- 15. Proxies forward vs reverse

    private static void concept15ProxiesForwardVsReverse() {
        heading(15, "Proxies forward vs reverse");
        System.out.println("Forward proxy: sits in front of CLIENTS, hides them from servers.");
        System.out.println("  laptop -> corp-proxy:3128 -> internet   (filtering, caching, egress control)");
        System.out.println("  server sees: corp-proxy's IP, not the laptop's");
        System.out.println("Reverse proxy: sits in front of SERVERS, hides them from clients.");
        // Reverse-proxy routing table (nginx-style location blocks).
        Map<String, String> locations = new LinkedHashMap<>();
        locations.put("/api/", "http://app-pool:8080");
        locations.put("/images/", "http://static-pool:8080");
        locations.put("/", "http://web-pool:3000");
        for (String path : new String[]{"/api/orders", "/images/logo.png", "/about"}) {
            String upstream = locations.entrySet().stream()
                    .filter(e -> path.startsWith(e.getKey()))
                    .max(Comparator.comparingInt(e -> e.getKey().length())) // longest match wins
                    .map(Map.Entry::getValue).orElse("(none)");
            System.out.printf("  client GET %-16s -> reverse proxy -> %s%n", path, upstream);
        }
        System.out.println("  client sees: only proxy.example.com; backends stay on private IPs");
        System.out.println("Headers: proxy adds X-Forwarded-For (real client IP) + X-Forwarded-Proto;");
        System.out.println("apps must trust them ONLY from their own proxy, else clients can spoof IPs.");
        System.out.println("Same box, opposite direction: forward = client-side agent, reverse = server-side");
        System.out.println("front door (TLS termination, compression, rate limiting, load balancing).");
    }

    // ------------------------------------------------- 16. VPN & private networking VPC

    private static boolean cidrsOverlap(String a, String b) {
        long aStart = ipToLong(a.split("/")[0]) & maskForPrefix(Integer.parseInt(a.split("/")[1]));
        long aEnd = aStart | (~maskForPrefix(Integer.parseInt(a.split("/")[1])) & 0xFFFFFFFFL);
        long bStart = ipToLong(b.split("/")[0]) & maskForPrefix(Integer.parseInt(b.split("/")[1]));
        long bEnd = bStart | (~maskForPrefix(Integer.parseInt(b.split("/")[1])) & 0xFFFFFFFFL);
        return aStart <= bEnd && bStart <= aEnd;
    }

    private static void concept16VpnAndPrivateNetworkingVpc() {
        heading(16, "VPN & private networking VPC");
        System.out.println("VPC 10.0.0.0/16 split by exposure:");
        String[][] subnets = {
                {"10.0.1.0/24", "public ", "load balancer, NAT gateway (route 0.0.0.0/0 -> IGW)"},
                {"10.0.2.0/24", "private", "app servers (route 0.0.0.0/0 -> NAT, outbound only)"},
                {"10.0.3.0/24", "private", "database (no internet route at all)"}};
        for (String[] s : subnets) {
            System.out.printf("  %s %s  %s%n", s[0], s[1], s[2]);
        }
        // Route-table decision for a private app server.
        Map<String, String> routes = new LinkedHashMap<>();
        routes.put("10.0.0.0/16", "local (inside VPC)");
        routes.put("172.16.0.0/16", "VPN tunnel to office");
        routes.put("0.0.0.0/0", "NAT gateway (outbound internet, replies only)");
        for (String dest : new String[]{"10.0.3.20", "172.16.5.5", "8.8.8.8"}) {
            String best = null;
            int bestPrefix = -1;
            for (Map.Entry<String, String> e : routes.entrySet()) {
                int prefix = Integer.parseInt(e.getKey().split("/")[1]);
                if (inCidr(dest, e.getKey()) && prefix > bestPrefix) {
                    bestPrefix = prefix;
                    best = e.getValue();
                }
            }
            System.out.printf("  app server -> %-11s via %s%n", dest, best);
        }
        // Peering two VPCs only works if their CIDRs do not overlap.
        System.out.printf("  peer 10.0.0.0/16 with 10.1.0.0/16 -> overlap=%s (peering OK)%n",
                cidrsOverlap("10.0.0.0/16", "10.1.0.0/16"));
        System.out.printf("  peer 10.0.0.0/16 with 10.0.128.0/17 -> overlap=%s (peering impossible)%n",
                cidrsOverlap("10.0.0.0/16", "10.0.128.0/17"));
        System.out.println("VPN = encrypted tunnel over the internet (WireGuard/IPsec); a dedicated link");
        System.out.println("(Direct Connect/ExpressRoute) trades cost for predictable latency/bandwidth.");
    }

    // ------------------------------------------------- 17. Email & messaging protocols SMTP/IMAP

    private static void concept17EmailProtocolsSmtpImap() {
        heading(17, "Email & messaging protocols SMTP/IMAP");
        System.out.println("SMTP sends (submission 587, server-to-server 25); IMAP/POP3 retrieve:");
        List.of("1. Mail app --SMTP+auth--> smtp.example.com        (submission)",
                "2. smtp.example.com looks up MX for recipient domain (concept 3)",
                "3. smtp.example.com --SMTP--> mx.recipient.com      (relay, TLS if offered)",
                "4. Recipient app --IMAP 993--> mailbox server       (sync folders, stays on server)",
                "   POP3 instead downloads and typically deletes - one device only")
                .forEach(s -> System.out.println("  " + s));
        // Anti-spoofing records a domain publishes in DNS.
        String domain = "example.com";
        Map<String, String> records = new LinkedHashMap<>();
        records.put("SPF  (TXT " + domain + ")",
                "v=spf1 include:_spf.mailprovider.com ip4:203.0.113.5 -all");
        records.put("DKIM (TXT selector1._domainkey." + domain + ")",
                "v=DKIM1; k=rsa; p=MIGfMA0GCSqGSIb3...(public key)");
        records.put("DMARC (TXT _dmarc." + domain + ")",
                "v=DMARC1; p=reject; rua=mailto:dmarc@" + domain + "; adkim=s; aspf=s");
        records.forEach((k, v) -> System.out.printf("  %-42s %s%n", k, v));
        // DMARC alignment: the visible From domain must match SPF or DKIM domain.
        for (String[] mail : new String[][]{{"example.com", "example.com", "PASS"},
                                            {"example.com", "bulk-sender.net", "FAIL -> p=reject: drop"}}) {
            System.out.printf("  From=%s, DKIM d=%s -> DMARC alignment %s%n", mail[0], mail[1], mail[2]);
        }
        System.out.println("SPF says WHO may send, DKIM proves the message was not altered (signature),");
        System.out.println("DMARC ties both to the From domain and tells receivers what to do on failure.");
        System.out.println("SPF gotcha: max 10 DNS lookups per check - nested includes blow the limit fast.");
    }

    // ------------------------------------------------- 18. Network troubleshooting toolbox

    private static void concept18NetworkTroubleshootingToolbox() {
        heading(18, "Network troubleshooting toolbox");
        System.out.println("Work bottom-up; each layer proven before blaming the next:");
        String[][] checklist = {
                {"1 DNS", "dig shop.example.com", "name resolves? right IP? (concept 3)"},
                {"2 TCP", "nc -vz / Test-NetConnection", "port reachable? refused vs timeout differ"},
                {"3 TLS", "openssl s_client -connect host:443", "cert valid, SNI, expiry? (concept 7)"},
                {"4 HTTP", "curl -v https://...", "status, redirects, headers, timing breakdown"},
                {"5 App", "logs + trace id", "request arrived? slow query downstream?"},
                {"paths", "ping / traceroute / mtr", "where do packets stop or slow down?"},
                {"local", "ss -tlnp / ip route", "listening? right interface/route? (concept 12)"},
                {"packets", "tcpdump / Wireshark", "last resort: see the actual bytes/flags"}};
        for (String[] row : checklist) {
            System.out.printf("  %-8s %-34s %s%n", row[0], row[1], row[2]);
        }
        // Decision tree over simulated probe results.
        record Probes(boolean dnsOk, boolean tcpOk, boolean tlsOk, int httpStatus) {}
        List<Probes> scenarios = List.of(
                new Probes(false, false, false, 0),
                new Probes(true, false, false, 0),
                new Probes(true, true, false, 0),
                new Probes(true, true, true, 502),
                new Probes(true, true, true, 200));
        for (Probes p : scenarios) {
            String diagnosis;
            if (!p.dnsOk()) diagnosis = "DNS layer: check resolver, record, TTL cache";
            else if (!p.tcpOk()) diagnosis = "TCP layer: firewall/security group, wrong port, host down"
                    + " (refused = host reachable, nothing listening; timeout = packets dropped)";
            else if (!p.tlsOk()) diagnosis = "TLS layer: expired/wrong-host cert, SNI, old protocol";
            else if (p.httpStatus() >= 500) diagnosis = "HTTP " + p.httpStatus()
                    + ": proxy reached but backend failed - check app logs/health";
            else diagnosis = "network path healthy (HTTP " + p.httpStatus() + ") - bug is in app/data";
            System.out.printf("  probes dns=%-5s tcp=%-5s tls=%-5s http=%-3d -> %s%n",
                    p.dnsOk(), p.tcpOk(), p.tlsOk(), p.httpStatus(), diagnosis);
        }
    }

    // ------------------------------------------------- 19. Network security attacks & defence

    private static void concept19NetworkSecurityAttacksAndDefence() {
        heading(19, "Network security attacks & defence");
        String[][] table = {
                {"DDoS flood", "CDN/anycast absorption, rate limits, upstream scrubbing"},
                {"MITM (fake AP/proxy)", "TLS everywhere + HSTS; cert validation never disabled"},
                {"DNS spoofing/cache poison", "DNSSEC, DoH/DoT, random source ports + TXIDs"},
                {"Port scanning / recon", "default-deny firewall, expose only 443, fail2ban"},
                {"BGP hijack", "RPKI/ROA, monitor announcements (concept 12)"},
                {"ARP spoofing on LAN", "dynamic ARP inspection, port security, segmentation"},
                {"Credential stuffing", "MFA, breached-password checks, login rate limits"},
                {"Lateral movement", "segmentation/VPC tiers, least-privilege security groups"}};
        for (String[] row : table) {
            System.out.printf("  %-28s -> %s%n", row[0], row[1]);
        }
        // Port-scan detector: many distinct ports from one source in a short window.
        Map<String, Set<Integer>> portsBySource = new LinkedHashMap<>();
        Object[][] events = {{"198.51.100.66", 22}, {"198.51.100.66", 80}, {"198.51.100.66", 443},
                {"198.51.100.66", 3306}, {"198.51.100.66", 5432}, {"198.51.100.66", 6379},
                {"203.0.113.7", 443}, {"203.0.113.7", 443}};
        for (Object[] e : events) {
            portsBySource.computeIfAbsent((String) e[0], k -> new LinkedHashSet<>())
                    .add((Integer) e[1]);
        }
        portsBySource.forEach((src, ports) -> System.out.printf(
                "  source %-14s touched %d distinct ports %s -> %s%n", src, ports.size(), ports,
                ports.size() >= 5 ? "ALERT: likely port scan, block + investigate"
                                  : "normal client behaviour"));
        System.out.println("Defence in depth: no single control is trusted; segment so one breach");
        System.out.println("cannot reach the database tier (concepts 11, 16).");
    }

    // ------------------------------------------------- 20. 5G/Wi-Fi & last-mile basics

    private static void concept20WifiAndLastMileBasics() {
        heading(20, "5G/Wi-Fi & last-mile basics");
        record AccessPoint(String ssid, int channel, int rssiDbm, String band) {}
        List<AccessPoint> scan = List.of(
                new AccessPoint("HomeWiFi", 1, -55, "2.4GHz"),
                new AccessPoint("NeighbourA", 3, -70, "2.4GHz"),  // overlaps ch 1 and 6
                new AccessPoint("NeighbourB", 6, -65, "2.4GHz"),
                new AccessPoint("HomeWiFi-5G", 44, -62, "5GHz"),
                new AccessPoint("CafeWiFi", 11, -80, "2.4GHz"));
        for (AccessPoint ap : scan) {
            String quality = ap.rssiDbm() >= -50 ? "excellent"
                    : ap.rssiDbm() >= -60 ? "good"
                    : ap.rssiDbm() >= -70 ? "fair (video may buffer)"
                    : "weak (drops likely)";
            System.out.printf("  %-12s %-6s channel %-3d RSSI %d dBm -> %s%n",
                    ap.ssid(), ap.band(), ap.channel(), ap.rssiDbm(), quality);
        }
        // Channel picker for 2.4GHz: only 1/6/11 are non-overlapping; score each by
        // interference from APs within 4 channels, weighted by their signal strength.
        int bestChannel = 1;
        double bestScore = Double.MAX_VALUE;
        for (int candidate : new int[]{1, 6, 11}) {
            double interference = 0;
            for (AccessPoint ap : scan) {
                if (!ap.band().equals("2.4GHz")) continue;
                int distance = Math.abs(ap.channel() - candidate);
                if (distance < 5) {
                    interference += (5 - distance) * Math.pow(10, ap.rssiDbm() / 10.0);
                }
            }
            System.out.printf("  candidate channel %2d: interference score %.3g%n", candidate, interference);
            if (interference < bestScore) { bestScore = interference; bestChannel = candidate; }
        }
        System.out.println("  -> pick channel " + bestChannel + " (least interference among 1/6/11)");
        System.out.println("5GHz: more non-overlapping channels + wider widths, shorter range; 2.4GHz");
        System.out.println("reaches further through walls. Roaming: client decides when to switch AP -");
        System.out.println("sticky clients cling to a weak AP; 802.11k/v/r + sane TX power help.");
        System.out.println("5G last mile: high bandwidth, but latency/jitter vary with cell load and");
        System.out.println("signal - fine for streaming, measure before trusting it for voice/gaming.");
    }
}
