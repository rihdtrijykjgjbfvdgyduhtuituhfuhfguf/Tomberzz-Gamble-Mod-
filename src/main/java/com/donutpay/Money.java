// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.math.BigDecimal;
import java.util.Locale;

public final class Money
{
    private Money() {
    }
    
    public static String format(final long value) {
        final long a = Math.abs(value);
        if (a >= 1000000000000L) {
            return trim(a / 1.0E12);
        }
        if (a >= 1000000000L) {
            return trim(a / 1.0E9);
        }
        if (a >= 1000000L) {
            return trim(a / 1000000.0);
        }
        if (a >= 1000L) {
            return trim(a / 1000.0);
        }
        return Long.toString(a);
    }
    
    public static String signed(final long value) {
        final String sign = (value > 0L) ? "+" : ((value < 0L) ? "-" : "");
        return sign + "$" + format(value);
    }
    
    private static String trim(final double x) {
        String s = String.format(Locale.ROOT, "%.2f", x);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s;
    }
    
    public static String command(final long v) {
        if (v % 1000000000L == 0L) {
            return "" + v / 1000000000L;
        }
        if (v % 1000000L == 0L) {
            return "" + v / 1000000L;
        }
        if (v % 1000L == 0L) {
            return "" + v / 1000L;
        }
        return Long.toString(v);
    }
    
    static double unitMult(final String unit) {
        final String s = (unit == null) ? "M" : unit;
        return switch (s) {
            case "K" -> 1000.0;
            case "B" -> 1.0E9;
            case "T" -> 1.0E12;
            default -> 1000000.0;
        };
    }
    
    static String[] splitAmount(final long v) {
        final String unit = (v >= 1000000000000L) ? "T" : ((v >= 1000000000L) ? "B" : ((v >= 1000000L) ? "M" : ((v > 0L) ? "K" : "M")));
        final BigDecimal d = BigDecimal.valueOf(v).divide(BigDecimal.valueOf((long)unitMult(unit)));
        final String n = d.stripTrailingZeros().toPlainString();
        return new String[] { n, unit };
    }
}
