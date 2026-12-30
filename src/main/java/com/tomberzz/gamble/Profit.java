package com.tomberzz.gamble;

import java.time.LocalDate;

/** Profit of the day: payments, sells, buys and tax. */
public final class Profit {
    private static long sellMax, sellEnd;
    private static int ticks;

    private Profit() {}

    private static void add(long delta) {
        Cfg c = Cfg.I;
        if (c.profitPaused) return;
        c.profitValue += delta;
        Cfg.save();
    }

    public static void tick() {
        Cfg c = Cfg.I;
        if (++ticks % 100 == 0 && c.profitDaily) {
            String today = LocalDate.now().toString();
            if (!today.equals(c.profitDay)) { c.profitDay = today; c.profitValue = 0; Cfg.save(); }
        }
        if (sellEnd > 0 && System.currentTimeMillis() >= sellEnd) {
            long v = sellMax;
            sellMax = 0; sellEnd = 0;
            add(v);
            sellNotice(v);
        }
    }

    public static void onReceived(long amount) { add(amount); }

    /** tax < 0 means "not in the message": estimate it from the tax % setting. */
    public static void onSent(long amount, long tax) {
        Cfg c = Cfg.I;
        long t = tax >= 0 ? tax : (c.taxTrack ? Math.round(amount * c.taxPercent / 100.0) : 0);
        add(-(amount + (c.countTaxInProfit ? t : 0)));
        if (c.taxTrack && !c.profitPaused) { c.taxLost += t; Cfg.save(); }
    }

    public static void onSell(long amount) {
        Cfg c = Cfg.I;
        if (!c.sellCount) return;
        if (c.sellMode.equals("all")) { add(amount); sellNotice(amount); return; }
        sellMax = Math.max(sellMax, amount);
        sellEnd = System.currentTimeMillis() + 1500;
    }

    private static void sellNotice(long v) {
        if (Cfg.I.sellNotice && !Cfg.I.profitPaused) Fx.toast("Sold: +$" + Money.format(v) + " added to profit");
    }

    public static void onBuy(long amount) {
        if (Cfg.I.buyCount) add(-amount);
    }

    public static void togglePause() { Cfg.I.profitPaused = !Cfg.I.profitPaused; Cfg.save(); }
    public static void resetProfit() { Cfg.I.profitValue = 0; Cfg.I.profitDay = LocalDate.now().toString(); Cfg.save(); }
    public static void resetTax() { Cfg.I.taxLost = 0; Cfg.save(); }
}
