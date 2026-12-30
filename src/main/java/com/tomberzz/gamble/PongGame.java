package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A neon Pong match to five points. Every rally is planned so the chosen winner reaches five first. */
final class PongGame extends Minigame {
    private static final class Point {
        float start, dur;
        boolean winnerScores, loserLeft;
        int cross;
        float[] ys;
    }

    private final int opp;
    private final boolean winnerLeft;
    private final List<Point> points = new ArrayList<>();
    private int sw, so;

    PongGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        opp = opponent();
        winnerLeft = rng.nextBoolean();
        int oppScore = rng.nextInt(4);
        List<Boolean> seq = new ArrayList<>();
        for (int i = 0; i < 5; i++) seq.add(true);
        for (int i = 0; i < oppScore; i++) seq.add(false);
        Collections.shuffle(seq, rng);
        if (!seq.get(seq.size() - 1)) { int k = seq.indexOf(true); seq.set(k, false); seq.set(seq.size() - 1, true); }
        float clock = 1.6f;
        for (boolean ws : seq) {
            Point p = new Point();
            p.winnerScores = ws;
            p.loserLeft = ws ? !winnerLeft : winnerLeft;
            p.cross = 2 + rng.nextInt(3);
            p.ys = new float[p.cross + 1];
            for (int i = 0; i < p.ys.length; i++) p.ys[i] = 0.1f + rng.nextFloat() * 0.8f;
            p.start = clock;
            p.dur = p.cross * 0.5f + 0.55f;
            clock += p.dur;
            points.add(p);
        }
        caption = names.get(winner) + " vs " + names.get(opp) + "  -  first to 5";
    }

    @Override
    protected void step(float dt) {
        sw = 0; so = 0;
        for (Point p : points) if (t >= p.start + p.dur - 0.1f) { if (p.winnerScores) sw++; else so++; }
        if (sw >= 5) { caption = names.get(winner) + " wins " + sw + " - " + so + "!"; ending(3f); }
        else caption = "Score  " + sw + " - " + so;
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF0A0A24, 0xFF000010);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFF50E0FF, 0.6f));
        int cx0 = x + 30, cx1 = x + w - 30, cy0 = y + 34, cy1 = y + h - 34;
        for (int yy = cy0; yy < cy1; yy += 8) g.fill(x + w / 2 - 1, yy, x + w / 2 + 1, yy + 4, Ui.alpha(0xFFFFFFFF, 0.4f));
        g.fill(cx0, cy0 - 2, cx1, cy0, 0xFF50E0FF);
        g.fill(cx0, cy1, cx1, cy1 + 2, 0xFF50E0FF);
        int leftP = winnerLeft ? winner : opp, rightP = winnerLeft ? opp : winner;
        int sl = winnerLeft ? sw : so, sr = winnerLeft ? so : sw;
        center(g, f, sl + "   :   " + sr, x + w / 2, y + 6, 0xFFFFFFFF, 2f);
        Avatar.draw(g, names.get(leftP), x + 6, y + 8, 16);
        Avatar.draw(g, names.get(rightP), x + w - 22, y + 8, 16);
        int ph = Math.max(20, (cy1 - cy0) / 4);
        float ballX = (cx0 + cx1) / 2f, ballY = (cy0 + cy1) / 2f, padL = ballY, padR = ballY;
        for (Point p : points) {
            if (t < p.start || t >= p.start + p.dur) continue;
            float lt = t - p.start;
            int seg = Math.min(p.cross - 1, (int) (lt / 0.5f));
            float u = Ui.clamp((lt - seg * 0.5f) / 0.5f, 0, 1);
            boolean lastSeg = seg == p.cross - 1;
            boolean towardLeft = lastSeg ? p.loserLeft : ((p.cross - 1 - seg) % 2 == 0) == p.loserLeft;
            float xa = towardLeft ? cx1 : cx0, xb = towardLeft ? cx0 : cx1;
            ballX = lerp(xa, xb, u);
            if (lastSeg && lt > p.cross * 0.5f) ballX += (towardLeft ? -1 : 1) * (lt - p.cross * 0.5f) * 140f;
            float ya = cy0 + p.ys[seg] * (cy1 - cy0), yb = cy0 + p.ys[seg + 1] * (cy1 - cy0);
            ballY = lerp(ya, yb, u);
            float target = yb;
            float miss = (p.ys[seg + 1] < 0.5f ? 1 : -1) * ph * 1.2f;
            if (towardLeft) padL = lastSeg ? Ui.clamp(target + miss, cy0, cy1) : target; else padR = lastSeg ? Ui.clamp(target + miss, cy0, cy1) : target;
            if (towardLeft) padR = ya; else padL = ya;
        }
        g.fill(cx0 - 6, (int) padL - ph / 2, cx0 - 2, (int) padL + ph / 2, 0xFFFF60C0);
        g.fill(cx1 + 2, (int) padR - ph / 2, cx1 + 6, (int) padR + ph / 2, 0xFF60FFC0);
        Ui.glow(g, (int) ballX - 2, (int) ballY - 2, 5, 5, 0xFFFFFFFF, 3, 0.8f);
        g.fill((int) ballX - 2, (int) ballY - 2, (int) ballX + 3, (int) ballY + 3, 0xFFFFFFFF);
        crowd(g, f, x, y + h - 14, w, winner, opp);
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
