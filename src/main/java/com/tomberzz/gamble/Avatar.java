package com.tomberzz.gamble;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A player head: the real skin when the player is online, otherwise a unique pixel-art face made from the name. */
public final class Avatar {
    private static final int[] SKIN = {0xFFF1C27D, 0xFFE0AC69, 0xFFC68642, 0xFF8D5524, 0xFFFFDBAC, 0xFFB5835A};
    private static final int[] HAIR = {0xFF2B1B0E, 0xFF5A3825, 0xFFD9B44A, 0xFF1A1A1A, 0xFFB04A2A, 0xFF7A7A7A, 0xFF3B5BA5, 0xFF8E44AD};
    private static final int[] EYE = {0xFF3B6FE0, 0xFF3FA34D, 0xFF6B4A2B, 0xFF7A7A8A};

    private Avatar() {}

    public static void draw(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        if (Face.draw(g, name, x, y, size)) return;
        int[] real = SkinCache.get(name);
        if (real != null) {
            int cell = Math.max(1, size / 8);
            int rx = x + (size - cell * 8) / 2, ry = y + (size - cell * 8) / 2;
            for (int cy = 0; cy < 8; cy++)
                for (int cx = 0; cx < 8; cx++)
                    g.fill(rx + cx * cell, ry + cy * cell, rx + (cx + 1) * cell, ry + (cy + 1) * cell, real[cy * 8 + cx]);
            return;
        }
        int h = name.toLowerCase(Locale.ROOT).hashCode() & 0x7FFFFFFF;
        int skin = SKIN[h % SKIN.length];
        int hair = HAIR[(h / 7) % HAIR.length];
        int eye = EYE[(h / 53) % EYE.length];
        int style = (h / 211) % 3;
        int px = Math.max(1, size / 8);
        int ox = x + (size - px * 8) / 2, oy = y + (size - px * 8) / 2;
        g.fill(ox, oy, ox + px * 8, oy + px * 8, skin);
        g.fill(ox, oy, ox + px * 8, oy + px * 2, hair);
        if (style >= 1) { g.fill(ox, oy + px * 2, ox + px, oy + px * 4, hair); g.fill(ox + px * 7, oy + px * 2, ox + px * 8, oy + px * 4, hair); }
        if (style == 2) { g.fill(ox, oy + px * 4, ox + px, oy + px * 6, hair); g.fill(ox + px * 7, oy + px * 4, ox + px * 8, oy + px * 6, hair); }
        g.fill(ox + px, oy + px * 4, ox + px * 2, oy + px * 5, 0xFFFFFFFF);
        g.fill(ox + px * 2, oy + px * 4, ox + px * 3, oy + px * 5, eye);
        g.fill(ox + px * 5, oy + px * 4, ox + px * 6, oy + px * 5, eye);
        g.fill(ox + px * 6, oy + px * 4, ox + px * 7, oy + px * 5, 0xFFFFFFFF);
        g.fill(ox + px * 3, oy + px * 6, ox + px * 5, oy + px * 7, Ui.mix(skin, 0xFF000000, 0.35f));
    }
}
