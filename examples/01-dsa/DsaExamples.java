// Software Engineering Mastery - Track 1: DSA (20 concepts, README order)
// Single-file Java 21, no external dependencies, no package.
// Run:  java DsaExamples.java        (or: javac DsaExamples.java && java DsaExamples)
// Every demo uses a real-life flavoured input and prints labelled output.
// The "Expected:" comment above each demo is the exact line(s) it prints.
import java.util.*;
public class DsaExamples {
    public static void main(String[] args) {
        demo01ArraysAndComplexity(); demo02StringsAndPatternMatching();
        demo03HashMapAndHashSet(); demo04TwoPointers();
        demo05SlidingWindow(); demo06Stack();
        demo07QueueAndDeque(); demo08LinkedList();
        demo09BinarySearch(); demo10SortingTradeOffs();
        demo11RecursionDivideAndConquer(); demo12Backtracking();
        demo13TreesAndTraversals(); demo14BstAndBalancedTrees();
        demo15HeapPriorityQueue(); demo16Trie();
        demo17GraphsBfsDfs(); demo18ShortestPaths();
        demo19UnionFind(); demo20DpAndGreedy();
    }
    private static void header(int n, String title) {
        System.out.println("\n=== " + n + ". " + title + " ===");
    }

    // 1. Arrays & complexity
    //    Flight seat map: seat by index is O(1); finding a passenger by
    //    name scans the manifest O(n). A dynamic array doubles when full,
    //    so appends are amortised O(1).  Expected:
    //   Seat index 2 (14C) holds: Meera
    //   Manifest scan for 'Kabir' -> index 3 (O(n) search)
    //   Dynamic array after 5 appends: [A1, A2, A3, A4, A5] capacity=8
    static void demo01ArraysAndComplexity() {
        header(1, "Arrays & complexity");
        String[] seats = {"Aarav", "Zoya", "Meera", "Kabir", "Isha"};
        System.out.println("Seat index 2 (14C) holds: " + seats[2]); // O(1) access
        int found = -1;
        for (int i = 0; i < seats.length; i++) {                     // O(n) search
            if (seats[i].equals("Kabir")) { found = i; break; }
        }
        System.out.println("Manifest scan for 'Kabir' -> index " + found + " (O(n) search)");
        // Hand-rolled dynamic array: grow x2 when full.
        String[] buf = new String[2];
        int size = 0;
        for (String s : new String[]{"A1", "A2", "A3", "A4", "A5"}) {
            if (size == buf.length) buf = Arrays.copyOf(buf, buf.length * 2);
            buf[size++] = s;
        }
        System.out.println("Dynamic array after 5 appends: " + Arrays.toString(Arrays.copyOf(buf, size)) + " capacity=" + buf.length);
    }

    // 2. Strings & pattern matching
    //    Anagram check by frequency count O(n); KMP search finds 'refund'
    //    in a support ticket in O(n + m) without rescanning characters.  Expected:
    //   'listen' / 'silent' anagram? true
    //   KMP: 'refund' found in ticket at index 17
    static void demo02StringsAndPatternMatching() {
        header(2, "Strings & pattern matching");
        System.out.println("'listen' / 'silent' anagram? " + isAnagram("listen", "silent"));
        String ticket = "customer wants a refund for flight EK364 please";
        System.out.println("KMP: 'refund' found in ticket at index " + kmpSearch(ticket, "refund"));
    }
    private static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] freq = new int[26];
        for (int i = 0; i < a.length(); i++) {
            freq[a.charAt(i) - 'a']++;
            freq[b.charAt(i) - 'a']--;
        }
        for (int f : freq) if (f != 0) return false;
        return true;
    }
    private static int kmpSearch(String text, String pattern) {
        int[] lps = new int[pattern.length()]; // longest proper prefix = suffix
        for (int i = 1, len = 0; i < pattern.length(); ) {
            if (pattern.charAt(i) == pattern.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];
            else lps[i++] = 0;
        }
        for (int i = 0, j = 0; i < text.length(); ) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++; j++;
                if (j == pattern.length()) return i - j;
            } else if (j > 0) j = lps[j - 1];
            else i++;
        }
        return -1;
    }

    // 3. HashMap & HashSet
    //    PNR lookup is average O(1). Two-sum uses a map of seen values;
    //    a set removes duplicate check-ins.  Expected:
    //   PNR X7K2PQ -> Saurabh Jaju, seat 14A
    //   Two fares summing to 9000: indices [1, 3] (3500 + 5500)
    //   Unique check-ins: [PNR1, PNR2, PNR3]
    static void demo03HashMapAndHashSet() {
        header(3, "HashMap & HashSet");
        Map<String, String> pnrToPassenger = new HashMap<>();
        pnrToPassenger.put("X7K2PQ", "Saurabh Jaju, seat 14A");
        pnrToPassenger.put("M9AB31", "Arati Rathi, seat 14B");
        System.out.println("PNR X7K2PQ -> " + pnrToPassenger.get("X7K2PQ"));
        int[] fares = {2000, 3500, 4000, 5500, 7000};
        int target = 9000;
        Map<Integer, Integer> seen = new HashMap<>(); // fare -> index
        int[] pair = {-1, -1};
        for (int i = 0; i < fares.length; i++) {
            Integer j = seen.get(target - fares[i]);
            if (j != null) { pair = new int[]{j, i}; break; }
            seen.put(fares[i], i);
        }
        System.out.println("Two fares summing to " + target + ": indices " + Arrays.toString(pair) + " (" + fares[pair[0]] + " + " + fares[pair[1]] + ")");
        Set<String> checkIns = new HashSet<>(List.of("PNR1", "PNR2", "PNR1", "PNR3", "PNR2"));
        List<String> unique = new ArrayList<>(checkIns);
        unique.sort(null); // sort only so output is deterministic
        System.out.println("Unique check-ins: " + unique);
    }

    // 4. Two pointers
    //    Sorted ticket prices: two pointers walking inward find a pair
    //    summing to the budget in O(n) instead of nested loops O(n^2).  Expected:
    //   Pair within budget 10000: 3000 + 7000
    //   Container with most water: 49
    static void demo04TwoPointers() {
        header(4, "Two pointers");
        int[] prices = {1500, 3000, 4500, 6000, 7000, 9000};
        int budget = 10000, lo = 0, hi = prices.length - 1;
        while (lo < hi && prices[lo] + prices[hi] != budget) {
            if (prices[lo] + prices[hi] < budget) lo++; else hi--;
        }
        System.out.println("Pair within budget " + budget + ": " + prices[lo] + " + " + prices[hi]);
        int[] heights = {1, 8, 6, 2, 5, 4, 8, 3, 7}; // tank walls
        int left = 0, right = heights.length - 1, best = 0;
        while (left < right) {
            best = Math.max(best, Math.min(heights[left], heights[right]) * (right - left));
            if (heights[left] < heights[right]) left++; else right--;
        }
        System.out.println("Container with most water: " + best);
    }

    // 5. Sliding window
    //    API errors per minute: fixed window finds the worst 5-minute
    //    spike; variable window finds the longest run of distinct
    //    error codes (no repeat) in one pass.  Expected:
    //   Max errors in any 5-minute window: 26
    //   Longest substring without repeat in 'abcabcbb': 3
    static void demo05SlidingWindow() {
        header(5, "Sliding window");
        int[] errorsPerMinute = {2, 5, 1, 8, 3, 9, 2, 4};
        int k = 5, window = 0, best = 0;
        for (int i = 0; i < errorsPerMinute.length; i++) {
            window += errorsPerMinute[i];
            if (i >= k) window -= errorsPerMinute[i - k];
            if (i >= k - 1) best = Math.max(best, window);
        }
        System.out.println("Max errors in any " + k + "-minute window: " + best);
        String s = "abcabcbb";
        Map<Character, Integer> lastSeen = new HashMap<>();
        int start = 0, longest = 0;
        for (int i = 0; i < s.length(); i++) {
            Integer prev = lastSeen.get(s.charAt(i));
            if (prev != null && prev >= start) start = prev + 1;
            lastSeen.put(s.charAt(i), i);
            longest = Math.max(longest, i - start + 1);
        }
        System.out.println("Longest substring without repeat in '" + s + "': " + longest);
    }

    // 6. Stack
    //    LIFO: validate nested brackets in a booking expression, and a
    //    monotonic stack finds the next warmer day for each day.  Expected:
    //   Brackets '(EK[364]{DXB})' valid? true
    //   Next warmer day offsets for [73,74,75,71,69,72,76,73]: [1, 1, 4, 2, 1, 1, 0, 0]
    static void demo06Stack() {
        header(6, "Stack");
        System.out.println("Brackets '(EK[364]{DXB})' valid? " + validBrackets("(EK[364]{DXB})"));
        int[] temps = {73, 74, 75, 71, 69, 72, 76, 73};
        int[] wait = new int[temps.length];
        Deque<Integer> stack = new ArrayDeque<>(); // indices, decreasing temps
        for (int i = 0; i < temps.length; i++) {
            while (!stack.isEmpty() && temps[stack.peek()] < temps[i]) {
                int idx = stack.pop();
                wait[idx] = i - idx;
            }
            stack.push(i);
        }
        System.out.println("Next warmer day offsets for " + Arrays.toString(temps) + ": " + Arrays.toString(wait));
    }
    private static boolean validBrackets(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        Map<Character, Character> closeToOpen = Map.of(')', '(', ']', '[', '}', '{');
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') stack.push(c);
            else if (closeToOpen.containsKey(c)) {
                if (stack.isEmpty() || stack.pop() != closeToOpen.get(c)) return false;
            }
        }
        return stack.isEmpty();
    }

    // 7. Queue & deque
    //    Check-in line is FIFO. A monotonic deque gives the sliding-
    //    window maximum (peak passengers per 3 gates) in O(n).  Expected:
    //   Check-in order served: Aarav Zoya Meera
    //   Sliding-window max (k=3) of [1,3,-1,-3,5,3,6,7]: [3, 3, 5, 5, 6, 7]
    static void demo07QueueAndDeque() {
        header(7, "Queue & deque");
        Queue<String> checkIn = new LinkedList<>(List.of("Aarav", "Zoya", "Meera"));
        StringBuilder served = new StringBuilder();
        while (!checkIn.isEmpty()) served.append(checkIn.poll()).append(' ');
        System.out.println("Check-in order served: " + served.toString().trim());
        int[] a = {1, 3, -1, -3, 5, 3, 6, 7};
        int k = 3;
        Deque<Integer> dq = new ArrayDeque<>(); // indices, decreasing values
        List<Integer> maxes = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
            while (!dq.isEmpty() && a[dq.peekLast()] < a[i]) dq.pollLast();
            dq.offerLast(i);
            if (i >= k - 1) maxes.add(a[dq.peekFirst()]);
        }
        System.out.println("Sliding-window max (k=" + k + ") of " + Arrays.toString(a) + ": " + maxes);
    }

    // 8. Linked list
    //    Train coaches linked by pointers: reversing is O(n) pointer
    //    flips; Floyd's tortoise/hare detects a loop in O(1) space.  Expected:
    //   Coaches reversed: [D, C, B, A]
    //   Loop in coach chain? true
    static class ListNode {
        String val; ListNode next;
        ListNode(String val) { this.val = val; }
    }
    static void demo08LinkedList() {
        header(8, "Linked list");
        ListNode head = chain("A", "B", "C", "D");
        System.out.println("Coaches reversed: " + toList(reverse(head)));
        ListNode looped = chain("A", "B", "C", "D");
        looped.next.next.next.next = looped.next; // D points back to B
        System.out.println("Loop in coach chain? " + hasCycle(looped));
    }
    private static ListNode chain(String... vals) {
        ListNode dummy = new ListNode(""), tail = dummy;
        for (String v : vals) { tail.next = new ListNode(v); tail = tail.next; }
        return dummy.next;
    }
    private static ListNode reverse(ListNode head) {
        ListNode prev = null;
        while (head != null) {
            ListNode next = head.next;
            head.next = prev;
            prev = head;
            head = next;
        }
        return prev;
    }
    private static boolean hasCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) return true;
        }
        return false;
    }
    private static List<String> toList(ListNode head) {
        List<String> out = new ArrayList<>();
        for (ListNode n = head; n != null; n = n.next) out.add(n.val);
        return out;
    }

    // 9. Binary search
    //    Halve the space each step: find a fare in a sorted list, then
    //    binary-search the ANSWER (minimum ship capacity for D days) -
    //    works on any monotonic yes/no predicate.  Expected:
    //   Fare 5500 found at index 3
    //   Min ship capacity to deliver [1,2,3,4,5,6,7,8,9,10] in 5 days: 15
    static void demo09BinarySearch() {
        header(9, "Binary search");
        int[] fares = {2000, 3500, 4000, 5500, 7000, 9000};
        int lo = 0, hi = fares.length - 1, idx = -1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2; // overflow-safe midpoint
            if (fares[mid] == 5500) { idx = mid; break; }
            else if (fares[mid] < 5500) lo = mid + 1;
            else hi = mid - 1;
        }
        System.out.println("Fare 5500 found at index " + idx);
        int[] weights = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int low = 10, high = 55; // max single parcel .. total weight
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (canShip(weights, mid, 5)) high = mid; else low = mid + 1;
        }
        System.out.println("Min ship capacity to deliver " + Arrays.toString(weights) + " in 5 days: " + low);
    }
    private static boolean canShip(int[] weights, int capacity, int days) {
        int used = 1, load = 0;
        for (int w : weights) {
            if (load + w > capacity) { used++; load = 0; }
            load += w;
        }
        return used <= days;
    }

    // 10. Sorting & searching trade-offs
    //     Merge sort: stable, O(n log n) always, O(n) extra space.
    //     Quick sort: in-place, fast on average, O(n^2) worst case.
    //     Departure board sorts by time, then name (stable tie-break).  Expected:
    //   Merge sort: [1200, 2500, 3400, 4800, 6100, 7900]
    //   Quick sort: [1200, 2500, 3400, 4800, 6100, 7900]
    //   Departure board: [06:10 EK501, 06:10 EK503, 07:45 EK505]
    static void demo10SortingTradeOffs() {
        header(10, "Sorting & searching trade-offs");
        int[] fares = {4800, 1200, 7900, 2500, 6100, 3400};
        int[] a = fares.clone(), b = fares.clone();
        mergeSort(a, 0, a.length - 1);
        quickSort(b, 0, b.length - 1);
        System.out.println("Merge sort: " + Arrays.toString(a));
        System.out.println("Quick sort: " + Arrays.toString(b));
        List<String> flights = new ArrayList<>(List.of("07:45 EK505", "06:10 EK503", "06:10 EK501"));
        flights.sort(Comparator.comparing((String f) -> f.substring(0, 5))
                .thenComparing(f -> f.substring(6)));
        System.out.println("Departure board: " + flights);
    }
    private static void mergeSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, lo, mid);
        mergeSort(a, mid + 1, hi);
        int[] tmp = Arrays.copyOfRange(a, lo, hi + 1);
        int i = 0, j = mid - lo + 1, k = lo;
        while (i <= mid - lo && j < tmp.length)
            a[k++] = tmp[i] <= tmp[j] ? tmp[i++] : tmp[j++]; // <= keeps it stable
        while (i <= mid - lo) a[k++] = tmp[i++];
        while (j < tmp.length) a[k++] = tmp[j++];
    }
    private static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) {
            if (a[j] < pivot) { int t = a[i]; a[i] = a[j]; a[j] = t; i++; }
        }
        int t = a[i]; a[i] = a[hi]; a[hi] = t;
        quickSort(a, lo, i - 1);
        quickSort(a, i + 1, hi);
    }

    // 11. Recursion & divide and conquer
    //     Org chart headcount: a manager's total = 1 + sum of reports.
    //     Base case first, or the recursion never stops. Subsets of
    //     add-ons (meal, bag, seat) are generated the same way.  Expected:
    //   Total headcount under CEO: 7
    //   Subsets of [meal, bag, seat]: 8 -> [[meal, bag, seat], [meal, bag], [meal, seat], [meal], [bag, seat], [bag], [seat], []]
    static void demo11RecursionDivideAndConquer() {
        header(11, "Recursion & divide and conquer");
        // CEO -> [EngLead -> [Dev1, Dev2], OpsLead -> [Agent1, Agent2]]
        Map<String, List<String>> org = Map.of(
                "CEO", List.of("EngLead", "OpsLead"), "EngLead", List.of("Dev1", "Dev2"), "OpsLead", List.of("Agent1", "Agent2"));
        System.out.println("Total headcount under CEO: " + headcount(org, "CEO"));
        List<List<String>> subsets = new ArrayList<>();
        subsets(List.of("meal", "bag", "seat"), 0, new ArrayList<>(), subsets);
        System.out.println("Subsets of [meal, bag, seat]: " + subsets.size() + " -> " + subsets);
    }
    private static int headcount(Map<String, List<String>> org, String person) {
        int total = 1; // self; leaf (no reports) is the base case
        for (String report : org.getOrDefault(person, List.of()))
            total += headcount(org, report);
        return total;
    }
    private static void subsets(List<String> items, int i, List<String> current, List<List<String>> out) {
        if (i == items.size()) { out.add(List.copyOf(current)); return; }
        current.add(items.get(i));
        subsets(items, i + 1, current, out);   // take it
        current.remove(current.size() - 1);
        subsets(items, i + 1, current, out);   // skip it
    }

    // 12. Backtracking
    //     Try, check constraints, undo, try next. N-Queens on a 4x4
    //     board (like seating passengers who must not clash), and all
    //     permutations of 3 boarding groups.  Expected:
    //   4-Queens solutions: 2, first queen columns per row: [1, 3, 0, 2]
    //   Permutations of [A, B, C]: [[A, B, C], [A, C, B], [B, A, C], [B, C, A], [C, A, B], [C, B, A]]
    static void demo12Backtracking() {
        header(12, "Backtracking");
        int[] queens = new int[4];
        int[] count = {0};
        int[][] first = {null};
        placeQueens(0, queens, count, first);
        System.out.println("4-Queens solutions: " + count[0] + ", first queen columns per row: " + Arrays.toString(first[0]));
        List<List<String>> perms = new ArrayList<>();
        permute(new ArrayList<>(List.of("A", "B", "C")), 0, perms);
        System.out.println("Permutations of [A, B, C]: " + perms);
    }
    private static void placeQueens(int row, int[] col, int[] count, int[][] first) {
        if (row == col.length) {
            count[0]++;
            if (first[0] == null) first[0] = col.clone();
            return;
        }
        for (int c = 0; c < col.length; c++) {
            boolean safe = true;
            for (int r = 0; r < row; r++) {
                if (col[r] == c || Math.abs(col[r] - c) == row - r) { safe = false; break; }
            }
            if (!safe) continue;              // prune: constraint broken
            col[row] = c;                     // try
            placeQueens(row + 1, col, count, first);
            // undo is implicit: next loop iteration overwrites col[row]
        }
    }
    private static void permute(List<String> a, int i, List<List<String>> out) {
        if (i == a.size()) { out.add(List.copyOf(a)); return; }
        for (int j = i; j < a.size(); j++) {
            java.util.Collections.swap(a, i, j);   // try
            permute(a, i + 1, out);
            java.util.Collections.swap(a, i, j);   // undo
        }
    }

    // 13. Trees & traversals
    //     Folder/company hierarchy. Preorder = copy order, inorder =
    //     sorted for a BST, postorder = delete children first,
    //     level-order = BFS by depth.  Expected:
    //   Preorder:  [4, 2, 1, 3, 6, 5, 7]
    //   Inorder:   [1, 2, 3, 4, 5, 6, 7]
    //   Postorder: [1, 3, 2, 5, 7, 6, 4]
    //   Level-order: [4, 2, 6, 1, 3, 5, 7]
    //   Lowest common ancestor of 1 and 3: 2
    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int val) { this.val = val; }
        TreeNode(int val, TreeNode l, TreeNode r) { this.val = val; left = l; right = r; }
    }
    static TreeNode sampleTree() {
        return new TreeNode(4, new TreeNode(2, new TreeNode(1), new TreeNode(3)), new TreeNode(6, new TreeNode(5), new TreeNode(7)));
    }
    static void demo13TreesAndTraversals() {
        header(13, "Trees & traversals");
        TreeNode root = sampleTree();
        List<Integer> pre = new ArrayList<>(), in = new ArrayList<>(), post = new ArrayList<>();
        traverse(root, pre, in, post);
        System.out.println("Preorder:  " + pre);
        System.out.println("Inorder:   " + in);
        System.out.println("Postorder: " + post);
        List<Integer> level = new ArrayList<>();
        Queue<TreeNode> q = new LinkedList<>(List.of(root));
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            level.add(n.val);
            if (n.left != null) q.offer(n.left);
            if (n.right != null) q.offer(n.right);
        }
        System.out.println("Level-order: " + level);
        System.out.println("Lowest common ancestor of 1 and 3: " + lca(root, 1, 3).val);
    }
    private static void traverse(TreeNode n, List<Integer> pre, List<Integer> in, List<Integer> post) {
        if (n == null) return;
        pre.add(n.val);
        traverse(n.left, pre, in, post);
        in.add(n.val);
        traverse(n.right, pre, in, post);
        post.add(n.val);
    }
    private static TreeNode lca(TreeNode n, int p, int q) {
        if (n == null || n.val == p || n.val == q) return n;
        TreeNode l = lca(n.left, p, q), r = lca(n.right, p, q);
        return (l != null && r != null) ? n : (l != null ? l : r);
    }

    // 14. Binary Search Tree & balanced trees
    //     Left < node < right, so search/insert are O(log n) when the
    //     tree stays balanced (AVL/Red-Black rotations guarantee that;
    //     a sorted insert into a plain BST degrades to a list, O(n)).  Expected:
    //   BST valid? true
    //   3rd smallest customer id: 3
    //   Search 5 in BST: found
    static void demo14BstAndBalancedTrees() {
        header(14, "Binary Search Tree & balanced trees");
        TreeNode root = null;
        for (int id : new int[]{4, 2, 6, 1, 3, 5, 7}) root = bstInsert(root, id);
        System.out.println("BST valid? " + isValidBst(root, Long.MIN_VALUE, Long.MAX_VALUE));
        List<Integer> sorted = new ArrayList<>();
        inorder(root, sorted);
        System.out.println("3rd smallest customer id: " + sorted.get(2));
        System.out.println("Search 5 in BST: " + (bstSearch(root, 5) ? "found" : "missing"));
    }
    private static TreeNode bstInsert(TreeNode n, int val) {
        if (n == null) return new TreeNode(val);
        if (val < n.val) n.left = bstInsert(n.left, val);
        else if (val > n.val) n.right = bstInsert(n.right, val);
        return n;
    }
    private static boolean bstSearch(TreeNode n, int val) {
        while (n != null) {
            if (val == n.val) return true;
            n = val < n.val ? n.left : n.right;
        }
        return false;
    }
    private static boolean isValidBst(TreeNode n, long min, long max) {
        if (n == null) return true;
        return n.val > min && n.val < max
                && isValidBst(n.left, min, n.val)
                && isValidBst(n.right, n.val, max);
    }
    private static void inorder(TreeNode n, List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    // 15. Heap / priority queue
    //     ER triage: most critical patient first, not first arrival.
    //     A min-heap of size K also finds the top-K frequent items in
    //     O(n log K) without sorting everything.  Expected:
    //   ER treatment order: [critical-HeartAttack(p1), serious-Fracture(p3), stable-Fever(p5)]
    //   Top 2 frequent destinations: [DXB, BOM]
    static void demo15HeapPriorityQueue() {
        header(15, "Heap / priority queue");
        record Patient(String name, int priority) {} // lower = more urgent
        PriorityQueue<Patient> er = new PriorityQueue<>(Comparator.comparingInt(Patient::priority));
        er.offer(new Patient("stable-Fever", 5));
        er.offer(new Patient("critical-HeartAttack", 1));
        er.offer(new Patient("serious-Fracture", 3));
        List<String> order = new ArrayList<>();
        while (!er.isEmpty()) {
            Patient p = er.poll();
            order.add(p.name() + "(p" + p.priority() + ")");
        }
        System.out.println("ER treatment order: " + order);
        Map<String, Integer> freq = new HashMap<>();
        for (String d : List.of("DXB", "BOM", "DXB", "DEL", "BOM", "DXB"))
            freq.merge(d, 1, Integer::sum);
        PriorityQueue<Map.Entry<String, Integer>> topK =
                new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            topK.offer(e);
            if (topK.size() > 2) topK.poll(); // evict smallest, keep top 2
        }
        List<String> top = new ArrayList<>();
        while (!topK.isEmpty()) top.add(0, topK.poll().getKey()); // ascending -> reverse
        System.out.println("Top 2 frequent destinations: " + top);
    }

    // 16. Trie
    //     Prefix tree for contact/airport search: typing 'Sa' walks two
    //     edges, then collects every name below - O(prefix + matches).  Expected:
    //   Autocomplete 'Sa': [Samir, Saurabh]
    //   Autocomplete 'Ar': [Arati, Arjun]
    //   Exact word 'Saurabh' in trie? true ; 'Sau' is a full word? false
    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean endOfWord;
    }
    static void demo16Trie() {
        header(16, "Trie");
        TrieNode root = new TrieNode();
        for (String name : List.of("Saurabh", "Samir", "Arati", "Arjun", "Zoya")) {
            TrieNode node = root;
            for (char c : name.toCharArray())
                node = node.children.computeIfAbsent(c, k -> new TrieNode());
            node.endOfWord = true;
        }
        System.out.println("Autocomplete 'Sa': " + autocomplete(root, "Sa"));
        System.out.println("Autocomplete 'Ar': " + autocomplete(root, "Ar"));
        System.out.println("Exact word 'Saurabh' in trie? " + trieContains(root, "Saurabh") + " ; 'Sau' is a full word? " + trieContains(root, "Sau"));
    }
    private static List<String> autocomplete(TrieNode root, String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) return List.of();
        }
        List<String> out = new ArrayList<>();
        collectWords(node, new StringBuilder(prefix), out);
        out.sort(null);
        return out;
    }
    private static void collectWords(TrieNode node, StringBuilder path, List<String> out) {
        if (node.endOfWord) out.add(path.toString());
        for (Map.Entry<Character, TrieNode> e : node.children.entrySet()) {
            path.append(e.getKey());
            collectWords(e.getValue(), path, out);
            path.deleteCharAt(path.length() - 1);
        }
    }
    private static boolean trieContains(TrieNode root, String word) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            node = node.children.get(c);
            if (node == null) return false;
        }
        return node.endOfWord;
    }

    // 17. Graphs BFS & DFS
    //     Metro map: BFS explores layer by layer = fewest stops.
    //     DFS dives down one route fully (cycle checks, islands).  Expected:
    //   BFS from Airport: [Airport, Deira, BurDubai, Marina, JLT]
    //   DFS from Airport: [Airport, Deira, Marina, JLT, BurDubai]
    //   Fewest stops Airport -> JLT: 2
    static void demo17GraphsBfsDfs() {
        header(17, "Graphs BFS & DFS");
        Map<String, List<String>> metro = Map.of(
                "Airport", List.of("Deira", "BurDubai"), "Deira", List.of("Airport", "Marina"), "BurDubai", List.of("Airport", "JLT"), "Marina", List.of("Deira", "JLT"), "JLT", List.of("Marina", "BurDubai"));
        // BFS with distance tracking.
        Map<String, Integer> dist = new HashMap<>(Map.of("Airport", 0));
        Queue<String> q = new LinkedList<>(List.of("Airport"));
        List<String> bfs = new ArrayList<>();
        while (!q.isEmpty()) {
            String cur = q.poll();
            bfs.add(cur);
            for (String next : metro.get(cur)) {
                if (!dist.containsKey(next)) {
                    dist.put(next, dist.get(cur) + 1);
                    q.offer(next);
                }
            }
        }
        System.out.println("BFS from Airport: " + bfs);
        List<String> dfs = new ArrayList<>();
        dfs(metro, "Airport", new HashSet<>(), dfs);
        System.out.println("DFS from Airport: " + dfs);
        System.out.println("Fewest stops Airport -> JLT: " + dist.get("JLT"));
    }
    private static void dfs(Map<String, List<String>> graph, String node, Set<String> visited, List<String> out) {
        if (!visited.add(node)) return;
        out.add(node);
        for (String next : graph.getOrDefault(node, List.of()))
            dfs(graph, next, visited, out);
    }

    // 18. Shortest paths: Dijkstra & Bellman-Ford
    //     Flight routes with travel times: Dijkstra (non-negative
    //     weights, heap) finds cheapest times from DXB. Bellman-Ford
    //     also handles negative edges (e.g. cashback) and detects
    //     negative cycles, at O(V*E).  Expected:
    //   Dijkstra from DXB: {BOM=3, DEL=4, DXB=0, HYD=5}
    //   Bellman-Ford from A (has a -2 edge): {A=0, B=4, C=5, D=3}
    static void demo18ShortestPaths() {
        header(18, "Shortest paths Dijkstra & Bellman-Ford");
        Map<String, List<Map.Entry<String, Integer>>> routes = Map.of(
                "DXB", List.of(Map.entry("BOM", 3), Map.entry("DEL", 5)), "BOM", List.of(Map.entry("HYD", 2), Map.entry("DEL", 1)), "DEL", List.of(Map.entry("HYD", 2)), "HYD", List.of());
        // DXB->BOM 3, then BOM->DEL 1 beats direct DXB->DEL 5; HYD = 3+2 via BOM.
        Map<String, Integer> dist = dijkstra(routes, "DXB");
        System.out.println("Dijkstra from DXB: " + sortedMap(dist));
        // Edges: A->B 4, A->C 5, B->C 1, B->D 2, C->D -2, D->B 1
        List<String[]> edges = List.of(
                new String[]{"A", "B", "4"}, new String[]{"A", "C", "5"}, new String[]{"B", "C", "1"}, new String[]{"B", "D", "2"}, new String[]{"C", "D", "-2"}, new String[]{"D", "B", "1"});
        System.out.println("Bellman-Ford from A (has a -2 edge): " + sortedMap(bellmanFord(edges, List.of("A", "B", "C", "D"), "A")));
    }
    private static Map<String, Integer> dijkstra(
            Map<String, List<Map.Entry<String, Integer>>> graph, String src) {
        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        dist.put(src, 0);
        pq.offer(Map.entry(src, 0));
        while (!pq.isEmpty()) {
            Map.Entry<String, Integer> cur = pq.poll();
            if (cur.getValue() > dist.getOrDefault(cur.getKey(), Integer.MAX_VALUE)) continue;
            for (Map.Entry<String, Integer> edge : graph.getOrDefault(cur.getKey(), List.of())) {
                int nd = cur.getValue() + edge.getValue();
                if (nd < dist.getOrDefault(edge.getKey(), Integer.MAX_VALUE)) {
                    dist.put(edge.getKey(), nd);
                    pq.offer(Map.entry(edge.getKey(), nd));
                }
            }
        }
        return dist;
    }
    private static Map<String, Integer> bellmanFord(
            List<String[]> edges, List<String> nodes, String src) {
        Map<String, Integer> dist = new HashMap<>();
        for (String n : nodes) dist.put(n, Integer.MAX_VALUE);
        dist.put(src, 0);
        for (int i = 0; i < nodes.size() - 1; i++) {
            boolean changed = false;
            for (String[] e : edges) {
                int du = dist.get(e[0]);
                if (du != Integer.MAX_VALUE && du + Integer.parseInt(e[2]) < dist.get(e[1])) {
                    dist.put(e[1], du + Integer.parseInt(e[2]));
                    changed = true;
                }
            }
            if (!changed) break;
        }
        // One more relaxation succeeding would mean a negative cycle.
        for (String[] e : edges) {
            if (dist.get(e[0]) != Integer.MAX_VALUE
                    && dist.get(e[0]) + Integer.parseInt(e[2]) < dist.get(e[1]))
                throw new IllegalStateException("Negative cycle detected");
        }
        return dist;
    }
    private static String sortedMap(Map<String, Integer> map) {
        List<String> keys = new ArrayList<>(map.keySet());
        keys.sort(null);
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(keys.get(i)).append('=').append(map.get(keys.get(i)));
        }
        return sb.append('}').toString();
    }

    // 19. Union-Find (DSU)
    //     Merging friend circles / linked accounts: union by size +
    //     path compression makes find/union almost O(1) amortised.  Expected:
    //   Same circle? Aarav-Zoya: true, Aarav-Meera: false
    //   Number of separate circles among 6 people: 3
    //   Redundant connection that closes a cycle: [2, 3]
    static class DSU {
        private final int[] parent, size;
        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        }
        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]); // path compression
            return parent[x];
        }
        /** @return false if already connected (edge would form a cycle) */
        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
            parent[rb] = ra;
            size[ra] += size[rb];
            return true;
        }
    }
    static void demo19UnionFind() {
        header(19, "Union-Find (DSU)");
        // 0=Aarav 1=Zoya 2=Kabir 3=Meera 4=Isha 5=Rohan
        DSU dsu = new DSU(6);
        dsu.union(0, 1); dsu.union(1, 2);   // circle {Aarav, Zoya, Kabir}
        dsu.union(3, 4);                    // circle {Meera, Isha}; Rohan alone
        System.out.println("Same circle? Aarav-Zoya: " + (dsu.find(0) == dsu.find(1)) + ", Aarav-Meera: " + (dsu.find(0) == dsu.find(3)));
        Set<Integer> roots = new HashSet<>();
        for (int i = 0; i < 6; i++) roots.add(dsu.find(i));
        System.out.println("Number of separate circles among 6 people: " + roots.size());
        DSU tree = new DSU(4);
        int[] redundant = null;
        for (int[] edge : new int[][]{{1, 2}, {1, 3}, {2, 3}}) {
            if (!tree.union(edge[0] - 1, edge[1] - 1)) redundant = edge;
        }
        System.out.println("Redundant connection that closes a cycle: " + Arrays.toString(redundant));
    }

    // 20. Dynamic programming & greedy
    //     Coin change at a cash counter: DP reuses subproblem answers.
    //     Greedy (biggest coin first) is only safe for some coin sets -
    //     with {1,3,4} and amount 6, greedy uses 3 coins, DP uses 2.
    //     0/1 knapsack: pack a bag for max value within weight limit.  Expected:
    //   Min coins for 6 with [1, 3, 4]: DP=2, greedy=3 (greedy fails here)
    //   Knapsack max value (capacity 4): 7
    //   Longest increasing subsequence of [10,9,2,5,3,7,101,18]: 4
    static void demo20DpAndGreedy() {
        header(20, "Dynamic programming & greedy");
        int[] coins = {1, 3, 4};
        int amount = 6;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int coin : coins)
                if (coin <= a) dp[a] = Math.min(dp[a], dp[a - coin] + 1);
        int greedy = 0, remaining = amount;
        for (int i = coins.length - 1; i >= 0; i--) {
            greedy += remaining / coins[i];
            remaining %= coins[i];
        }
        System.out.println("Min coins for " + amount + " with " + Arrays.toString(coins) + ": DP=" + dp[amount] + ", greedy=" + greedy + " (greedy fails here)");
        int[] weight = {1, 3, 4}, value = {3, 4, 6}; // camera, laptop, gifts
        int capacity = 4;
        int[] bag = new int[capacity + 1];
        for (int i = 0; i < weight.length; i++)
            for (int w = capacity; w >= weight[i]; w--) // backwards: each item once
                bag[w] = Math.max(bag[w], bag[w - weight[i]] + value[i]);
        System.out.println("Knapsack max value (capacity " + capacity + "): " + bag[capacity]);
        int[] seq = {10, 9, 2, 5, 3, 7, 101, 18};
        int[] lis = new int[seq.length];
        Arrays.fill(lis, 1);
        int best = 1;
        for (int i = 0; i < seq.length; i++)
            for (int j = 0; j < i; j++)
                if (seq[j] < seq[i]) lis[i] = Math.max(lis[i], lis[j] + 1);
        for (int v : lis) best = Math.max(best, v);
        System.out.println("Longest increasing subsequence of " + Arrays.toString(seq) + ": " + best);
    }
}
