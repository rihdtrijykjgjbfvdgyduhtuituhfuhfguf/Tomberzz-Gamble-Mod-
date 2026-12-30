package com.tomberzz.gamble;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/** Decides whether we are on DonutSMP. */
public final class Tracker {
    private Tracker() {}

    public static boolean onDonutSmp(Minecraft mc) {
        if (mc.level == null) return false;
        if (!Cfg.I.donutOnly) return true;
        ServerData s = mc.getCurrentServer();
        return s != null && s.ip.toLowerCase(Locale.ROOT).contains("donutsmp");
    }
}
