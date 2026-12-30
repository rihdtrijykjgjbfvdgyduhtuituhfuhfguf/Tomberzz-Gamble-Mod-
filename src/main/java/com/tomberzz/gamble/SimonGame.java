package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Simon says: the pattern grows each round and one player slips up. The chosen winner never does. */
final class SimonGame extends Minigame {
    private static final int[] PAD = {0xFFE03A3A, 0xFF3AC85A, 0xFF3A7AE8, 0xFFE8D03A};
    private static final float[] PITCH = {0.7f, 0.9f, 1.2f, 1.6f};
    private static final float START = 1.4f, SHOW = 0.36f, PAUSE = 0.3f, REPEAT = 1.2f;

    private final int n;
    private final int[] victims;
    private final int[] seq;
    private final float[] roundStart;
    private int lastSounded = -1;

    SimonGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        victims = new int[others.size()];
        for (int i = 0; i < victims.length; i++) victims[i] = others.get(i);
        seq = new int[victims.length + 3];
        for (int i = 0; i < seq.length; i++) seq[i] = rng.nextInt(4);
        roundStart = new float[victims.length + 1];
        float clock = START;
        for (int r = 0; r < victims.length; r++) { roundStart[r] = clock; clock += (r + 3) * SHOW + PAUSE + REPEAT; }
        roundStart[victims.length] = clock;
        caption = "Watch the pattern...";
    }

    private int roundAt() {
        for (int r = victims.length - 1; r >= 0; r--) if (t >= roundStart[r]) return r;
        return -1;
    }

    @Override
    protected void step(float dt) {
        int r = roundAt();
        if (t >= roundStart[victims.length] || victims.length == 0) { caption = names.get(winner) + " never missed a beat!"; ending(3f); return; }
        if (r < 0) return;
        float lt = t - roundStart[r];
        int len = r + 3;
        if (lt < len * SHOW) {
            int idx = (int) (lt / SHOW);
            caption = "Round " + (r + 1) + ": watch!";
            if (idx != lastSounded + 0 && lt % SHOW < 0.1f) { lastSounded = idx; sound("block.note_block.harp", 0.6f, PITCH[seq[idx]]); }
        } else caption = lt < len * SHOW + PAUSE ? "Your turn!" : names.get(victims[r]) + " got it wrong!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int r = Math.max(0, roundAt());
        boolean finished = t >= roundStart[victims.length];
        float lt = t - roundStart[r];
        int len = r + 3;
        int lit = -1;
        if (!finished && lt >= 0 && lt < len * SHOW) { int idx = (int) (lt / SHOW); if (lt % SHOW < SHOW * 0.78f) lit = seq[idx]; }
        int ps = Math.max(28, Math.min(60, (h - 30) / 2));
        int px0 = x + w - 24 - ps * 2 - 6, py0 = y + (h - ps * 2 - 6) / 2;
        for (int k = 0; k < 4; k++) {
            int px = px0 + (k % 2) * (ps + 6), py = py0 + (k / 2) * (ps + 6);
            int col = k == lit ? PAD[k] : Ui.mix(PAD[k], 0xFF000000, 0.55f);
            Ui.rrect(g, px, py, ps, ps, col);
            if (k == lit) Ui.glow(g, px, py, ps, ps, PAD[k], 4, 1f);
        }
        center(g, f, "ROUND " + (finished ? victims.length : r + 1), px0 + ps + 3, py0 - 14, 0xFFFFFFFF, 1.2f);
        // players
        boolean[] out = new boolean[n];
        for (int k = 0; k < r; k++) out[victims[k]] = true;
        if (finished) for (int v : victims) out[v] = true;
        int rowH = Math.max(14, Math.min(22, (h - 20) / n));
        for (int i = 0; i < n; i++) {
            int ry = y + 10 + i * rowH;
            boolean failingNow = !finished && victims.length > 0 && victims[r] == i && lt >= len * SHOW + PAUSE + 0.6f;
            boolean gone = out[i] || failingNow;
            Avatar.draw(g, names.get(i), x + 10, ry, Math.min(rowH - 2, 16));
            g.text(f, trim(f, names.get(i), 120), x + 30, ry + (Math.min(rowH - 2, 16) - 8) / 2, gone ? 0xFF8A8A9A : i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
            if (gone) g.text(f, "X", x + w - ps * 2 - 60, ry + 3, 0xFFFF4040, true);
            else if (!finished && lt > len * SHOW + PAUSE + 0.2f) g.text(f, "OK", x + w - ps * 2 - 66, ry + 3, 0xFF60FF90, true);
        }
        if (!finished && lt > len * SHOW + PAUSE + 0.6f) { fx.add(px0 + ps, py0 + ps, 1, 0xFFFF4040, 40); center(g, f, "WRONG!", px0 + ps + 3, py0 + ps * 2 + 10, 0xFFFF5050, 1.3f); }
        if (endAt >= 0) celebrate(px0 + ps, py0 + ps, x, y, w);
        fx.draw(g);
    }
}
