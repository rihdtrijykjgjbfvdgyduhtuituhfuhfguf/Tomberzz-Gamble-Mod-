// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.List;
import java.util.regex.Pattern;

final class SellTracker
{
    private static final Pattern SOLD;
    private static long windowEnd;
    private static long closeAt;
    private static final List<Long> LINES;
    static long lastSell;
    
    private SellTracker() {
    }
    
    static void onCommand(final String lower) {
        if (!DonutPayConfig.get().sellCount) {
            return;
        }
        if (lower.equals("sell") || lower.startsWith("sell ")) {
            SellTracker.LINES.clear();
            SellTracker.windowEnd = System.currentTimeMillis() + 3500L;
            SellTracker.closeAt = SellTracker.windowEnd;
        }
    }
    
    static void onMessage(final String text) {
        final DonutPayConfig c = DonutPayConfig.get();
        if (!c.sellCount) {
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean inWindow = now < SellTracker.windowEnd;
        final String t = text.strip();
        long amt = -1L;
        boolean viaSold = false;
        final Matcher m = SellTracker.SOLD.matcher(t);
        if (m.find()) {
            amt = PaymentParser.toNumber(m.group(1).replace(",", ""), m.group(2));
            viaSold = true;
        }
        else if (inWindow) {
            final String b = t.startsWith("+") ? t.substring(1).strip() : t;
            amt = PaymentParser.parseAmount(b);
        }
        if (amt <= 0L) {
            return;
        }
        if (!inWindow) {
            if (viaSold && c.sellAnyTime) {
                commit(amt);
            }
            return;
        }
        SellTracker.LINES.add(amt);
        SellTracker.closeAt = Math.max(SellTracker.closeAt, now + 1200L);
        SellTracker.windowEnd = Math.max(SellTracker.windowEnd, now + 800L);
    }
    
    static void tick() {
        if (SellTracker.LINES.isEmpty()) {
            return;
        }
        if (System.currentTimeMillis() < SellTracker.closeAt) {
            return;
        }
        final DonutPayConfig c = DonutPayConfig.get();
        long v = 0L;
        final String sellMode = c.sellMode;
        switch (sellMode) {
            case "last": {
                v = SellTracker.LINES.get(SellTracker.LINES.size() - 1);
                break;
            }
            case "sum": {
                for (final long l : SellTracker.LINES) {
                    v += l;
                }
                break;
            }
            default: {
                for (final long l : SellTracker.LINES) {
                    v = Math.max(v, l);
                }
                break;
            }
        }
        SellTracker.LINES.clear();
        commit(v);
    }
    
    private static void commit(final long v) {
        if (v <= 0L) {
            return;
        }
        SellTracker.lastSell = v;
        if (ProfitTracker.isTracking()) {
            ProfitTracker.add(v);
            Notices.push("Sell +$" + Money.format(v) + " added to profit", 8191802);
        }
        else {
            Notices.push("Sell $" + Money.format(v) + " (profit counting is paused)", 11184810);
        }
    }
    
    static {
        SOLD = Pattern.compile("(?i)\\bsold\\b.*?\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])");
        SellTracker.windowEnd = 0L;
        SellTracker.closeAt = 0L;
        LINES = new ArrayList<Long>();
        SellTracker.lastSell = 0L;
    }
}
