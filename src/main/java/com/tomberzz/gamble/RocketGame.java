package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Rocket launch: everyone blasts off, some explode, some float down on parachutes. The winner flies the highest. */
final class RocketGame extends Minigame {
    private static final float COUNT = 3.2f, LIFT = 1.2f + COUNT;

    private final int n;
    private final float[] apogee, ta, failAt;
    private final boolean[] fail, boomDone;

    RocketGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        apogee = new float[n]; ta = new float[n]; failAt = new float[n]; fail = new boolean[n]; boomDone = new boolean[n];
        for (int i = 0; i < n; i++) {
            apogee[i] = i == winner ? 1f : 0.32f + rng.nextFloat() * 0.55f;
            ta[i] = 3.0f + apogee[i] * 1.8f;
            if (i != winner && rng.nextInt(100) < 40) { fail[i] = true; failAt[i] = ta[i] * (0.4f + rng.nextFloat() * 0.35f); }
            else failAt[i] = -1;
        }
        caption = "T-minus 3...";
    }

    private float alt(int i, float lt) {
        if (lt <= 0) return 0f;
        if (fail[i] && lt >= failAt[i]) return apogee[i] * Ui.easeOut(failAt[i] / ta[i]);
        if (lt <= ta[i]) return apogee[i] * Ui.easeOut(lt / ta[i]);
        return Math.max(apogee[i] * 0.55f, apogee[i] - (lt - ta[i]) * 0.06f);
    }

    @Override
    protected void step(float dt) {
        float lt = t - LIFT;
        if (t < LIFT) caption = t < 1.2f ? "T-minus 3..." : (int) Math.ceil(LIFT - t) + "...";
        else if (lt >= ta[winner] + 0.3f) { caption = names.get(winner) + " reaches orbit!"; ending(3f); }
        else caption = "LIFTOFF!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF02020A, 0xFF4A8AE0);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.3f));
        for (int k = 0; k < 50; k++) g.fill(x + (k * 47) % w, y + (k * 29) % (h * 2 / 3), x + (k * 47) % w + 1, y + (k * 29) % (h * 2 / 3) + 1, Ui.alpha(0xFFFFFFFF, 0.4f + 0.4f * (float) Math.abs(Math.sin(t * 2 + k))));
        int ground = y + h - 16;
        box(g, x, ground, x + w, y + h, 0xFF3A6A2A);
        float lt = t - LIFT;
        if (t < LIFT) center(g, f, t < 1.2f ? "3" : String.valueOf((int) Math.ceil(LIFT - t)), x + w / 2, y + 16, 0xFFFFFFFF, 3f);
        int slotW = Math.max(18, (w - 20) / n);
        int av = Math.max(8, Math.min(12, slotW - 8));
        float span = h - 44;
        for (int i = 0; i < n; i++) {
            float cx = x + 10 + (i + 0.5f) * slotW;
            box(g, cx - 8, ground - 2, cx + 8, ground + 2, 0xFF666672);
            float a = alt(i, lt);
            float cy = ground - 14 - a * span;
            boolean exploded = fail[i] && lt >= failAt[i];
            if (exploded) {
                if (!boomDone[i]) { boomDone[i] = true; fx.add(cx, cy, 40, 0xFFFF9030, 150); fx.add(cx, cy, 20, 0xFFFFFFFF, 110); sound("entity.generic.explode", 0.35f, 1.1f); }
                float fall = lt - failAt[i];
                float dy = fall * fall * 40f;
                if (cy + dy < ground) { box(g, cx - 2 + (float) Math.sin(fall * 9) * 4, cy + dy, cx + 2 + (float) Math.sin(fall * 9) * 4, cy + dy + 4, 0xFF555560); Avatar.draw(g, names.get(i), (int) cx - av / 2, (int) (cy + dy) - 6, av); }
                g.text(f, "BOOM", (int) cx - 11, (int) cy - 12, Ui.alpha(0xFFFF8030, Math.max(0f, 1f - fall * 0.6f)), true);
            } else {
                int rh = 16;
                box(g, cx - 3, cy - rh / 2f, cx + 3, cy + rh / 2f, 0xFFE8E8F0);
                for (int k = 0; k < 4; k++) box(g, cx - 1 - (3 - k), cy - rh / 2f - 4 + k, cx + 2 + (3 - k), cy - rh / 2f - 3 + k, 0xFFE03030);
                box(g, cx - 6, cy + rh / 2f - 4, cx - 3, cy + rh / 2f + 2, 0xFFE03030);
                box(g, cx + 3, cy + rh / 2f - 4, cx + 6, cy + rh / 2f + 2, 0xFFE03030);
                Avatar.draw(g, names.get(i), (int) cx - av / 2, (int) cy - av / 2, av);
                if (lt > 0 && lt < ta[i] && ((int) (t * 45)) % 2 == 0) fx.add(cx, cy + rh / 2f + 2, 1, 0xFFFFA030, 55);
                if (lt > ta[i]) { for (int k = 0; k < 6; k++) { int ww = 7 - Math.abs(k - 3) * 2; if (ww > 0) g.fill((int) cx - ww, (int) cy - 14 - k, (int) cx + ww, (int) cy - 13 - k, 0xFFFFFFFF); } }
            }
            if (lt > 0) {
                String ds = Math.round(a * 1000) + "m";
                g.text(f, ds, (int) cx - f.width(ds) / 2, (int) Math.max(y + 4, cy - 28), i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
            }
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(x + 10 + (winner + 0.5f) * slotW, y + 30, x, y, w);
        fx.draw(g);
    }
}
