// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PaymentParser
{
    private static final String NUM = "\\d[\\d,]*(?:\\.\\d+)?";
    private static final String AMOUNT = "(\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))";
    private static final Pattern RECEIVED;
    private static final Pattern SENT;
    private static final Pattern TAX;
    private static final Pattern BARE_AMOUNT;
    
    private PaymentParser() {
    }
    
    public static Payment parse(final String rawMessage) {
        final String msg = rawMessage.strip();
        Matcher m = PaymentParser.RECEIVED.matcher(msg);
        if (m.matches()) {
            return new Payment(true, m.group(1), m.group(2), toNumber(m.group(3), m.group(4)), 0L, "");
        }
        m = PaymentParser.SENT.matcher(msg);
        if (m.matches()) {
            final String rest = m.group(5).strip();
            long tax = 0L;
            final Matcher t = PaymentParser.TAX.matcher(rest);
            if (t.find()) {
                tax = toNumber(t.group(1), t.group(2));
            }
            return new Payment(false, m.group(1), m.group(2), toNumber(m.group(3), m.group(4)), tax, rest);
        }
        return null;
    }
    
    public static long parseAmount(final String token) {
        final Matcher m = PaymentParser.BARE_AMOUNT.matcher(token.strip());
        if (!m.matches()) {
            return -1L;
        }
        return toNumber(m.group(1), m.group(2));
    }
    
    static long toNumber(final String number, final String suffix) {
        final String upperCase = suffix.toUpperCase();
        final long multiplier = switch (upperCase) {
            case "K" -> 1000L;
            case "M" -> 1000000L;
            case "B" -> 1000000000L;
            case "T" -> 1000000000000L;
            default -> 1L;
        };
        return new BigDecimal(number.replace(",", "")).multiply(BigDecimal.valueOf(multiplier)).longValue();
    }
    
    static {
        RECEIVED = Pattern.compile("^([.\\w]{1,32}) paid you (\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))\\s*$");
        SENT = Pattern.compile("^You paid ([.\\w]{1,32}) (\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))(.*)$");
        TAX = Pattern.compile("\\+\\s*\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z])");
        BARE_AMOUNT = Pattern.compile("^\\$?\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)$");
    }
    
    record Payment(boolean received, String name, String amountText, long amount, long tax, String rest) {}
}
