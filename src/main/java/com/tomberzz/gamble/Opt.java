package com.tomberzz.gamble;

import java.lang.reflect.Field;

/** One row in the settings screen, bound to a public field of {@link Cfg} by name. */
public final class Opt {
    public enum Kind { HEADER, TOGGLE, STEP, CYCLE, COLOR, TEXT, AMOUNT, BUTTON }

    public final Kind kind;
    public final String label;
    public double min, max, step = 1, mult = 1;
    public String fmt = "%.1f";
    public String[] values, names;
    public Runnable action, onChange;
    private Field f;

    private Opt(Kind k, String label, String field) {
        this.kind = k;
        this.label = label;
        if (field != null) {
            try { f = Cfg.class.getField(field); }
            catch (Exception e) { System.err.println("[Tomberzz's Gamble Mod] unknown option field: " + field); }
        }
    }

    public static Opt header(String label) { return new Opt(Kind.HEADER, label, null); }
    public static Opt toggle(String label, String field) { return new Opt(Kind.TOGGLE, label, field); }
    public static Opt color(String label, String field) { return new Opt(Kind.COLOR, label, field); }
    public static Opt text(String label, String field) { return new Opt(Kind.TEXT, label, field); }
    public static Opt amount(String label, String field) { return new Opt(Kind.AMOUNT, label, field); }

    public static Opt button(String label, Runnable action) {
        Opt o = new Opt(Kind.BUTTON, label, null);
        o.action = action;
        return o;
    }

    public static Opt step(String label, String field, double min, double max, double step, String fmt, double mult) {
        Opt o = new Opt(Kind.STEP, label, field);
        o.min = min; o.max = max; o.step = step; o.fmt = fmt; o.mult = mult;
        return o;
    }

    public static Opt step(String label, String field, double min, double max, double step, String fmt) {
        return step(label, field, min, max, step, fmt, 1);
    }

    public static Opt cycle(String label, String field, String[] values, String[] names) {
        Opt o = new Opt(Kind.CYCLE, label, field);
        o.values = values;
        o.names = names == null ? values : names;
        return o;
    }

    public Opt then(Runnable r) { onChange = r; return this; }
    public void changed() { if (onChange != null) onChange.run(); }

    public boolean ok() { return f != null; }

    private Object raw() { try { return f.get(Cfg.I); } catch (Exception e) { return null; } }
    private void put(Object o) { try { f.set(Cfg.I, o); } catch (Exception ignored) { } }

    public boolean b() { return ok() && raw() instanceof Boolean x && x; }
    public void setB(boolean v) { if (ok()) put(v); }
    public void flip() { setB(!b()); }

    public double d() { return ok() && raw() instanceof Number n ? n.doubleValue() : 0; }

    public void setD(double v) {
        if (!ok()) return;
        v = Math.max(min, Math.min(max, Math.round(v / step) * step));
        Class<?> t = f.getType();
        if (t == int.class) put((int) Math.round(v));
        else if (t == long.class) put(Math.round(v));
        else if (t == float.class) put((float) v);
        else put(v);
    }

    public void nudge(int dir) { setD(d() + dir * step); }

    public String valueText() { return String.format(fmt, d() * mult); }

    public String s() { return ok() && raw() != null ? raw().toString() : ""; }
    public void setS(String v) { if (ok()) put(v); }

    public int color() { return ok() && raw() instanceof Integer i ? i : 0xFFFFFFFF; }
    public void setColor(int c) { if (ok()) put(c); }

    public long amount() { return ok() && raw() instanceof Number n ? n.longValue() : 0; }
    public void setAmount(long v) { if (ok()) put(v); }

    public int cycleIndex() {
        String cur = s();
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) return i;
        return 0;
    }

    public void cycle(int dir) {
        int n = values.length;
        setS(values[((cycleIndex() + dir) % n + n) % n]);
    }

    public String cycleName() { return names[cycleIndex()]; }

    /** Restore this option's default value. */
    public void reset() {
        if (!ok()) return;
        try { f.set(Cfg.I, f.get(new Cfg())); } catch (Exception ignored) { }
    }
}
