package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Players place obsidian one by one. Whoever places the last block lights the portal - the chosen winner. */
final class NetherPortalGame extends Minigame {
    private static final int[][] CELLS = {{0, 4}, {1, 4}, {2, 4}, {3, 4}, {3, 3}, {3, 2}, {3, 1}, {3, 0}, {2, 0}, {1, 0}, {0, 0}, {0, 1}, {0, 2}, {0, 3}};
    private static final float START = 1.5f, PLACE = 0.6f;

    private final int n;
    private final int[] placer = new int[CELLS.length];
    private final float lightAt;
    private int lastPlaced = -1;
    private boolean lit;

    NetherPortalGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        int prev = -1;
        for (int k = 0; k < CELLS.length - 1; k++) {
            int p = rng.nextInt(n);
            if (n > 1 && p == prev) p = (p + 1) % n;
            placer[k] = p; prev = p;
        }
        placer[CELLS.length - 1] = winner;
        lightAt = START + CELLS.length * PLACE + 0.9f;
        caption = "Build the frame...";
    }

    @Override
    protected void step(float dt) {
        int placed = t < START ? 0 : (int) Math.min(CELLS.length, (t - START) / PLACE + 1);
        if (placed != lastPlaced) { if (placed > 0) sound("block.stone.place", 0.5f, 0.7f); lastPlaced = placed; }
        if (t >= lightAt) {
            if (!lit) { lit = true; sound("item.flintandsteel.use", 0.8f, 1f); sound("block.portal.trigger", 0.5f, 1f); }
            caption = names.get(winner) + " lights the portal!";
            ending(3.2f);
        } else if (placed >= CELLS.length) caption = names.get(winner) + " pulls out the flint and steel...";
        else if (placed > 0) caption = names.get(placer[placed - 1]) + " places a block";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(14, Math.min((h - 30) / 5, (w - 140) / 4));
        int ox = x + (w - cs * 4) / 2 - 36, oy = y + (h - cs * 5) / 2;
        for (int k = 0; k < CELLS.length; k++) {
            float lt = t - START - k * PLACE;
            if (lt < 0) continue;
            int cx = ox + CELLS[k][0] * cs, cy = oy + CELLS[k][1] * cs;
            float drop = lt < 0.3f ? (1f - lt / 0.3f) * 46f : 0f;
            box(g, cx, cy - drop, cx + cs - 1, cy - drop + cs - 1, 0xFF1A1030);
            for (int i = 0; i < 4; i++) g.fill(cx + 2 + (i * 5) % (cs - 4), (int) (cy - drop) + 2 + (i * 7) % (cs - 4), cx + 5 + (i * 5) % (cs - 4), (int) (cy - drop) + 4 + (i * 7) % (cs - 4), 0xFF4A2A8A);
            if (lt >= 0.3f && lt < 0.36f) fx.add(cx + cs / 2f, cy + cs, 6, 0xFF8A6AD0, 60);
            if (lt >= 0 && lt < 1.1f) Ui.textBlock(g, f, names.get(placer[k]), cx - 30, cy - 12, cs + 60, 10, Ui.alpha(0xFFFFFFFF, 1f - lt / 1.1f), true, true, false);
        }
        // portal
        if (lit) {
            float u = Ui.clamp((t - lightAt) / 0.8f, 0, 1);
            for (int px = 0; px < (cs - 1) * 2; px += 2) for (int py = 0; py < (cs - 1) * 3; py += 2) {
                float wv = 0.5f + 0.5f * (float) Math.sin(t * 3 + px * 0.25 + py * 0.18);
                int col = Ui.mix(0xFF5A1AA8, 0xFFC06AFF, wv);
                g.fill(ox + cs + px, oy + cs + py, ox + cs + px + 2, oy + cs + py + 2, Ui.alpha(col, 0.85f * u));
            }
            if (((int) (t * 12)) % 3 == 0) fx.add(ox + cs + rng.nextFloat() * cs * 2, oy + cs + cs * 3, 1, 0xFFC06AFF, 40);
            Ui.glow(g, ox, oy, cs * 4, cs * 5, 0xFFA040FF, 5, u);
        } else if (t > START + CELLS.length * PLACE + 0.2f) {
            int sx = ox + cs + 6, sy = oy + cs * 4 - 6;
            box(g, sx, sy, sx + 5, sy + 7, 0xFFC8C8D0);
            if (((int) (t * 14)) % 2 == 0) fx.add(sx + 3, sy, 1, 0xFFFFC040, 40);
        }
        // placers list
        int lx = x + w - 120;
        g.text(f, "BUILDERS", lx, y + 10, 0xFFFFFFFF, true);
        List<Integer> seen = new ArrayList<>();
        for (int k = 0; k < CELLS.length; k++) if (t >= START + k * PLACE && !seen.contains(placer[k])) seen.add(placer[k]);
        for (int i = 0; i < Math.min(seen.size(), 9); i++) {
            Avatar.draw(g, names.get(seen.get(i)), lx, y + 26 + i * 15, 12);
            g.text(f, trim(f, names.get(seen.get(i)), 90), lx + 16, y + 28 + i * 15, seen.get(i) == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFE6E6F2, true);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(ox + cs * 2f, oy + cs * 2.5f, x, y, w);
        fx.draw(g);
    }
}
