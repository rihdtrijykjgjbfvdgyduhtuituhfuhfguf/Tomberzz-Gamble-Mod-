package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Players take turns; every attempt has a planned score and the chosen winner always ends with the highest total. */
abstract class TurnGame extends Minigame {
    protected static final float START = 1.4f;

    protected final int n, attempts, min, max;
    protected final int[][] score;
    protected final int[] total;
    protected final float dur;

    TurnGame(GameDef d, List<String> names, int winner, Random rng, int min, int max, float dur) {
        super(d, names, winner, rng);
        this.n = names.size();
        this.min = min;
        this.max = max;
        this.dur = dur;
        attempts = Math.max(1, Math.min(3, 16 / Math.max(1, n)));
        score = new int[n][attempts];
        total = new int[n];
        for (int p = 0; p < n; p++) for (int a = 0; a < attempts; a++) score[p][a] = min + rng.nextInt(max - min + 1);
        for (int guard = 0; guard < 400; guard++) {
            tally();
            int best = -1;
            for (int p = 0; p < n; p++) if (p != winner && (best < 0 || total[p] > total[best])) best = p;
            if (best < 0 || total[winner] > total[best]) break;
            boolean lifted = false;
            for (int a = 0; a < attempts && !lifted; a++) if (score[winner][a] < max) { score[winner][a]++; lifted = true; }
            if (!lifted) for (int a = 0; a < attempts; a++) if (score[best][a] > min) { score[best][a]--; break; }
        }
        tally();
        caption = "First up...";
    }

    private void tally() {
        for (int p = 0; p < n; p++) { total[p] = 0; for (int a = 0; a < attempts; a++) total[p] += score[p][a]; }
    }

    protected int slot() { return t < START ? -1 : (int) ((t - START) / dur); }

    protected abstract void drawAttempt(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int p, int a, float ph, int sc);

    protected String unit() { return "pts"; }

    @Override
    protected void step(float dt) {
        int slots = n * attempts;
        int s = slot();
        if (s >= slots) { caption = names.get(winner) + " wins with " + total[winner] + " " + unit() + "!"; ending(3f); }
        else if (s >= 0) caption = names.get(s % n) + " - attempt " + (s / n + 1) + " of " + attempts;
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int sw = (int) (w * 0.64f);
        int s = slot();
        int slots = n * attempts;
        if (s >= 0 && s < slots) {
            int p = s % n, a = s / n;
            float ph = Ui.clamp((t - START - s * dur) / dur, 0, 1);
            drawAttempt(g, f, x + 3, y + 3, sw, h - 6, p, a, ph, score[p][a]);
        } else if (s >= slots) {
            center(g, f, "WINNER", x + sw / 2, y + 22, 0xFFFFD700, 2f);
            Avatar.draw(g, names.get(winner), x + sw / 2 - 26, y + 50, 52);
            center(g, f, trim(f, names.get(winner), sw - 20), x + sw / 2, y + 110, 0xFFFFFFFF, 1.5f);
            center(g, f, total[winner] + " " + unit(), x + sw / 2, y + 130, 0xFFFFE066, 1.3f);
        } else {
            center(g, f, "GET READY", x + sw / 2, y + h / 2 - 10, 0xFFFFFFFF, 2f);
        }
        // scoreboard
        int bx = x + sw + 8, bw = w - sw - 14;
        g.text(f, "SCOREBOARD", bx, y + 8, 0xFFFFFFFF, true);
        int rowH = Math.max(12, Math.min(20, (h - 30) / n));
        for (int p = 0; p < n; p++) {
            int ry = y + 22 + p * rowH;
            boolean cur = s >= 0 && s < slots && s % n == p;
            if (cur) Ui.rrect(g, bx - 2, ry - 1, bw + 4, rowH, Ui.alpha(0xFFFFFFFF, 0.18f));
            int av = Math.min(rowH - 2, 12);
            Avatar.draw(g, names.get(p), bx, ry + (rowH - av) / 2, av);
            int sum = 0;
            for (int a = 0; a < attempts; a++) if (t >= START + (a * n + p + 1) * dur - 0.05f) sum += score[p][a];
            String tot = String.valueOf(sum);
            g.text(f, trim(f, names.get(p), Math.max(10, bw - av - f.width(tot) - 10)), bx + av + 3, ry + (rowH - 8) / 2, p == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFE6E6F2, true);
            g.text(f, tot, bx + bw - f.width(tot), ry + (rowH - 8) / 2, 0xFFFFE066, true);
        }
        if (endAt >= 0) celebrate(x + sw / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }

    protected static int hash(int p, int a) { return Math.abs(p * 7919 + a * 104729 + 13); }
}
