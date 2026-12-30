package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tracks one live auction driven by "X paid you $Y" messages. */
public final class AuctionState {
    public static boolean active;
    public static String item = "";
    public static int count = 1;
    public static long minBid;
    public static boolean addUp, antiSnipe;
    public static int extendSeconds;
    public static long endAt, totalMs, startedAt;
    public static String leader = "";
    public static long leaderAmount;
    public static boolean sniping;
    public static long snipeFlashUntil;

    /** Everything each player has paid so far (used for add-up bidding and refunds). */
    public static final Map<String, Long> paid = new HashMap<>();
    /** What each player is currently bidding (their total when bids add up). */
    public static final Map<String, Long> bids = new HashMap<>();
    public static long leaderChangedAt;

    // result card
    public static boolean resultShown;
    public static long resultUntil, resultStart;
    public static String resultItem = "", winner = "";
    public static int resultCount;
    public static long winAmount;
    public static final List<String[]> refunds = new ArrayList<>();

    private AuctionState() {}

    public static void start(String itemName, int c, long min, int seconds, boolean add, boolean anti, int extend) {
        paid.clear();
        bids.clear();
        refunds.clear();
        resultShown = false;
        active = true;
        item = itemName;
        count = Math.max(1, c);
        minBid = Math.max(0, min);
        addUp = add;
        antiSnipe = anti;
        extendSeconds = Math.max(1, extend);
        totalMs = Math.max(5, seconds) * 1000L;
        startedAt = System.currentTimeMillis();
        endAt = startedAt + totalMs;
        leader = "";
        leaderAmount = 0;
        sniping = false;
    }

    public static int secondsLeft() { return (int) Math.max(0, (endAt - System.currentTimeMillis() + 999) / 1000); }
    public static float progress() { return Ui.clamp((endAt - System.currentTimeMillis()) / (float) totalMs, 0, 1); }

    public static void onPayment(String name, long amount) {
        if (!active) return;
        long total = paid.merge(name, amount, Long::sum);
        long value = addUp ? total : amount;
        bids.merge(name, value, Math::max);
        if (value >= minBid && value > leaderAmount) {
            if (!name.equals(leader)) leaderChangedAt = System.currentTimeMillis();
            leader = name;
            leaderAmount = value;
            if (antiSnipe && secondsLeft() <= extendSeconds) {
                endAt = System.currentTimeMillis() + extendSeconds * 1000L;
                totalMs = Math.max(totalMs, extendSeconds * 1000L);
                sniping = true;
                snipeFlashUntil = System.currentTimeMillis() + 1200;
            }
        }
    }

    public static void tick() {
        if (active && System.currentTimeMillis() >= endAt) finish();
    }

    public static void stop() { active = false; resultShown = false; }

    public static void finish() {
        active = false;
        resultItem = item;
        resultCount = count;
        winner = leader;
        winAmount = leaderAmount;
        refunds.clear();
        paid.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    if (leader.isEmpty() || !e.getKey().equals(leader)) {
                        refunds.add(new String[]{e.getKey(), Money.format(e.getValue())});
                    } else if (addUp && e.getValue() > leaderAmount) {
                        refunds.add(new String[]{e.getKey(), Money.format(e.getValue() - leaderAmount)});
                    }
                });
        resultShown = true;
        resultStart = System.currentTimeMillis();
        resultUntil = resultStart + 15_000;
        if (!leader.isEmpty()) Fx.confetti(180, true);
    }
}
