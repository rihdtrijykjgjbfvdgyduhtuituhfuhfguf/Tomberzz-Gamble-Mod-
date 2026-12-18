package bob.donutgamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Auction logic. Bids are "Name paid you $amount" chat lines. */
public final class AuctionState {
    private AuctionState() {}

    public static boolean active = false;
    public static String item = "";
    public static int count = 1;
    public static long minBid = 0L;
    public static boolean addUp = true;
    public static boolean antiSnipe = true;
    public static int extendSeconds = 10;
    public static long endAt = 0L;

    /** Everything each player paid during this auction. */
    public static final Map<String, Long> paid = new HashMap<>();
    /** Each player's counted bid (sum when adding up, biggest single payment otherwise). */
    public static final Map<String, Long> value = new HashMap<>();
    public static String leader = null;
    public static long leaderAmount = 0L;
    public static boolean snipedLast = false;

    // Result shown after an auction ends
    public static boolean resultShown = false;
    public static long resultUntil = 0L;
    public static String winner = null;
    public static long winAmount = 0L;
    public static String resultItem = "";
    public static int resultCount = 1;
    public static final List<String[]> refunds = new ArrayList<>();

    public static void start(String itemName, int cnt, long min, int seconds, boolean add, boolean anti, int extend) {
        active = true;
        item = itemName;
        count = Math.max(1, cnt);
        minBid = Math.max(0L, min);
        addUp = add;
        antiSnipe = anti;
        extendSeconds = Math.max(1, extend);
        endAt = System.currentTimeMillis() + Math.max(5, seconds) * 1000L;
        paid.clear();
        value.clear();
        leader = null;
        leaderAmount = 0L;
        resultShown = false;
        refunds.clear();
        winner = null;
    }

    public static double secondsLeft() {
        return Math.max(0.0, (endAt - System.currentTimeMillis()) / 1000.0);
    }

    public static boolean sniping() {
        return active && secondsLeft() <= 10.0;
    }

    /** Returns true when the payment counted as a bid on a running auction. */
    public static boolean onPayment(String name, long amount) {
        if (!active || amount <= 0) return false;
        long totalPaid = paid.merge(name, amount, Long::sum);
        long v = addUp ? totalPaid : Math.max(value.getOrDefault(name, 0L), amount);
        value.put(name, v);
        if (v >= minBid && v > leaderAmount && !name.equals(leader)) {
            leader = name;
            leaderAmount = v;
            if (antiSnipe && secondsLeft() <= 10.0) {
                endAt = Math.max(endAt, System.currentTimeMillis() + extendSeconds * 1000L);
            }
        } else if (name.equals(leader)) {
            leaderAmount = v;
        }
        return true;
    }

    public static void tick() {
        if (active && System.currentTimeMillis() >= endAt) finish();
        if (resultShown && System.currentTimeMillis() > resultUntil) resultShown = false;
    }

    public static void stop() {
        if (active) finish();
    }

    private static void finish() {
        active = false;
        resultItem = item;
        resultCount = count;
        winner = leader;
        winAmount = leaderAmount;
        refunds.clear();
        for (Map.Entry<String, Long> e : paid.entrySet()) {
            long back = e.getValue();
            if (e.getKey().equals(winner)) back -= winAmount;
            if (back > 0) refunds.add(new String[] { e.getKey(), Money.fmt(back) });
        }
        refunds.sort((a, b) -> a[0].compareToIgnoreCase(b[0]));
        resultShown = true;
        resultUntil = System.currentTimeMillis() + 20_000L;
        if (winner != null) Fx.confetti();
    }

    /** Bids sorted high to low, only the ones that reach the minimum. */
    public static List<Map.Entry<String, Long>> ranking() {
        List<Map.Entry<String, Long>> list = new ArrayList<>(value.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        return list;
    }
}
