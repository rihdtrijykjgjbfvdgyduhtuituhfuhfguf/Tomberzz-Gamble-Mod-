package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Tiny particle system for the minigames. Coordinates are screen pixels. */
public final class Burst {
    private static final class P { float x, y, vx, vy, life, max, size, grav; int color; }

    private final List<P> ps = new ArrayList<>();
    private final Random r = new Random();

    public void add(float x, float y, int n, int color, float speed) {
        for (int i = 0; i < n; i++) {
            P p = new P();
            double a = r.nextDouble() * Math.PI * 2;
            float s = speed * (0.3f + r.nextFloat() * 0.9f);
            p.x = x; p.y = y; p.vx = (float) Math.cos(a) * s; p.vy = (float) Math.sin(a) * s - speed * 0.25f;
            p.life = p.max = 0.6f + r.nextFloat() * 0.9f;
            p.size = 1 + r.nextInt(3);
            p.grav = 140;
            p.color = color;
            ps.add(p);
        }
    }

    public void confetti(float x, float y, float width, int n) {
        for (int i = 0; i < n; i++) {
            P p = new P();
            p.x = x + r.nextFloat() * width; p.y = y - r.nextFloat() * 20;
            p.vx = (r.nextFloat() - 0.5f) * 60; p.vy = 20 + r.nextFloat() * 80;
            p.life = p.max = 2f + r.nextFloat() * 1.5f;
            p.size = 2 + r.nextInt(2);
            p.grav = 30;
            p.color = Ui.rainbow(r.nextFloat());
            ps.add(p);
        }
    }

    public void update(float dt) {
        for (int i = ps.size() - 1; i >= 0; i--) {
            P p = ps.get(i);
            p.life -= dt;
            if (p.life <= 0) { ps.remove(i); continue; }
            p.x += p.vx * dt; p.y += p.vy * dt; p.vy += p.grav * dt;
        }
    }

    public void draw(GuiGraphicsExtractor g) {
        for (P p : ps) {
            int s = (int) p.size;
            g.fill((int) p.x, (int) p.y, (int) p.x + s, (int) p.y + s, Ui.alpha(p.color, Ui.clamp(p.life / p.max * 1.6f, 0, 1)));
        }
    }

    public boolean busy() { return !ps.isEmpty(); }
}
