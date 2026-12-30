package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The sports and skill games that use the turn-by-turn scoreboard. Each one has its own scene. */
final class SportGames {
    private SportGames() {}
}

final class ArcheryGame extends TurnGame {
    private static final int[] RING = {0xFFF4F4F4, 0xFF222222, 0xFF3A7AE0, 0xFFE03A3A, 0xFFFFD020};

    ArcheryGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 0, 10, 1.5f); }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        int tx = x + w - 56, ty = y + h / 2, R = Math.min(46, h / 3);
        Ui.vgrad(g, x, y, w, h, 0xFF7AB8E8, 0xFF4A8A3A);
        box(g, tx - 2, ty, tx + 2, y + h - 4, 0xFF6A4A2A);
        for (int k = 0; k < 5; k++) disk(g, tx, ty, R - k * R / 5, RING[k]);
        Avatar.draw(g, names.get(p), x + 10, ty - 12, 24);
        box(g, x + 36, ty - 2, x + 40, ty + 14, 0xFF6A3A1A); // bow
        for (int aa = 0; aa <= a; aa++) {
            int s = score[p][aa];
            double ang = (hash(p, aa) % 360) * Math.PI / 180;
            float r = (1f - s / 10f) * R * 0.92f;
            float fx1 = tx + (float) Math.cos(ang) * r, fy1 = ty + (float) Math.sin(ang) * r;
            if (aa < a || ph > 0.5f) { line(g, fx1 - 12, fy1, fx1, fy1, 0xFF5A3A1A, 1); box(g, fx1 - 1, fy1 - 1, fx1 + 2, fy1 + 2, 0xFFCCCCCC); }
            else {
                float u = ph / 0.5f;
                float ax = lerp(x + 42, fx1, u), ay = lerp(ty + 4, fy1, u) - (float) Math.sin(u * Math.PI) * 12f;
                line(g, ax - 12, ay, ax, ay, 0xFF5A3A1A, 1);
                box(g, ax - 1, ay - 1, ax + 2, ay + 2, 0xFFEEEEEE);
            }
        }
        if (ph > 0.5f && ph < 0.56f) fx.add(tx, ty, 6, 0xFFFFFFFF, 60);
        if (ph > 0.55f) center(g, f, sc == 10 ? "BULLSEYE! +10" : "+" + sc, x + w / 2, y + 10, sc >= 8 ? 0xFFFFD700 : 0xFFFFFFFF, 1.6f);
    }
}

final class HoopsGame extends TurnGame {
    HoopsGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 0, 3, 1.8f); }

    @Override
    protected String unit() { return "baskets"; }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF2A2A44, 0xFF14142A);
        int floor = y + h - 22;
        box(g, x, floor, x + w, y + h, 0xFFB07A3A);
        int hx = x + w - 44, hy = y + h / 2 - 6;
        box(g, hx + 10, hy - 26, hx + 14, hy + 26, 0xFFF4F4F4);
        box(g, hx + 10, hy - 22, hx + 30, hy - 20, 0xFFE04A2A);
        box(g, hx - 10, hy, hx + 10, hy + 2, 0xFFE04A2A);
        for (int k = 0; k < 5; k++) g.fill(hx - 9 + k * 4, hy + 2, hx - 9 + k * 4 + 1, hy + 14, Ui.alpha(0xFFFFFFFF, 0.6f));
        Avatar.draw(g, names.get(p), x + 14, floor - 28, 24);
        int shot = (int) Math.min(2, ph * 3);
        float u = Ui.clamp(ph * 3 - shot, 0, 1);
        boolean made = shot < sc;
        float sx0 = x + 44, sy0 = floor - 22;
        float ex = made ? hx : hx - 14, ey = made ? hy + 16 : hy - 4;
        float bx, by;
        if (u < 0.8f) { float k = u / 0.8f; bx = lerp(sx0, hx, k); by = lerp(sy0, hy - 8, k) - (float) Math.sin(k * Math.PI) * 44f; }
        else if (made) { float k = (u - 0.8f) / 0.2f; bx = hx; by = lerp(hy - 8, hy + 18, k); }
        else { float k = (u - 0.8f) / 0.2f; bx = lerp(hx, hx - 26, k); by = lerp(hy - 8, floor - 6, k * k); }
        disk(g, (int) bx, (int) by, 5, 0xFFE87A2A);
        g.fill((int) bx - 4, (int) by, (int) bx + 5, (int) by + 1, 0xFF2A1408);
        if (u > 0.8f && u < 0.86f) fx.add(hx, hy, made ? 8 : 4, made ? 0xFFFFFFFF : 0xFFFFA040, 70);
        if (u > 0.85f) center(g, f, made ? "SWISH!" : "CLANG", x + w / 2, y + 10, made ? 0xFF60FF90 : 0xFFFF8060, 1.4f);
    }
}

final class PenaltyGame extends TurnGame {
    PenaltyGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 0, 1, 1.6f); }

    @Override
    protected String unit() { return "goals"; }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF8AC8F0, 0xFF3A8A3A);
        int gx = x + w / 2 - 54, gy = y + 18, gw = 108, gh = 56;
        for (int k = 0; k <= gw; k += 6) g.fill(gx + k, gy, gx + k + 1, gy + gh, Ui.alpha(0xFFFFFFFF, 0.3f));
        for (int k = 0; k <= gh; k += 6) g.fill(gx, gy + k, gx + gw, gy + k + 1, Ui.alpha(0xFFFFFFFF, 0.3f));
        box(g, gx - 2, gy - 2, gx + gw + 2, gy, 0xFFFFFFFF);
        box(g, gx - 2, gy, gx, gy + gh, 0xFFFFFFFF);
        box(g, gx + gw, gy, gx + gw + 2, gy + gh, 0xFFFFFFFF);
        int corner = hash(p, a) % 4; // 0 top-left, 1 top-right, 2 low-left, 3 low-right
        float tx = gx + (corner % 2 == 0 ? 16 : gw - 16), ty = gy + (corner < 2 ? 14 : gh - 14);
        boolean save = sc == 0;
        int dive = save ? (corner % 2 == 0 ? -1 : 1) : (corner % 2 == 0 ? 1 : -1);
        float kd = Ui.clamp((ph - 0.3f) / 0.25f, 0, 1);
        float kx = gx + gw / 2f + dive * kd * 34f, ky = gy + gh / 2f + (corner < 2 ? -1 : 1) * kd * 8f * (save ? 1 : 0.4f);
        box(g, kx - 8, ky - 6, kx + 8, ky + 8, 0xFFE0A020);
        box(g, kx - 12 - kd * 6, ky - 8, kx - 8, ky - 2, 0xFFFFFFFF);
        box(g, kx + 8, ky - 8, kx + 12 + kd * 6, ky - 2, 0xFFFFFFFF);
        Avatar.draw(g, names.get(p), (int) kx - 5, (int) ky - 16, 10);
        int sx = x + w / 2, sy = y + h - 40;
        Avatar.draw(g, names.get(p), sx - 36, sy - 12, 22);
        float bu = Ui.clamp((ph - 0.25f) / 0.3f, 0, 1);
        float bx = lerp(sx, save ? kx : tx, bu), by = lerp(sy, save ? ky : ty, bu) - (float) Math.sin(bu * Math.PI) * 8f;
        if (save && bu >= 1f) by += (ph - 0.55f) * 40f;
        disk(g, (int) bx, (int) by, 4, 0xFFFFFFFF);
        disk(g, (int) bx, (int) by, 2, 0xFF222222);
        if (ph > 0.58f) center(g, f, save ? "SAVED!" : "GOAL!", x + w / 2, y + h - 22, save ? 0xFFFF7060 : 0xFF60FF90, 1.6f);
        if (ph > 0.55f && ph < 0.6f && !save) fx.add(tx, ty, 14, 0xFFFFFFFF, 90);
    }
}

final class BowlingGame extends TurnGame {
    BowlingGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 0, 10, 1.9f); }

    @Override
    protected String unit() { return "pins"; }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF3A2A18, 0xFF1A1208);
        int lw = Math.min(90, w / 2), lx = x + (w - lw) / 2;
        box(g, lx, y + 8, lx + lw, y + h - 6, 0xFFD8A860);
        for (int k = 0; k < 6; k++) box(g, lx + k * lw / 6, y + 8, lx + k * lw / 6 + 1, y + h - 6, Ui.alpha(0xFF000000, 0.15f));
        box(g, lx - 8, y + 8, lx, y + h - 6, 0xFF222222);
        box(g, lx + lw, y + 8, lx + lw + 8, y + h - 6, 0xFF222222);
        int[][] pins = {{0, 0}, {-1, 1}, {1, 1}, {-2, 2}, {0, 2}, {2, 2}, {-3, 3}, {-1, 3}, {1, 3}, {3, 3}};
        int[] order = {0, 4, 1, 2, 7, 8, 5, 3, 9, 6};
        boolean[] down = new boolean[10];
        for (int k = 0; k < sc; k++) down[order[k]] = true;
        float hit = Ui.clamp((ph - 0.5f) / 0.3f, 0, 1);
        for (int k = 0; k < 10; k++) {
            int px = lx + lw / 2 + pins[k][0] * 11, py = y + 24 + pins[k][1] * 11;
            if (down[k] && hit > 0) {
                float dir = pins[k][0] >= 0 ? 1 : -1;
                box(g, px + dir * hit * 14 - 4, py + hit * 8, px + dir * hit * 14 + 5, py + hit * 8 + 3, 0xFFF4F4F4);
            } else { box(g, px - 2, py - 7, px + 3, py + 4, 0xFFF4F4F4); box(g, px - 2, py - 3, px + 3, py - 1, 0xFFE03030); }
        }
        float bu = Ui.clamp((ph - 0.1f) / 0.4f, 0, 1);
        float bx = lx + lw / 2f + (float) Math.sin(bu * 2.2) * 6f * (hash(p, a) % 2 == 0 ? 1 : -1), by = lerp(y + h - 24, y + 46, bu);
        if (ph < 0.62f) { disk(g, (int) bx, (int) by, 7, 0xFF2A4AD0); disk(g, (int) bx - 2, (int) by - 2, 2, 0xFF000000); }
        Avatar.draw(g, names.get(p), x + 6, y + h - 28, 22);
        if (hit > 0.2f) center(g, f, sc == 10 ? "STRIKE!" : sc == 0 ? "GUTTER..." : sc + " pins", x + w / 2, y + h - 18, sc == 10 ? 0xFFFFD700 : 0xFFFFFFFF, 1.4f);
        if (hit > 0 && hit < 0.1f) fx.add(lx + lw / 2f, y + 30, 14, 0xFFFFFFFF, 90);
    }
}

final class GolfGame extends TurnGame {
    private static final String[] WORD = {"Water hazard", "Bogey", "Par", "Birdie", "Eagle", "HOLE IN ONE!"};

    GolfGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 0, 5, 1.9f); }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF8AD0F0, 0xFF5AA83A);
        int gy = y + h / 2 + 14;
        box(g, x + 6, gy, x + w - 6, y + h - 8, 0xFF3A8A2A);
        int tx = x + 26, hx = x + w - 30;
        box(g, tx - 4, gy - 1, tx + 4, gy + 1, 0xFFE8D090);
        disk(g, hx, gy + 1, 4, 0xFF111111);
        box(g, hx, gy - 26, hx + 1, gy, 0xFFFFFFFF);
        box(g, hx + 1, gy - 26, hx + 11, gy - 19, 0xFFE03030);
        int wx = (tx + hx) / 2, wy = gy - 18;
        for (int k = 0; k < 4; k++) { double ang = t * 3 + k * Math.PI / 2; line(g, wx, wy, wx + (float) Math.cos(ang) * 14, wy + (float) Math.sin(ang) * 14, 0xFFE8E8E8, 2); }
        box(g, wx - 2, wy, wx + 3, gy, 0xFFAA3A2A);
        Avatar.draw(g, names.get(p), tx - 22, gy - 24, 18);
        float u = Ui.clamp((ph - 0.2f) / 0.55f, 0, 1);
        float stop = sc == 5 ? 1f : 0.42f + 0.1f * sc;
        float bx = lerp(tx, lerp(tx, hx, stop), Ui.easeOut(u));
        float by = gy - 2 - (float) Math.sin(Math.min(1f, u * 1.2f) * Math.PI) * 6f;
        if (sc == 5 && u >= 1f) { by = gy + (ph - 0.75f) * 8f; }
        disk(g, (int) bx, (int) by, 3, 0xFFFFFFFF);
        if (sc == 0 && u > 0.7f) fx.add(bx, gy, 1, 0xFF60A0FF, 60);
        if (ph > 0.78f) center(g, f, WORD[sc], x + w / 2, y + 12, sc >= 4 ? 0xFFFFD700 : 0xFFFFFFFF, 1.6f);
    }
}

final class DivingGame extends TurnGame {
    DivingGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 3, 10, 2.1f); }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h * 2 / 3, 0xFF8AD0FF, 0xFFE8F4FF);
        int wy = y + h * 2 / 3;
        Ui.vgrad(g, x, wy, w, h - h * 2 / 3, 0xFF2A8AE0, 0xFF0A3A8A);
        int bx = x + 18, by = y + h / 3;
        box(g, x + 4, by, bx + 40, by + 5, 0xFFB0763A);
        box(g, x + 4, by + 5, x + 14, wy + 6, 0xFF888899);
        int av = 18;
        float px, py;
        if (ph < 0.25f) { px = lerp(bx, bx + 36, ph / 0.25f); py = by - av; }
        else if (ph < 0.6f) { float u = (ph - 0.25f) / 0.35f; px = lerp(bx + 36, x + w * 0.62f, u); py = lerp(by - av, wy - av / 2f, u * u) - (float) Math.sin(u * Math.PI) * 52f; }
        else { px = x + w * 0.62f; py = wy + (ph - 0.6f) * 40f; }
        if (ph < 0.85f) Avatar.draw(g, names.get(p), (int) px, (int) py, av);
        if (ph > 0.58f && ph < 0.64f) fx.add(px + av / 2f, wy, 6 + (10 - sc) * 3, 0xFFDDF0FF, 90);
        for (int r = 0; r < 3; r++) if (ph > 0.6f) { int rr = (int) ((ph - 0.6f) * 90 + r * 8); Ui.outline(g, (int) (px + av / 2f) - rr, wy - 2, rr * 2, 4, Ui.alpha(0xFFFFFFFF, Math.max(0, 0.6f - r * 0.2f - (ph - 0.6f)))); }
        if (ph > 0.72f) {
            int[] js = {Math.max(0, sc - 1), sc, Math.min(10, sc + 1)};
            for (int k = 0; k < 3; k++) {
                int cx = x + w / 2 - 54 + k * 40, cy = y + 8 + (int) ((1 - Ui.easeOut((ph - 0.72f) / 0.2f)) * 20);
                Ui.rrect(g, cx, cy, 34, 24, 0xFFFFFFFF);
                Ui.outline(g, cx, cy, 34, 24, 0xFF222222);
                center(g, f, String.valueOf(js[k]), cx + 17, cy + 5, 0xFFD02020, 1.6f);
            }
        }
    }
}

final class CannonGame extends TurnGame {
    CannonGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 1, 10, 2.0f); }

    @Override
    protected String unit() { return "x10 m"; }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF9AD0F0, 0xFFE8F4FF);
        int gy = y + h - 26;
        box(g, x, gy, x + w, y + h, 0xFF8A6A3A);
        for (int k = 1; k <= 10; k++) { int mx = x + 40 + k * (w - 70) / 10; g.fill(mx, gy, mx + 1, gy + 8, 0xFFFFFFFF); if (k % 2 == 0) g.text(f, k * 10 + "m", mx - 8, gy + 10, 0xFFFFFFFF, true); }
        int cx = x + 30, cy = gy - 6;
        disk(g, cx - 6, cy + 4, 8, 0xFF333340);
        line(g, cx, cy, cx + 16, cy - 12, 0xFF222230, 5);
        float land = x + 40 + sc * (w - 70) / 10f;
        float u = Ui.clamp((ph - 0.25f) / 0.45f, 0, 1);
        int av = 16;
        if (ph < 0.25f) Avatar.draw(g, names.get(p), cx - 4, cy - 14, av);
        else if (ph < 0.72f) {
            float px = lerp(cx + 12, land, u), py = gy - av - (float) Math.sin(u * Math.PI) * (30 + sc * 6);
            Avatar.draw(g, names.get(p), (int) px - av / 2, (int) py, av);
            if (u < 0.1f) fx.add(cx + 16, cy - 12, 3, 0xFFFFA040, 80);
        } else {
            Avatar.draw(g, names.get(p), (int) land - av / 2, gy - av + 4, av);
            if (ph < 0.76f) fx.add(land, gy, 12, 0xFFC8A870, 90);
            center(g, f, sc * 10 + " m!", (int) land, gy - av - 14, 0xFFFFE066, 1.4f);
        }
        if (ph < 0.28f && ph > 0.18f) center(g, f, "BOOM", cx + 28, cy - 30, 0xFFFFB030, 1.4f);
    }
}

final class FishingGame extends TurnGame {
    private static final String[] FISH = {"cod", "salmon", "tropical_fish", "pufferfish"};

    FishingGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 1, 10, 2.1f); }

    @Override
    protected String unit() { return "kg of fish"; }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h / 2, 0xFF9AD0F0, 0xFFE8F4FF);
        int wy = y + h / 2;
        Ui.vgrad(g, x, wy, w, h - h / 2, 0xFF2A8AC8, 0xFF0A3A6A);
        box(g, x + 4, wy - 6, x + 54, wy - 2, 0xFF8A5A2A);
        Avatar.draw(g, names.get(p), x + 12, wy - 28, 20);
        float rx = x + 34, ry = wy - 26;
        float castU = Ui.clamp(ph / 0.2f, 0, 1);
        float bx = lerp(rx + 10, x + w * 0.62f, Ui.easeOut(castU)), by = lerp(ry, wy, castU) - (float) Math.sin(castU * Math.PI) * 14f;
        float bite = ph > 0.45f && ph < 0.6f ? (float) Math.sin(ph * 90) * 3f : 0f;
        float reel = Ui.clamp((ph - 0.6f) / 0.3f, 0, 1);
        float fxp = lerp(bx, rx + 30, reel), fyp = lerp(wy + 22, wy - 14, reel) - (float) Math.sin(reel * Math.PI) * 14f;
        line(g, rx, ry, bx, by + bite, 0xFFEEEEEE, 1);
        if (ph < 0.6f) { disk(g, (int) bx, (int) (by + bite), 3, 0xFFE03030); if (ph > 0.2f) Ui.outline(g, (int) bx - 8, wy - 1, 16, 3, Ui.alpha(0xFFFFFFFF, 0.5f)); }
        else { line(g, rx, ry, fxp, fyp, 0xFFEEEEEE, 1); icon(g, FISH[Math.min(3, (sc - 1) / 3)], fxp - 8 * (0.8f + sc * 0.15f), fyp - 8 * (0.8f + sc * 0.15f), 0.8f + sc * 0.15f); }
        if (ph > 0.45f && ph < 0.6f) center(g, f, "BITE!", (int) bx, wy - 24, 0xFFFFE066, 1.3f);
        if (ph > 0.88f) center(g, f, String.format("%.1f kg!", sc * 0.9 + 0.3), x + w / 2, y + 10, sc >= 8 ? 0xFFFFD700 : 0xFFFFFFFF, 1.6f);
    }
}

final class DiceGame extends TurnGame {
    DiceGame(GameDef d, List<String> names, int winner, Random rng) { super(d, names, winner, rng, 2, 12, 1.7f); }

    private void die(GuiGraphicsExtractor g, int x, int y, int s, int face) {
        Ui.rrect(g, x, y, s, s, 0xFFFFFFFF);
        Ui.outline(g, x, y, s, s, 0xFF222222);
        int[][] P = {{}, {4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}};
        for (int k : P[face]) disk(g, x + s / 4 + (k % 3) * s / 4 - 0, y + s / 4 + (k / 3) * s / 4, Math.max(2, s / 11), 0xFF222222);
    }

    @Override
    protected void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc) {
        Ui.vgrad(g, x, y, w, h, 0xFF1A6A3A, 0xFF083A1E);
        int d1 = Math.max(Math.max(1, sc - 6), Math.min(Math.min(6, sc - 1), (sc + 1) / 2)), d2 = sc - d1;
        int s = Math.max(28, Math.min(44, h / 4));
        boolean rolling = ph < 0.55f;
        int cx = x + w / 2, cy = y + h / 2;
        int f1 = rolling ? 1 + (int) (t * 18) % 6 : d1, f2 = rolling ? 1 + (int) (t * 23 + 3) % 6 : d2;
        float bounce = rolling ? Math.abs((float) Math.sin(ph * 20)) * 16f * (1 - ph / 0.55f) : 0f;
        die(g, cx - s - 8, cy - s / 2 - (int) bounce, s, f1);
        die(g, cx + 8, cy - s / 2 - (int) (bounce * 0.7f), s, f2);
        Avatar.draw(g, names.get(p), cx - 12, y + 10, 24);
        if (!rolling) center(g, f, "= " + sc, cx, cy + s / 2 + 10, sc >= 10 ? 0xFFFFD700 : 0xFFFFFFFF, 2f);
    }
}
