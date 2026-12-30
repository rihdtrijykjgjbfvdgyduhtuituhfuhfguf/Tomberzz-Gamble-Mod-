package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Screen effects that go with the payment popup. */
public final class PopupFx {
    private static final Random R = new Random();

    private static final class P {
        float x, y, vx, vy, life, max, size, grav;
        int color, kind; // 0 = rect, 1 = '$', 2 = spark with trail
        float[] tx = new float[4], ty = new float[4];
    }

    private static final class Bolt { int[] xs, ys; long start; }

    private static final List<P> ps = new ArrayList<>();
    private static final List<Bolt> bolts = new ArrayList<>();
    private static final List<long[]> rings = new ArrayList<>();
    private static final List<Long> bursts = new ArrayList<>();
    private static float[] starX = new float[0], starY = new float[0], starPh = new float[0];
    private static long flashStart, fxStart, fxEnd;
    private static float flashStr, cx, cy;
    private static boolean stars, vignette;

    private PopupFx() {}

    public static boolean active() {
        return !ps.isEmpty() || !bolts.isEmpty() || !rings.isEmpty() || !bursts.isEmpty()
                || flashStart > 0 || System.currentTimeMillis() < fxEnd;
    }

    public static void clear() { ps.clear(); bolts.clear(); rings.clear(); bursts.clear(); fxEnd = 0; flashStart = 0; }

    public static void trigger(long amount, float factor, long durMs, int W, int H, float centerX, float centerY) {
        Cfg c = Cfg.I;
        long now = System.currentTimeMillis();
        cx = centerX; cy = centerY;
        fxStart = now; fxEnd = now + durMs;
        vignette = c.fxVignette;
        stars = c.fxStars;
        if (c.fxShockwave) { rings.add(new long[]{now}); rings.add(new long[]{now + 140}); }
        if (c.fxFlash) { flashStart = now; flashStr = c.fxFlashStrength; }
        if (c.fxLightning) {
            for (int i = 0; i < 3; i++) {
                Bolt b = new Bolt();
                int n = 12;
                b.xs = new int[n + 1]; b.ys = new int[n + 1];
                float x0 = W * (0.2f + R.nextFloat() * 0.6f), x1 = centerX + (R.nextFloat() - 0.5f) * 80;
                for (int k = 0; k <= n; k++) {
                    float t = k / (float) n;
                    b.xs[k] = (int) (x0 + (x1 - x0) * t + (k == 0 || k == n ? 0 : (R.nextFloat() - 0.5f) * 36));
                    b.ys[k] = (int) (t * centerY);
                }
                b.start = now + i * 160L + R.nextInt(80);
                bolts.add(b);
            }
        }
        if (stars) {
            int n = (int) (40 * factor);
            starX = new float[n]; starY = new float[n]; starPh = new float[n];
            for (int i = 0; i < n; i++) { starX[i] = R.nextFloat() * W; starY[i] = R.nextFloat() * H; starPh[i] = R.nextFloat() * 6.28f; }
        }
        if (c.fxConfetti) {
            int n = (int) (c.fxConfettiCount * factor);
            for (int i = 0; i < n; i++) {
                P p = new P();
                switch (c.fxConfettiFrom) {
                    case "center" -> { p.x = centerX; p.y = centerY; double a = R.nextDouble() * 6.28; float s = 80 + R.nextFloat() * 240; p.vx = (float) Math.cos(a) * s; p.vy = (float) Math.sin(a) * s - 90; }
                    case "sides" -> { boolean left = R.nextBoolean(); p.x = left ? 0 : W; p.y = H * (0.3f + R.nextFloat() * 0.5f); p.vx = (left ? 1 : -1) * (120 + R.nextFloat() * 200); p.vy = -(80 + R.nextFloat() * 220); }
                    default -> { p.x = R.nextFloat() * W; p.y = -10 - R.nextFloat() * 80; p.vx = (R.nextFloat() - 0.5f) * 60; p.vy = 40 + R.nextFloat() * 120; }
                }
                p.grav = 90; p.life = p.max = 2.5f + R.nextFloat() * 2f; p.size = 2 + R.nextInt(3);
                p.color = Ui.rainbow(R.nextFloat()); p.kind = 0;
                ps.add(p);
            }
        }
        if (c.fxMoneyRain) {
            int n = (int) (c.fxMoneyCount * factor);
            for (int i = 0; i < n; i++) {
                P p = new P();
                p.x = R.nextFloat() * W; p.y = -R.nextFloat() * H * 0.6f; p.vx = (R.nextFloat() - 0.5f) * 20;
                p.vy = 70 + R.nextFloat() * 110; p.grav = 0; p.life = p.max = 4f; p.size = 1 + R.nextInt(2);
                p.color = c.fxMoneyColor; p.kind = 1;
                ps.add(p);
            }
        }
        if (c.fxFireworks) {
            int n = Math.round(c.fxFireworkBursts * Math.min(2f, factor));
            for (int i = 0; i < n; i++) bursts.add(now + 200 + i * 320L);
        }
    }

    private static int fwColor(Cfg c) {
        return switch (c.fxFireworkColors) {
            case "gold" -> 0xFFFFD700;
            case "custom" -> c.fxFireworkColor;
            default -> Ui.rainbow(R.nextFloat());
        };
    }

    private static void burst(int W, int H) {
        Cfg c = Cfg.I;
        float bx, by;
        switch (c.fxFireworkWhere) {
            case "top" -> { bx = W * (0.15f + R.nextFloat() * 0.7f); by = H * (0.1f + R.nextFloat() * 0.25f); }
            case "center" -> { bx = W / 2f; by = H * 0.4f; }
            default -> { double a = R.nextDouble() * 6.28; float rad = 90 + R.nextFloat() * 120; bx = cx + (float) Math.cos(a) * rad * 1.4f; by = cy + (float) Math.sin(a) * rad; }
        }
        int n = Math.round(46 * c.fxFireworkSize);
        int col = fwColor(c);
        for (int i = 0; i < n; i++) {
            P p = new P();
            p.x = bx; p.y = by; p.kind = 2; p.size = 2; p.color = c.fxFireworkColors.equals("rainbow") && R.nextInt(3) == 0 ? fwColor(c) : col;
            double a = R.nextDouble() * 6.28;
            float sp = 70 + R.nextFloat() * 90;
            switch (c.fxFireworkShape) {
                case "ring" -> { a = i * 6.2832 / n; sp = 120; }
                case "star" -> { a = (i % 5) * 1.2566 + (R.nextFloat() - 0.5f) * 0.12; sp = 60 + (i / 5) * 12f; }
                default -> { }
            }
            p.vx = (float) Math.cos(a) * sp * c.fxFireworkSize; p.vy = (float) Math.sin(a) * sp * c.fxFireworkSize;
            p.grav = 60; p.life = p.max = 1.1f + R.nextFloat() * 0.6f;
            for (int k = 0; k < 4; k++) { p.tx[k] = bx; p.ty[k] = by; }
            ps.add(p);
        }
        if (c.fxFireworkSound) Sounds.play("entity.firework_rocket.blast", 0.5f, 0.9f + R.nextFloat() * 0.3f);
    }

    /** back = true draws things that sit behind the popup card; false draws the rest on top. */
    public static void render(GuiGraphicsExtractor g, Font font, int W, int H, float dt, boolean back) {
        long now = System.currentTimeMillis();
        Cfg c = Cfg.I;
        if (back) {
            for (int i = bursts.size() - 1; i >= 0; i--) if (bursts.get(i) <= now) { bursts.remove(i); burst(W, H); }
            boolean active = now < fxEnd;
            float env = active ? Math.min(1f, (now - fxStart) / 300f) * Math.min(1f, (fxEnd - now) / 500f) : 0f;
            if (vignette && env > 0.01f) {
                for (int i = 0; i < 20; i++) {
                    float a = env * 0.5f * (float) Math.pow(1 - i / 20f, 2);
                    int col = Ui.alpha(c.fxVignetteColor, a);
                    g.fill(0, i * 3, W, i * 3 + 3, col);
                    g.fill(0, H - i * 3 - 3, W, H - i * 3, col);
                    g.fill(i * 3, 0, i * 3 + 3, H, col);
                    g.fill(W - i * 3 - 3, 0, W - i * 3, H, col);
                }
            }
            if (stars && env > 0.01f) {
                for (int i = 0; i < starX.length; i++) {
                    float a = env * (0.35f + 0.65f * (float) Math.sin(now / 220.0 + starPh[i]) * 0.5f + 0.325f);
                    int x = (int) starX[i], y = (int) starY[i], col = Ui.alpha(0xFFFFF2B0, a);
                    g.fill(x - 1, y, x + 2, y + 1, col);
                    g.fill(x, y - 1, x + 1, y + 2, col);
                }
            }
            for (int i = rings.size() - 1; i >= 0; i--) {
                float t = (now - rings.get(i)[0]) / 1000f;
                if (t >= 1f) { rings.remove(i); continue; }
                if (t < 0) continue;
                float r = Ui.easeOut(t) * Math.max(W, H) * 0.65f;
                int col = Ui.alpha(c.popupBorderColor, (1 - t) * 0.85f);
                for (int k = 0; k < 140; k++) {
                    double a = k * Math.PI * 2 / 140;
                    int px = (int) (cx + Math.cos(a) * r), py = (int) (cy + Math.sin(a) * r * 0.65);
                    g.fill(px, py, px + 3, py + 3, col);
                }
            }
            return;
        }

        for (int i = bolts.size() - 1; i >= 0; i--) {
            Bolt b = bolts.get(i);
            long t = now - b.start;
            if (t > 240) { bolts.remove(i); continue; }
            if (t < 0) continue;
            float a = 1f - t / 240f;
            for (int k = 0; k < b.xs.length - 1; k++) {
                int x0 = b.xs[k], y0 = b.ys[k], x1 = b.xs[k + 1], y1 = b.ys[k + 1];
                int steps = Math.max(1, (int) Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) / 2);
                for (int s = 0; s <= steps; s++) {
                    int x = x0 + (x1 - x0) * s / steps, y = y0 + (y1 - y0) * s / steps;
                    g.fill(x - 2, y - 2, x + 3, y + 3, Ui.alpha(0xFF8FB8FF, a * 0.3f));
                    g.fill(x, y, x + 2, y + 2, Ui.alpha(0xFFFFFFFF, a));
                }
            }
        }

        for (int i = ps.size() - 1; i >= 0; i--) {
            P p = ps.get(i);
            p.life -= dt;
            if (p.life <= 0 || p.y > H + 30 || p.x < -40 || p.x > W + 40) {
                if (p.kind == 2 && c.fxFireworkCrackle && p.life <= 0 && R.nextInt(3) == 0) {
                    for (int k = 0; k < 2; k++) {
                        P s = new P();
                        s.x = p.x; s.y = p.y; s.vx = (R.nextFloat() - 0.5f) * 50; s.vy = (R.nextFloat() - 0.5f) * 50;
                        s.life = s.max = 0.35f; s.size = 1; s.color = 0xFFFFFFFF; s.kind = 0;
                        ps.add(s);
                    }
                }
                ps.remove(i);
                continue;
            }
            if (p.kind == 2) { for (int k = 3; k > 0; k--) { p.tx[k] = p.tx[k - 1]; p.ty[k] = p.ty[k - 1]; } p.tx[0] = p.x; p.ty[0] = p.y; }
            p.x += p.vx * dt; p.y += p.vy * dt; p.vy += p.grav * dt;
            if (p.kind == 2) { p.vx *= 0.985f; p.vy *= 0.985f; }
            float a = Ui.clamp(p.life / p.max * 1.5f, 0, 1);
            int x = (int) p.x, y = (int) p.y, s = (int) p.size;
            if (p.kind == 1) g.text(font, "$", x, y, Ui.alpha(p.color, a * 0.8f), false);
            else {
                if (p.kind == 2 && c.fxFireworkTrail)
                    for (int k = 0; k < 4; k++) g.fill((int) p.tx[k], (int) p.ty[k], (int) p.tx[k] + 2, (int) p.ty[k] + 2, Ui.alpha(p.color, a * (0.5f - k * 0.12f)));
                g.fill(x, y, x + s, y + s, Ui.alpha(p.color, a));
            }
        }

        if (flashStart > 0) {
            float t = (now - flashStart) / 380f;
            if (t >= 1f) flashStart = 0;
            else g.fill(0, 0, W, H, Ui.alpha(0xFFFFFFFF, flashStr * (float) Math.pow(1 - t, 2)));
        }
    }
}
