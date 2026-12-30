package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everyone picks heads or tails. The coin flips; the wrong side goes home. Repeat until the chosen winner is alone. */
final class CoinGame extends Minigame {
    private static final float START = 1.5f, SPIN = 1.5f, SHOW = 1.0f, ROUND = SPIN + SHOW;

    private final int n;
    private final List<boolean[]> sides = new ArrayList<>(); // per round: heads?
    private final List<boolean[]> aliveAt = new ArrayList<>();
    private final List<Boolean> result = new ArrayList<>();
    private int lastRound = -1;

    CoinGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        boolean[] alive = new boolean[n];
        java.util.Arrays.fill(alive, true);
        int count = n, guard = 0;
        while (count > 1 && guard++ < 30) {
            boolean[] side = new boolean[n];
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < n; i++) if (alive[i]) { side[i] = rng.nextBoolean(); idx.add(i); }
            boolean wSide = side[winner];
            boolean any = false;
            for (int i : idx) if (side[i] != wSide) any = true;
            if (!any) { int k; do { k = idx.get(rng.nextInt(idx.size())); } while (k == winner); side[k] = !wSide; }
            sides.add(side);
            aliveAt.add(alive.clone());
            result.add(wSide);
            for (int i : idx) if (side[i] != wSide) { alive[i] = false; count--; }
        }
        caption = "Heads or tails?";
    }

    @Override
    protected void step(float dt) {
        int round = t < START ? -1 : (int) ((t - START) / ROUND);
        if (round >= sides.size()) { caption = names.get(winner) + " is the last one standing!"; ending(3f); return; }
        if (round >= 0) {
            float lt = t - START - round * ROUND;
            caption = lt < SPIN ? "The coin is in the air..." : (result.get(round) ? "HEADS!" : "TAILS!");
            if (lt >= SPIN && round != lastRound) { lastRound = round; sound("block.anvil.land", 0.3f, 1.8f); }
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int round = t < START ? 0 : Math.min(sides.size() - 1, (int) ((t - START) / ROUND));
        boolean finished = sides.isEmpty() || t - START >= sides.size() * ROUND;
        float lt = t < START ? 0 : t - START - round * ROUND;
        int cx = x + w / 2, cy = y + 34;
        // the coin
        float flip = lt < SPIN ? lt / SPIN : 1f;
        boolean heads = finished || round >= sides.size() ? true : result.get(round);
        float ang = t < START ? t * 6 : flip * (float) Math.PI * 7f + (heads ? 0 : (float) Math.PI);
        float sq = Math.abs((float) Math.cos(ang));
        int cr = 24;
        float rise = lt < SPIN ? (float) Math.sin(flip * Math.PI) * 18f : 0f;
        int ch = Math.max(3, (int) (cr * sq));
        boolean faceHeads = Math.cos(ang) >= 0;
        for (int dy = -ch; dy <= ch; dy += 2) {
            int ww = (int) (cr * Math.sqrt(Math.max(0, 1.0 - (double) dy * dy / (ch * ch))));
            g.fill(cx - ww, cy - (int) rise + dy, cx + ww, cy - (int) rise + dy + 2, faceHeads ? 0xFFF0C030 : 0xFFD8A020);
        }
        if (sq > 0.35f) center(g, f, faceHeads ? "H" : "T", cx, cy - (int) rise - 4, 0xFF8A5A00, 1.4f);
        // two columns of players
        int colW = (w - 40) / 2;
        for (int side = 0; side < 2; side++) {
            boolean isHeads = side == 0;
            int ox = x + 12 + side * (colW + 16);
            g.text(f, isHeads ? "HEADS" : "TAILS", ox, y + h / 2 - 22, isHeads ? 0xFF60C8FF : 0xFFFF9060, true);
            int av = Math.max(10, Math.min(18, colW / 6));
            int perRow = Math.max(1, colW / (av + 4));
            int k = 0;
            for (int i = 0; i < n; i++) {
                if (finished && i != winner) continue;
                boolean[] al = finished ? null : aliveAt.get(round);
                if (!finished && !al[i]) continue;
                boolean s = finished ? true : sides.get(round)[i];
                if (s != isHeads) continue;
                int px = ox + (k % perRow) * (av + 4), py = y + h / 2 - 8 + (k / perRow) * (av + 4);
                boolean wrong = !finished && lt >= SPIN && s != result.get(round);
                float drop = wrong ? Ui.clamp((lt - SPIN) / 0.7f, 0, 1) : 0f;
                Avatar.draw(g, names.get(i), px, py + (int) (drop * 40), av);
                if (wrong) g.text(f, "X", px + av / 2 - 2, py + (int) (drop * 40), 0xFFFF4040, true);
                k++;
            }
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(cx, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
