package com.tomberzz.gamble;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parsing and formatting of K/M/B/T money amounts. */
public final class Money {
    private static final Pattern LOOSE = Pattern.compile("^\\$?\\s*([\\d,]*\\.?\\d+)\\s*([kmbtKMBT]?)$");
    private Money() {}

    public static long unit(String u) {
        return switch (u.toLowerCase(Locale.ROOT)) {
            case "k" -> 1_000L;
            case "m" -> 1_000_000L;
            case "b" -> 1_000_000_000L;
            case "t" -> 1_000_000_000_000L;
            default -> 1L;
        };
    }

    public static long parse(String num, String unit) {
        double d = Double.parseDouble(num.replace(",", ""));
        return Math.round(d * unit(unit));
    }

    /** Returns -1 when the text is not a money amount. */
    public static long parseLoose(String s) {
        Matcher m = LOOSE.matcher(s.trim());
        if (!m.matches()) return -1;
        try { return parse(m.group(1), m.group(2)); } catch (NumberFormatException e) { return -1; }
    }

    public static String format(long v) {
        long a = Math.abs(v);
        String[] u = {"", "K", "M", "B", "T"};
        double d = a;
        int i = 0;
        while (d >= 1000 && i < u.length - 1) { d /= 1000; i++; }
        if (i == 0) return Long.toString(a);
        String s = String.format(Locale.ROOT, "%.2f", d);
        if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s + u[i];
    }

    public static String signed(long v) { return (v >= 0 ? "+$" : "-$") + format(v); }
}
