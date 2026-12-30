package com.tomberzz.gamble;

/** Streak: wins stack (+1, +2, ...). A loss ends a win streak and starts a losing streak at -1, which stacks too. */
public final class Streak {
    public static long changedAt;
    public static int lastDelta;

    private Streak() {}

    public static void win() {
        Cfg c = Cfg.I;
        c.streak = c.streak > 0 ? c.streak + 1 : 1;
        mark(1);
    }

    public static void loss() {
        Cfg c = Cfg.I;
        c.streak = c.streak < 0 ? c.streak - 1 : -1;
        mark(-1);
    }

    public static void reset() {
        Cfg.I.streak = 0;
        mark(0);
    }

    private static void mark(int delta) {
        changedAt = System.currentTimeMillis();
        lastDelta = delta;
        Cfg.save();
    }
}
