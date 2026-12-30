package com.tomberzz.gamble;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;

/** Draws a player's real skin face (from the tab list) with a remembered fallback. */
public final class Face {
    private static final Map<String, PlayerSkin> seen = new HashMap<>();

    private Face() {}

    private static PlayerSkin lookup(String name) {
        try {
            ClientPacketListener conn = Minecraft.getInstance().getConnection();
            if (conn == null) return null;
            PlayerInfo info = conn.getPlayerInfo(name);
            return info == null ? null : info.getSkin();
        } catch (Exception e) {
            return null;
        }
    }

    /** Call when a player shows up (e.g. they paid you) so the face still works if they log off. */
    public static void remember(String name) {
        SkinCache.get(name);
        PlayerSkin s = lookup(name);
        if (s != null) {
            if (seen.size() > 64) seen.clear();
            seen.put(name, s);
        }
    }

    /** Returns false when no skin is known; the caller then draws its own placeholder. */
    public static boolean draw(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        try {
            PlayerSkin s = lookup(name);
            if (s == null) s = seen.get(name);
            if (s == null) return false;
            PlayerFaceExtractor.extractRenderState(g, s, x, y, size);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
