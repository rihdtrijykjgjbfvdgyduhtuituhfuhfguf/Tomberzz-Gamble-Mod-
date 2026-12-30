package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A claw machine full of capsules. It fumbles a few times, then grabs the winner's capsule. */
final class ClawGame extends Minigame {
    private static final float MOVE = 0.9f, DOWN = 0.6f, CLOSE = 0.3f, UP = 0.7f, END = 1.0f;

    private final int n, tries;
    private final int[] target; // capsule index per attempt, last = winner
    private final float[] start;
    private final boolean[] gone;
    private final int[] slot; // position index in the pile per capsule
    private float winnerFall;

    ClawGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        gone = new boolean[n];
        slot = new int[n];
        List<Integer> s = new ArrayList<>();
        for (int i = 0; i < n; i++) s.add(i);
        Collections.shuffle(s, rng);
        for (int i = 0; i < n; i++) slot[i] = s.get(i);
        List<Integer> decoys = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) decoys.add(i);
        Collections.shuffle(decoys, rng);
        tries = Math.min(3, decoys.size()) + 1;
        target = new int[tries];
        start = new float[tries];
        float clock = 1.5f;
        for (int k = 0; k < tries; k++) {
            target[k] = k == tries - 1 ? winner : decoys.get(k);
            start[k] = clock;
            clock += MOVE + DOWN + CLOSE + UP + (k == tries - 1 ? END + 1.4f : 0.9f);
        }
        caption = "Insert coin...";
    }

    private int perRow() { return Math.max(3, (int) Math.ceil(n / 2.0)); }

    @Override
    protected void step(float dt) {
        float last = start[tries - 1];
        if (t >= last + MOVE + DOWN + CLOSE + UP + END) { caption = names.get(winner) + " wins the prize!"; ending(3f); }
        else {
            for (int k = tries - 1; k >= 0; k--) if (t >= start[k]) { caption = k == tries - 1 ? "This one is looking good..." : "Almost! It slipped..."; break; }
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int bx = x + 16, by = y + 28, bw = w - 32, bh = h - 70;
        Ui.rrect(g, bx, by, bw, bh, Ui.alpha(0xFF000000, 0.35f));
        Ui.outline(g, bx, by, bw, bh, 0xFFFFFFFF);
        g.fill(bx, by - 8, bx + bw, by - 4, 0xFFAAAAAA);
        int pr = perRow();
        int cap = Math.max(14, Math.min(26, (bw - 24) / pr - 4));
        int floorY = by + bh - 6;
        // capsules
        int[] cxs = new int[n], cys = new int[n];
        for (int i = 0; i < n; i++) {
            int sl = slot[i];
            int row = sl / pr, col = sl % pr;
            cxs[i] = bx + 20 + (int) ((col + 0.5f) * (bw - 40) / pr);
            cys[i] = floorY - cap / 2 - row * (cap - 2);
        }
        // claw state
        float clawX = bx + 30, clawY = by + 6;
        int holding = -1;
        for (int k = 0; k < tries; k++) {
            float lt = t - start[k];
            if (lt < 0) continue;
            int cap_i = target[k];
            float tx = cxs[cap_i], ty = cys[cap_i] - cap / 2f;
            float prevX = k == 0 ? bx + 30 : cxs[target[k - 1]];
            float home = by + 6;
            if (lt < MOVE) { clawX = lerp(prevX, tx, Ui.easeOut(lt / MOVE)); clawY = home; }
            else if (lt < MOVE + DOWN) { clawX = tx; clawY = lerp(home, ty, (lt - MOVE) / DOWN); }
            else if (lt < MOVE + DOWN + CLOSE) { clawX = tx; clawY = ty; }
            else if (lt < MOVE + DOWN + CLOSE + UP) {
                clawX = tx; clawY = lerp(ty, home + 4, (lt - MOVE - DOWN - CLOSE) / UP);
                holding = cap_i;
            } else if (k == tries - 1) {
                float u = Ui.clamp((lt - MOVE - DOWN - CLOSE - UP) / END, 0, 1);
                clawX = lerp(tx, bx + 18, u); clawY = home + 4; holding = cap_i;
            } else { clawX = tx; clawY = home + 4; }
            if (k < tries - 1 && lt >= MOVE + DOWN + CLOSE + UP * 0.5f && lt < MOVE + DOWN + CLOSE + UP + 0.9f) {
                float fall = Ui.clamp((lt - MOVE - DOWN - CLOSE - UP * 0.5f) / 0.5f, 0, 1);
                if (lt > MOVE + DOWN + CLOSE + UP * 0.5f) { holding = -1; dropFall[k] = fall; }
            }
        }
        for (int i = 0; i < n; i++) {
            float yy = cys[i];
            float xx = cxs[i];
            for (int k = 0; k < tries - 1; k++) if (target[k] == i && dropFall[k] > 0 && dropFall[k] < 1) yy = lerp(clawYAt(k, by) + 6, cys[i], dropFall[k] * dropFall[k]);
            if (i == holding) {
                float lift = 0;
                for (int k = 0; k < tries; k++) if (target[k] == i && t >= start[k]) lift = 1;
                yy = clawY + cap / 2f + 2; xx = clawX;
            }
            int rr = cap / 2;
            disk(g, (int) xx, (int) yy, rr, Ui.mix(0xFF000000 | java.awt.Color.HSBtoRGB((i * 0.17f) % 1f, 0.55f, 0.95f), 0xFFFFFFFF, 0.15f));
            Avatar.draw(g, names.get(i), (int) xx - rr + 3, (int) yy - rr + 3, rr * 2 - 6);
            if (i == winner && endAt >= 0) Ui.glow(g, (int) xx - rr, (int) yy - rr, rr * 2, rr * 2, 0xFFFFD700, 4, 1f);
        }
        g.fill((int) clawX, by - 4, (int) clawX + 1, (int) clawY, 0xFFCCCCCC);
        int open = holding >= 0 ? 2 : 6;
        box(g, clawX - 4, clawY, clawX + 5, clawY + 3, 0xFFDDDDDD);
        box(g, clawX - open - 3, clawY + 3, clawX - open, clawY + 11, 0xFFDDDDDD);
        box(g, clawX + open + 1, clawY + 3, clawX + open + 4, clawY + 11, 0xFFDDDDDD);
        g.text(f, "PRIZE CHUTE", bx + 4, by + bh + 4, 0xFFFFE066, true);
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(bx + 22, by + 14, x, y, w);
        fx.draw(g);
    }

    private final float[] dropFall = new float[4];

    private float clawYAt(int k, int by) { return by + 40; }
}
