package bob.donutgamble;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Amount parsing and formatting with k, m, b, t suffixes. */
public final class Money {
    private Money() {}

    private static final Pattern LOOSE = Pattern.compile("^\\$?\\s*([\\d,]*\\.?\\d+)\\s*([kmbtKMBT]?)$");

    public static long mult(String unit) {
        if (unit == null) return 1L;
        switch (unit.toLowerCase(Locale.ROOT)) {
            case "k": return 1_000L;
            case "m": return 1_000_000L;
            case "b": return 1_000_000_000L;
            case "t": return 1_000_000_000_000L;
            default: return 1L;
        }
    }

    /** Parses a number string and unit suffix. Returns -1 when invalid. */
    public static long parse(String num, String unit) {
        try {
            double d = Double.parseDouble(num.replace(",", ""));
            return Math.round(d * mult(unit));
        } catch (Exception e) {
            return -1L;
        }
    }

    /** Parses things like "50m", "$1.5b", "1,000". Returns -1 when invalid. */
    public static long parseLoose(String s) {
        if (s == null) return -1L;
        Matcher m = LOOSE.matcher(s.trim());
        if (!m.matches()) return -1L;
        return parse(m.group(1), m.group(2));
    }

    private static String trim(double d) {
        String s = String.format(Locale.ROOT, "%.2f", d);
        if (s.indexOf('.') >= 0) {
            s = s.replaceAll("0+$", "");
            if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    public static String fmt(long v) {
        long a = Math.abs(v);
        String sign = v < 0 ? "-" : "";
        if (a >= 1_000_000_000_000L) return sign + trim(a / 1e12) + "t";
        if (a >= 1_000_000_000L) return sign + trim(a / 1e9) + "b";
        if (a >= 1_000_000L) return sign + trim(a / 1e6) + "m";
        if (a >= 1_000L) return sign + trim(a / 1e3) + "k";
        return sign + a;
    }

    public static String signed(long v) {
        return (v >= 0 ? "+" : "-") + "$" + fmt(Math.abs(v));
    }
}
