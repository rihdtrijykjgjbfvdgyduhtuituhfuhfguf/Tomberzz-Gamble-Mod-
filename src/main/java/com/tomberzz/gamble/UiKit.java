package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small helper for screens: hover animation, press animation and click hit-testing for themed buttons. */
final class UiKit {
    interface Click { void run(); }

    private record Hit(int x, int y, int w, int h, Click c) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private final Map<String, Long> pressed = new HashMap<>();

    void clear() { hits.clear(); }

    float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 9f, 0, 1);
        hov.put(id, v);
        return v;
    }

    float press(String id) {
        Long t = pressed.get(id);
        return t == null ? 0f : Ui.clamp(1f - (System.nanoTime() - t) / 1.4e8f, 0, 1);
    }

    void button(GuiGraphicsExtractor g, Font f, String id, int x, int y, int w, int h, String label, int tint,
                int mx, int my, float dt, float alpha, Click click) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        Ui.button(g, f, x, y, w, h, label, Ui.theme(tint), hv, press(id), alpha);
        hits.add(new Hit(x, y, w, h, () -> { pressed.put(id, System.nanoTime()); click.run(); }));
    }

    /** A clickable zone with no drawing (rows, toggles). */
    void zone(int x, int y, int w, int h, Click click) { hits.add(new Hit(x, y, w, h, click)); }

    boolean click(double mx, double my) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(mx, my)) { h.c.run(); return true; }
        }
        return false;
    }
}
