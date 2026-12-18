package bob.donutgamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everything drawn on the HUD: earnings pill, auction panel, toasts, confetti and nukes. */
public final class Fx {
    private Fx() {}

    private static final Random RNG = new Random();

    private static final class P {
        float x, y, vx, vy, size, life;
        int color;
    }

    private static final List<P> confetti = new ArrayList<>();
    private static final List<P> embers = new ArrayList<>();
    private static long lastFrame = 0L;

    // Toast
    private static String toastText = "";
    private static long toastUntil = 0L;

    // Nuke
    private static int nukeTier = 0;
    private static long nukeStart = 0L;
    private static long nukeDuration = 0L;
    private static String nukeWho = "";
    private static long nukeAmount = 0L;

    private static final int[][] NUKE_COLORS = {
        { 0xFFFFA94D, 0xFFFFD43B },
        { 0xFFFF6B35, 0xFFFFA94D },
        { 0xFFFF3B3B, 0xFFFFE066 },
        { 0xFFC084FC, 0xFFFF6BD6 },
        { 0xFF67E8F9, 0xFFFFFFFF },
    };

    public static final long[] TIER_MIN = { 50_000_000L, 250_000_000L, 1_000_000_000L, 10_000_000_000L, 100_000_000_000L };

    /** 0 means below 50m (toast only), otherwise 1 to 5. */
    public static int tierFor(long amount) {
        int t = 0;
        for (int i = 0; i < TIER_MIN.length; i++) if (amount >= TIER_MIN[i]) t = i + 1;
        return t;
    }

    // ---------------------------------------------------------------- triggers

    public static void toast(String text) {
        toastText = text;
        toastUntil = System.currentTimeMillis() + 4000L;
    }

    public static void confetti() {
        for (int i = 0; i < 180; i++) {
            P p = new P();
            p.x = RNG.nextFloat() * 1000f;
            p.y = -RNG.nextFloat() * 120f;
            p.vx = (RNG.nextFloat() - 0.5f) * 60f;
            p.vy = 40f + RNG.nextFloat() * 90f;
            p.size = 2f + RNG.nextFloat() * 3f;
            p.life = 6f;
            p.color = 0xFF000000 | java.awt.Color.HSBtoRGB(RNG.nextFloat(), 0.8f, 1f) & 0xFFFFFF;
            confetti.add(p);
        }
    }

    public static void nuke(int tier, String who, long amount) {
        nukeTier = Math.max(1, Math.min(5, tier));
        nukeStart = System.currentTimeMillis();
        nukeDuration = 3500L + nukeTier * 1000L;
        nukeWho = who;
        nukeAmount = amount;
        embers.clear();
        int n = 40 + nukeTier * 45;
        int[] cols = NUKE_COLORS[nukeTier - 1];
        for (int i = 0; i < n; i++) {
            P p = new P();
            double a = RNG.nextDouble() * Math.PI * 2;
            float sp = 30f + RNG.nextFloat() * (120f + nukeTier * 30f);
            p.x = 0; p.y = 0;
            p.vx = (float) Math.cos(a) * sp;
            p.vy = (float) Math.sin(a) * sp - 30f;
            p.size = 1.5f + RNG.nextFloat() * 2.5f;
            p.life = 1.5f + RNG.nextFloat() * 2f;
            p.color = cols[RNG.nextInt(cols.length)];
            embers.add(p);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static int alpha(int argb, float mul) {
        int a = (int) (((argb >>> 24) & 255) * Math.max(0f, Math.min(1f, mul)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    private static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    private static void roundBox(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
    }

    private static void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy += 2) {
            int dx = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - dx, cy + dy, cx + dx, cy + dy + 2, color);
        }
    }

    private static void centered(GuiGraphicsExtractor g, Font f, String s, int cx, int y, int color) {
        g.text(f, s, cx - f.width(s) / 2, y, color, true);
    }

    // ---------------------------------------------------------------- sizes (also used by the layout editor)

    public static int[] pillSize(Font f) {
        String sample = pillText();
        return new int[] { f.width(sample) + 16, 16 };
    }

    public static int[] panelSize() {
        return new int[] { 170, 20 + panelLines().size() * 11 };
    }

    public static int[] toastSize() {
        return new int[] { 190, 24 };
    }

    private static String pillText() {
        if (Tracker.balance < 0) return "Today +$0";
        return "Today " + Money.signed(Tracker.earned());
    }

    // ---------------------------------------------------------------- main render entry

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.font == null) return;
        Font f = mc.font;
        Cfg c = Cfg.get();
        int W = g.guiWidth(), H = g.guiHeight();

        long nowNs = System.nanoTime();
        float dts = lastFrame == 0L ? 0.016f : Math.min(0.05f, (nowNs - lastFrame) / 1e9f);
        lastFrame = nowNs;

        if (Tracker.balance >= 0 && Tracker.pillVisible()) drawPill(g, f, c, W, H);
        if (AuctionState.active || AuctionState.resultShown) drawPanel(g, f, c, W, H);
        if (System.currentTimeMillis() < toastUntil) drawToast(g, f, c, W, H);
        drawConfetti(g, W, H, dts);
        drawNuke(g, f, W, H, dts);
        if (c.debug) drawDebug(g, f);
    }

    // ---------------------------------------------------------------- pill

    private static void drawPill(GuiGraphicsExtractor g, Font f, Cfg c, int W, int H) {
        int[] s = pillSize(f);
        long e = Tracker.earned();
        g.pose().pushMatrix();
        g.pose().translate(c.pillX * W, c.pillY * H);
        g.pose().scale(c.pillScale, c.pillScale);
        roundBox(g, 0, 0, s[0], s[1], alpha(c.pillBg, c.pillOpacity));
        String label = "Today ";
        String amt = Money.signed(e);
        g.text(f, label, 8, 4, c.pillText, true);
        g.text(f, amt, 8 + f.width(label), 4, e >= 0 ? c.positive : c.negative, true);
        g.pose().popMatrix();
    }

    // ---------------------------------------------------------------- auction panel

    private static List<String[]> panelLines() {
        Cfg c = Cfg.get();
        List<String[]> l = new ArrayList<>();
        String white = Integer.toString(0xFFFFFFFF);
        String grey = Integer.toString(0xFFB0B7C3);
        String accent = Integer.toString(c.panelAccent);
        if (AuctionState.active) {
            l.add(new String[] { "AUCTION", accent });
            l.add(new String[] { AuctionState.item + (AuctionState.count > 1 ? " x" + AuctionState.count : ""), white });
            l.add(new String[] { "Min bid: $" + Money.fmt(AuctionState.minBid), grey });
            double left = AuctionState.secondsLeft();
            int sec = (int) Math.ceil(left);
            String time = String.format("%d:%02d", sec / 60, sec % 60);
            boolean snipe = AuctionState.sniping();
            boolean flash = (System.currentTimeMillis() / 250L) % 2L == 0L;
            if (snipe) {
                l.add(new String[] { flash ? "SNIPE NOW!  " + time : "Time left: " + time, Integer.toString(c.snipeColor) });
            } else {
                l.add(new String[] { "Time left: " + time, white });
            }
            if (AuctionState.leader != null) {
                l.add(new String[] { "Leader: " + AuctionState.leader, Integer.toString(c.positive) });
                l.add(new String[] { "Bid: $" + Money.fmt(AuctionState.leaderAmount), white });
            } else {
                l.add(new String[] { "No bids yet", grey });
            }
            int shown = 0;
            for (Map.Entry<String, Long> e : AuctionState.ranking()) {
                if (shown >= 3) break;
                l.add(new String[] { (shown + 1) + ". " + e.getKey() + "  $" + Money.fmt(e.getValue()), grey });
                shown++;
            }
        } else {
            l.add(new String[] { "AUCTION ENDED", accent });
            l.add(new String[] { AuctionState.resultItem + (AuctionState.resultCount > 1 ? " x" + AuctionState.resultCount : ""), white });
            if (AuctionState.winner != null) {
                l.add(new String[] { "Winner: " + AuctionState.winner, Integer.toString(c.positive) });
                l.add(new String[] { "Paid: $" + Money.fmt(AuctionState.winAmount), white });
            } else {
                l.add(new String[] { "No winner", grey });
            }
            if (!AuctionState.refunds.isEmpty()) {
                l.add(new String[] { "Refunds:", accent });
                int n = 0;
                for (String[] r : AuctionState.refunds) {
                    if (n++ >= 6) { l.add(new String[] { "...", grey }); break; }
                    l.add(new String[] { r[0] + "  $" + r[1], grey });
                }
            }
        }
        return l;
    }

    private static void drawPanel(GuiGraphicsExtractor g, Font f, Cfg c, int W, int H) {
        List<String[]> lines = panelLines();
        int[] s = { 170, 20 + lines.size() * 11 };
        boolean snipe = AuctionState.sniping();
        boolean flash = (System.currentTimeMillis() / 250L) % 2L == 0L;
        g.pose().pushMatrix();
        g.pose().translate(c.panelX * W, c.panelY * H);
        g.pose().scale(c.panelScale, c.panelScale);
        int border = snipe && flash ? c.snipeColor : c.panelAccent;
        roundBox(g, 0, 0, s[0], s[1], alpha(snipe && flash ? 0xFF3A0F0F : c.panelBg, c.panelOpacity));
        box(g, 0, 2, 2, s[1] - 4, border);
        int y = 8;
        for (String[] ln : lines) {
            g.text(f, ln[0], 9, y, Integer.parseInt(ln[1]), true);
            y += 11;
        }
        g.pose().popMatrix();
    }

    // ---------------------------------------------------------------- toast

    private static void drawToast(GuiGraphicsExtractor g, Font f, Cfg c, int W, int H) {
        int w = Math.max(190, f.width(toastText) + 20);
        long left = toastUntil - System.currentTimeMillis();
        float fade = Math.min(1f, left / 500f);
        g.pose().pushMatrix();
        g.pose().translate(c.toastX * W, c.toastY * H);
        g.pose().scale(c.toastScale, c.toastScale);
        roundBox(g, 0, 0, w, 24, alpha(c.panelBg, c.panelOpacity * fade));
        box(g, 0, 2, 2, 20, alpha(c.panelAccent, fade));
        g.text(f, toastText, 10, 8, alpha(0xFFFFFFFF, fade), true);
        g.pose().popMatrix();
    }

    // ---------------------------------------------------------------- confetti

    private static void drawConfetti(GuiGraphicsExtractor g, int W, int H, float dt) {
        if (confetti.isEmpty()) return;
        for (int i = confetti.size() - 1; i >= 0; i--) {
            P p = confetti.get(i);
            p.vy += 60f * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0f || p.y > H + 10) { confetti.remove(i); continue; }
            int px = (int) (p.x % Math.max(1, W));
            if (px < 0) px += W;
            int s = Math.max(1, Math.round(p.size));
            g.fill(px, (int) p.y, px + s, (int) p.y + s, p.color);
        }
    }

    // ---------------------------------------------------------------- nukes

    private static void drawNuke(GuiGraphicsExtractor g, Font f, int W, int H, float dt) {
        if (nukeTier <= 0) return;
        long el = System.currentTimeMillis() - nukeStart;
        if (el >= nukeDuration) { nukeTier = 0; embers.clear(); return; }
        float t = el / (float) nukeDuration;
        int tier = nukeTier;
        int[] cols = NUKE_COLORS[tier - 1];
        int cx = W / 2, cy = (int) (H * 0.58f);

        // screen shake in the first part
        float shake = t < 0.45f ? (1f - t / 0.45f) * (1.5f + tier * 1.2f) : 0f;
        g.pose().pushMatrix();
        g.pose().translate((RNG.nextFloat() - 0.5f) * shake, (RNG.nextFloat() - 0.5f) * shake);

        // white flash
        if (t < 0.18f) {
            float a = (1f - t / 0.18f) * (0.55f + tier * 0.08f);
            g.fill(0, 0, W, H, alpha(0xFFFFFFFF, a));
        }
        // tint that fades out
        g.fill(0, 0, W, H, alpha(cols[0], 0.18f * (1f - t)));

        // shockwave rings
        float maxR = Math.max(W, H) * (0.45f + tier * 0.12f);
        for (int ring = 0; ring < Math.min(tier, 3) + 1; ring++) {
            float rt = t * 1.6f - ring * 0.12f;
            if (rt <= 0f || rt >= 1f) continue;
            int r = (int) (rt * maxR);
            float ra = 1f - rt;
            int steps = Math.max(24, r / 2);
            for (int i = 0; i < steps; i++) {
                double a = i * Math.PI * 2 / steps;
                int x = cx + (int) (Math.cos(a) * r);
                int y = cy + (int) (Math.sin(a) * r * 0.45);
                g.fill(x, y, x + 3, y + 3, alpha(cols[1], ra));
            }
        }

        // mushroom: stem and cap grow, then fade
        float grow = Math.min(1f, t / 0.5f);
        float fade = t < 0.7f ? 1f : 1f - (t - 0.7f) / 0.3f;
        int stemW = 8 + tier * 5;
        int stemH = (int) (grow * (40 + tier * 22));
        box(g, cx - stemW / 2, cy - stemH, stemW, stemH, alpha(cols[0], 0.9f * fade));
        int capR = (int) (grow * (18 + tier * 12));
        circle(g, cx, cy - stemH, capR, alpha(cols[0], 0.95f * fade));
        circle(g, cx, cy - stemH - capR / 4, (int) (capR * 0.7f), alpha(cols[1], 0.9f * fade));
        circle(g, cx, cy - stemH - capR / 3, (int) (capR * 0.35f), alpha(0xFFFFFFFF, 0.8f * fade));

        // embers
        for (int i = embers.size() - 1; i >= 0; i--) {
            P p = embers.get(i);
            p.vy += 40f * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0f) { embers.remove(i); continue; }
            int s = Math.max(1, Math.round(p.size));
            g.fill(cx + (int) p.x, cy + (int) p.y, cx + (int) p.x + s, cy + (int) p.y + s, alpha(p.color, Math.min(1f, p.life)));
        }
        g.pose().popMatrix();

        // text
        float ta = t < 0.1f ? t / 0.1f : (t > 0.85f ? (1f - t) / 0.15f : 1f);
        float ts = 1.6f + tier * 0.35f;
        g.pose().pushMatrix();
        g.pose().translate(cx, H * 0.2f);
        g.pose().scale(ts, ts);
        String title = "TIER " + tier + " NUKE";
        g.text(f, title, -f.width(title) / 2, 0, alpha(cols[1], ta), true);
        g.pose().popMatrix();
        String sub = nukeWho + " donated $" + Money.fmt(nukeAmount);
        g.pose().pushMatrix();
        g.pose().translate(cx, H * 0.2f + 14 + ts * 9);
        g.pose().scale(1.4f, 1.4f);
        g.text(f, sub, -f.width(sub) / 2, 0, alpha(0xFFFFFFFF, ta), true);
        g.pose().popMatrix();
    }

    // ---------------------------------------------------------------- debug

    private static void drawDebug(GuiGraphicsExtractor g, Font f) {
        Minecraft mc = Minecraft.getInstance();
        Cfg c = Cfg.get();
        int y = 30;
        String[] head = {
            "[DG debug] donutsmp=" + Tracker.onDonutSmp(mc),
            "balance=" + Tracker.balance + " dayStart=" + c.dayStart + " earned=" + Tracker.earned(),
            "auction active=" + AuctionState.active + " leader=" + AuctionState.leader,
            "sidebar lines:"
        };
        for (String s : head) { g.text(f, s, 4, y, 0xFFFFFF55, true); y += 10; }
        for (String s : Tracker.sidebarLines) { g.text(f, s, 8, y, 0xFFDDDDDD, true); y += 10; }
    }
}
