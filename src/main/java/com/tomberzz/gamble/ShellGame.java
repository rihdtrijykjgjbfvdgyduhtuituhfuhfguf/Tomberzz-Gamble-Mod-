package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The classic cup shuffle. Three players hide under three cups; the winner is under the last cup lifted. */
final class ShellGame extends Minigame {
    private static final float SHOW = 1.5f, T0 = 3.3f;

    private final int cups;
    private final int[] under;       // player under each cup
    private final int[] slotOf;      // current slot of each cup
    private final List<int[]> swaps = new ArrayList<>(); // {slotA, slotB}
    private final List<Float> starts = new ArrayList<>();
    private final List<Float> durs = new ArrayList<>();
    private int applied;
    private float revealStart;
    private final int[] liftOrder;

    ShellGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        cups = Math.max(1, Math.min(3, names.size()));
        under = new int[cups];
        slotOf = new int[cups];
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) if (i != winner) pool.add(i);
        Collections.shuffle(pool, rng);
        List<Integer> contents = new ArrayList<>();
        contents.add(winner);
        for (int k = 0; k < cups - 1 && k < pool.size(); k++) contents.add(pool.get(k));
        Collections.shuffle(contents, rng);
        for (int c = 0; c < cups; c++) { under[c] = contents.get(c); slotOf[c] = c; }
        float clock = T0;
        int moves = cups > 1 ? 11 : 0;
        for (int k = 0; k < moves; k++) {
            int a = rng.nextInt(cups), b;
            do { b = rng.nextInt(cups); } while (b == a);
            float dur = Math.max(0.26f, 0.55f - k * 0.03f);
            swaps.add(new int[]{a, b}); starts.add(clock); durs.add(dur); clock += dur + 0.04f;
        }
        revealStart = clock + 0.7f;
        liftOrder = new int[cups];
        int k = 0;
        for (int c = 0; c < cups; c++) if (under[c] != winner) liftOrder[k++] = c;
        for (int c = 0; c < cups; c++) if (under[c] == winner) liftOrder[k++] = c;
        caption = "Remember who is where...";
    }

    @Override
    protected void step(float dt) {
        while (applied < swaps.size() && t >= starts.get(applied) + durs.get(applied)) {
            int[] s = swaps.get(applied);
            for (int c = 0; c < cups; c++) { if (slotOf[c] == s[0]) slotOf[c] = s[1]; else if (slotOf[c] == s[1]) slotOf[c] = s[0]; }
            sound("block.wool.hit", 0.2f, 1.3f);
            applied++;
        }
        float lastLift = revealStart + (cups - 1) * 0.9f + 0.6f;
        if (t >= lastLift) { caption = names.get(winner) + " was under the cup!"; ending(3f); }
        else if (t >= revealStart) caption = "Lifting the cups...";
        else if (t >= T0) caption = "Follow the cups!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int tableY = y + h * 2 / 3;
        box(g, x + 10, tableY, x + w - 10, tableY + 10, 0xFF6A4020);
        box(g, x + 10, tableY + 10, x + w - 10, y + h - 6, Ui.alpha(0xFF3A2010, 0.6f));
        int cw = Math.max(36, Math.min(70, w / 5)), chh = (int) (cw * 1.1f);
        int[] slotX = new int[cups];
        for (int s = 0; s < cups; s++) slotX[s] = x + w / 2 + (s - (cups - 1) / 2f) * (cw + 30) > 0 ? (int) (x + w / 2 + (s - (cups - 1) / 2f) * (cw + 30)) : x;
        int active = applied < swaps.size() && t >= starts.get(applied) ? applied : -1;
        for (int c = 0; c < cups; c++) {
            float cx = slotX[slotOf[c]], depth = 0f;
            if (active >= 0) {
                int[] s = swaps.get(active);
                float u = Ui.clamp((t - starts.get(active)) / durs.get(active), 0, 1);
                if (slotOf[c] == s[0] || slotOf[c] == s[1]) {
                    int from = slotOf[c], to = from == s[0] ? s[1] : s[0];
                    cx = lerp(slotX[from], slotX[to], Ui.easeOut(u));
                    depth = (from == s[0] ? 1 : -1) * (float) Math.sin(u * Math.PI) * 22f;
                }
            }
            int cy = tableY - chh + (int) depth;
            float lift = 0f;
            if (t < SHOW) lift = 26f * Ui.easeOut((t - 0.6f) / 0.3f) * (t > SHOW - 0.35f ? Ui.clamp((SHOW - t) / 0.35f, 0, 1) : 1f);
            for (int k = 0; k < cups; k++) if (liftOrder[k] == c && t >= revealStart + k * 0.9f) lift = 30f * Ui.easeOut((t - revealStart - k * 0.9f) / 0.35f);
            if (lift > 2f) {
                int av = Math.max(16, cw - 14);
                Avatar.draw(g, names.get(under[c]), (int) cx - av / 2, tableY - av, av);
                if (under[c] == winner && endAt >= 0) tag(g, f, names.get(under[c]), (int) cx, tableY - av - 12, 90, 0xFFFFD700);
                else tag(g, f, names.get(under[c]), (int) cx, tableY + 12, 90, 0xFFFFFFFF);
            }
            int top = cy - (int) lift;
            for (int row = 0; row < chh; row++) {
                int half = cw / 2 - (int) ((chh - row) * 0.18f);
                g.fill((int) cx - half, top + row, (int) cx + half, top + row + 1, Ui.mix(0xFFD83A3A, 0xFF7A1010, row / (float) chh));
            }
            box(g, cx - cw / 2f + 4, top + 5, cx + cw / 2f - 4, top + 8, Ui.alpha(0xFFFFFFFF, 0.35f));
            box(g, cx - cw / 2f, top + chh - 3, cx + cw / 2f, top + chh, 0xFF5A0A0A);
        }
        crowd(g, f, x, y + h - 16, w, -1, -1);
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(x + w / 2f, tableY - 20, x, y, w);
        fx.draw(g);
    }
}
