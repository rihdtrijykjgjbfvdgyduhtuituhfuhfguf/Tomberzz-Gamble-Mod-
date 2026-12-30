package com.tomberzz.gamble;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Parses payment / sell / buy chat lines, recolours payment lines, decides which to hide. */
public final class ChatFormat {
    /** tax is -1 when the message does not contain one. rest is the text after a sent amount. */
    public record Payment(boolean received, String name, long amount, String amountText, String rest, long tax) {}

    private static final Pattern TAX = Pattern.compile("\\+\\s*\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z])");
    private static final String NUM = "(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])";
    private static final Pattern SELL = Pattern.compile("(?i)\\bsold\\b.*?\\$\\s?" + NUM);
    private static final Pattern SELL_FOR = Pattern.compile("(?i)\\bsold\\b.*?\\bfor\\b\\s*\\$?\\s?" + NUM);
    private static final Pattern CHATLINE = Pattern.compile("^\\W{0,3}(?:\\[[^\\]]{1,20}\\]\\s*)*[A-Za-z0-9_.]{1,16}\\s*[:\u00BB>]\\s");
    private static final Pattern SYSTEM_SOLD = Pattern.compile("(?i)^(?:you\\s+)?(?:have\\s+)?(?:successfully\\s+)?sold\\b.*");
    private static final Pattern BUY = Pattern.compile("(?i)^\\W{0,3}you\\s+bought\\s+(.+?)\\s+for\\s+\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])");

    private static Pattern recv, sent;
    private static String recvSrc, sentSrc;

    private ChatFormat() {}

    private static Pattern compile(String s) {
        try { return Pattern.compile(s); } catch (Exception e) { return null; }
    }

    public static String strip(String raw) { return raw.replaceAll("\u00A7.", "").trim(); }

    public static Payment parse(String clean) {
        Cfg c = Cfg.I;
        if (recvSrc == null || !recvSrc.equals(c.paidRegex)) { recvSrc = c.paidRegex; recv = compile(recvSrc); }
        if (sentSrc == null || !sentSrc.equals(c.sentRegex)) { sentSrc = c.sentRegex; sent = compile(sentSrc); }
        Payment p = tryParse(recv, clean, true);
        return p != null ? p : tryParse(sent, clean, false);
    }

    private static Payment tryParse(Pattern pat, String clean, boolean received) {
        if (pat == null) return null;
        Matcher m = pat.matcher(clean);
        if (!m.matches() || m.groupCount() < 3) return null;
        try {
            String unit = m.group(3) == null ? "" : m.group(3);
            long amount = Money.parse(m.group(2), unit);
            String rest = m.groupCount() >= 4 && m.group(4) != null ? m.group(4) : "";
            long tax = -1;
            Matcher t = TAX.matcher(rest);
            if (t.find()) tax = Money.parse(t.group(1), t.group(2) == null ? "" : t.group(2));
            return new Payment(received, m.group(1), amount, m.group(2) + unit.toUpperCase(), rest, tax);
        } catch (Exception e) { return null; }
    }

    /** True for lines like "Name: I sold my house" that a player typed, which must never count. */
    private static boolean playerChat(String clean) {
        Matcher cm = CHATLINE.matcher(clean);
        if (!cm.find()) return false;
        return !SYSTEM_SOLD.matcher(clean.substring(cm.end()).trim()).matches();
    }

    public static boolean mentionsSold(String clean) {
        return clean.toLowerCase(java.util.Locale.ROOT).contains("sold") && !playerChat(clean);
    }

    /** Amount of a "sold ... $X" (or "sold ... for X") line, or -1. */
    public static long parseSell(String clean) {
        if (playerChat(clean)) return -1;
        Matcher m = SELL.matcher(clean);
        if (!m.find()) { m = SELL_FOR.matcher(clean); if (!m.find()) return -1; }
        try { return Money.parse(m.group(1), m.group(2) == null ? "" : m.group(2)); } catch (Exception e) { return -1; }
    }

    /** Amount of a "You bought ... for $X" line, or -1. */
    public static long parseBuy(String clean) {
        Matcher m = BUY.matcher(clean);
        if (!m.find()) return -1;
        try { return Money.parse(m.group(2), m.group(3) == null ? "" : m.group(3)); } catch (Exception e) { return -1; }
    }

    public static boolean hidden(Payment p) {
        Cfg c = Cfg.I;
        if (!c.filterEnabled || p == null || p.amount() >= c.filterAmount) return false;
        return p.received() ? c.filterReceived : c.filterSent;
    }

    private static Style style(int argb, boolean bold) {
        return Style.EMPTY.withColor(argb & 0xFFFFFF).withBold(bold);
    }

    public static Component recolor(Payment p) {
        Cfg c = Cfg.I;
        MutableComponent out = Component.literal("");
        Style grey = style(0xFFCCCCCC, false);
        if (p.received()) {
            out.append(Component.literal(p.name()).withStyle(style(c.nameColor, c.nameBold)));
            out.append(Component.literal(" paid you ").withStyle(grey));
            out.append(Component.literal("$" + p.amountText()).withStyle(style(c.receivedColor, c.amountBold)));
        } else {
            out.append(Component.literal("You paid ").withStyle(grey));
            out.append(Component.literal(p.name()).withStyle(style(c.nameColor, c.nameBold)));
            out.append(Component.literal(" $" + p.amountText()).withStyle(style(c.sentColor, c.amountBold)));
            if (!p.rest().isBlank())
                out.append(Component.literal(p.rest()).withStyle(c.colorTax ? style(c.taxColor, false) : grey));
        }
        return out;
    }
}
