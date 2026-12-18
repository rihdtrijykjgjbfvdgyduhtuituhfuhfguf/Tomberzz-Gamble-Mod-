// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BuyTracker
{
    private static final Pattern BOUGHT;
    private static String lastText;
    private static long lastMs;
    static long lastBuy;
    
    private BuyTracker() {
    }
    
    static void onMessage(final String text) {
        if (!DonutPayConfig.get().buyCount) {
            return;
        }
        final String t = text.strip();
        final Matcher m = BuyTracker.BOUGHT.matcher(t);
        if (!m.find()) {
            return;
        }
        final long now = System.currentTimeMillis();
        if (t.equals(BuyTracker.lastText) && now - BuyTracker.lastMs < 400L) {
            return;
        }
        BuyTracker.lastText = t;
        BuyTracker.lastMs = now;
        final long amt = PaymentParser.toNumber(m.group(2).replace(",", ""), m.group(3));
        if (amt <= 0L) {
            return;
        }
        String item = m.group(1).strip();
        if (item.length() > 40) {
            item = item.substring(0, 40) + "...";
        }
        BuyTracker.lastBuy = amt;
        if (ProfitTracker.isTracking()) {
            ProfitTracker.add(-amt);
            Notices.push("Bought " + item + ": -$" + Money.format(amt) + " from profit", 16739179);
        }
        else {
            Notices.push("Bought " + item + " for $" + Money.format(amt) + " (profit counting is paused)", 11184810);
        }
    }
    
    static {
        BOUGHT = Pattern.compile("(?i)^\\W{0,3}you\\s+bought\\s+(.+?)\\s+for\\s+\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])");
        BuyTracker.lastText = "";
        BuyTracker.lastMs = 0L;
        BuyTracker.lastBuy = 0L;
    }
}
