package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Checkers with real jumps. A simulated game is played until only the chosen winner has any discs left. */
final class CheckersGame extends Minigame {
    private final int n;
    private final int[] cx, cy;
    private final boolean[] out;
    private final List<int[]> events = new ArrayList<>(); // {disc, toX, toY, victim}
    private final List<Float> starts = new ArrayList<>();
    private final List<Float> durs = new ArrayList<>();
    private final List<int[]> dust = new ArrayList<>();
    private int applied;

    CheckersGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        cx = new int[n]; cy = new int[n]; out = new boolean[n];
        List<int[]> darks = new ArrayList<>();
        for (int r = 0; r < 8; r++) for (int c = 0; c < 8; c++) if ((r + c) % 2 == 1) darks.add(new int[]{c, r});
        Collections.shuffle(darks, rng);
        for (int i = 0; i < n; i++) { cx[i] = darks.get(i)[0]; cy[i] = darks.get(i)[1]; }
        simulate();
        caption = "Kings row, here we come!";
    }

    private int at(int[] px, int[] py, boolean[] dead, int x, int y) {
        for (int i = 0; i < n; i++) if (!dead[i] && px[i] == x && py[i] == y) return i;
        return -1;
    }

    private void simulate() {
        int[] px = cx.clone(), py = cy.clone();
        boolean[] dead = new boolean[n];
        int alive = n, guard = 0, slides = 0;
        int[][] dirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        float clock = 1.6f;
        while (alive > 1 && guard++ < 4000) {
            List<int[]> jumps = new ArrayList<>();
            for (int a = 0; a < n; a++) {
                if (dead[a]) continue;
                for (int[] d : dirs) {
                    int vx = px[a] + d[0], vy = py[a] + d[1], lx = px[a] + 2 * d[0], ly = py[a] + 2 * d[1];
                    if (lx < 0 || ly < 0 || lx > 7 || ly > 7) continue;
                    int v = at(px, py, dead, vx, vy);
                    if (v >= 0 && v != winner && at(px, py, dead, lx, ly) < 0) jumps.add(new int[]{a, lx, ly, v});
                }
            }
            if (!jumps.isEmpty()) {
                int[] j = jumps.get(rng.nextInt(jumps.size()));
                px[j[0]] = j[1]; py[j[0]] = j[2]; dead[j[3]] = true; alive--;
                events.add(j); starts.add(clock); durs.add(0.75f); clock += 0.85f;
                continue;
            }
            // slide a disc one step, usually toward the nearest other disc
            int a = rng.nextInt(n);
            while (dead[a]) a = rng.nextInt(n);
            int best = -1;
            if (rng.nextInt(10) < 8) {
                int bd = 99;
                for (int o = 0; o < n; o++) if (o != a && !dead[o] && o != a) { int dd = Math.abs(px[o] - px[a]) + Math.abs(py[o] - py[a]); if (dd < bd) { bd = dd; best = o; } }
            }
            List<int[]> moves = new ArrayList<>();
            for (int[] d : dirs) {
                int nx = px[a] + d[0], ny = py[a] + d[1];
                if (nx < 0 || ny < 0 || nx > 7 || ny > 7 || at(px, py, dead, nx, ny) >= 0) continue;
                if (best >= 0 && Math.abs(px[best] - nx) + Math.abs(py[best] - ny) >= Math.abs(px[best] - px[a]) + Math.abs(py[best] - py[a])) continue;
                moves.add(new int[]{a, nx, ny, -1});
            }
            if (moves.isEmpty()) continue;
            int[] mv = moves.get(rng.nextInt(moves.size()));
            px[mv[0]] = mv[1]; py[mv[0]] = mv[2];
            events.add(mv); starts.add(clock); durs.add(0.22f); clock += 0.26f;
            if (++slides > 70) break;
        }
        // safety net: anyone still alive other than the winner is captured by the winner
        for (int v = 0; v < n; v++) {
            if (v == winner || dead[v]) continue;
            events.add(new int[]{winner, px[v], py[v], v});
            starts.add(clock); durs.add(0.75f); clock += 0.85f;
            px[winner] = px[v]; py[winner] = py[v]; dead[v] = true;
        }
    }

    @Override
    protected void step(float dt) {
        while (applied < events.size() && t >= starts.get(applied) + durs.get(applied)) {
            int[] e = events.get(applied);
            cx[e[0]] = e[1]; cy[e[0]] = e[2];
            if (e[3] >= 0) { out[e[3]] = true; dust.add(new int[]{e[1], e[2]}); sound("entity.generic.hurt", 0.2f, 1.5f); }
            applied++;
        }
        if (applied >= events.size()) { caption = names.get(winner) + " clears the board!"; ending(3f); }
        else caption = "Jump!  (" + (n - countOut()) + " discs left)";
    }

    private int countOut() { int c = 0; for (boolean b : out) if (b) c++; return c; }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(12, Math.min((w - 20) / 8, (h - 16) / 8));
        int ox = x + (w - cs * 8) / 2, oy = y + (h - cs * 8) / 2;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                g.fill(ox + c * cs, oy + r * cs, ox + (c + 1) * cs, oy + (r + 1) * cs, (r + c) % 2 == 1 ? 0xFF3A1E12 : 0xFFE0C898);
        for (int[] d : dust) fx.add(ox + (d[0] + 0.5f) * cs, oy + (d[1] + 0.5f) * cs, 12, 0xFFFFD060, 90);
        dust.clear();
        int cur = applied < events.size() && t >= starts.get(applied) ? applied : -1;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            float px = (cx[i] + 0.5f) * cs, py = (cy[i] + 0.5f) * cs, lift = 0;
            if (cur >= 0 && events.get(cur)[0] == i) {
                float u = Ui.clamp((t - starts.get(cur)) / durs.get(cur), 0, 1);
                px = lerp(px, (events.get(cur)[1] + 0.5f) * cs, u);
                py = lerp(py, (events.get(cur)[2] + 0.5f) * cs, u);
                lift = events.get(cur)[3] >= 0 ? (float) Math.sin(u * Math.PI) * cs * 0.5f : 0f;
            }
            if (cur >= 0 && events.get(cur)[3] == i && (t - starts.get(cur)) / durs.get(cur) > 0.6f) continue;
            int rr = (int) (cs * 0.42f);
            disk(g, ox + (int) px, oy + (int) (py - lift), rr, i % 2 == 0 ? 0xFFD8302A : 0xFF202024);
            disk(g, ox + (int) px, oy + (int) (py - lift), rr - 2, i % 2 == 0 ? 0xFFF05040 : 0xFF3A3A42);
            int av = (int) (cs * 0.5f);
            Avatar.draw(g, names.get(i), ox + (int) px - av / 2, oy + (int) (py - lift) - av / 2, av);
            if (i == winner && endAt >= 0) Ui.outline(g, ox + (int) px - rr - 1, oy + (int) py - rr - 1, rr * 2 + 2, rr * 2 + 2, 0xFFFFD700);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
