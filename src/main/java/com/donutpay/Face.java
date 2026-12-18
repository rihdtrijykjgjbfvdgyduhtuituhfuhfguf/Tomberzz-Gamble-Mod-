// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Iterator;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.Minecraft;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.net.URI;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Set;
import java.util.Map;

final class Face
{
    private static final Map<String, int[]> WEB;
    private static final Set<String> REQUESTED;
    private static final int[] DEFAULT;
    
    private Face() {
    }
    
    static void draw(final GuiGraphicsExtractor g, final String name, final int x, final int y, final int size) {
        final PlayerSkin skin = vanillaSkin(name);
        if (skin != null) {
            PlayerFaceExtractor.extractRenderState(g, skin, x, y, size);
            return;
        }
        final int[] px = Face.WEB.get(name.toLowerCase());
        drawPixels(g, (px != null) ? px : Face.DEFAULT, x, y, size);
    }
    
    static void prefetch(final String name) {
        if (!DonutPayConfig.get().webSkins) {
            return;
        }
        if (name.startsWith(".") || name.equals("ExamplePlayer")) {
            return;
        }
        final String key = name.toLowerCase();
        if (!Face.REQUESTED.add(key)) {
            return;
        }
        final Thread t = new Thread(() -> download(name, key), "DonutPay-skin");
        t.setDaemon(true);
        t.start();
    }
    
    private static void download(final String name, final String key) {
        try {
            final String url = "https://minotar.net/skin/" + URLEncoder.encode(name, StandardCharsets.UTF_8) + ".png";
            final HttpURLConnection c = (HttpURLConnection)URI.create(url).toURL().openConnection();
            c.setConnectTimeout(4000);
            c.setReadTimeout(4000);
            c.setRequestProperty("User-Agent", "EhxysDonutSMPMod");
            try (final InputStream in = c.getInputStream()) {
                final BufferedImage img = ImageIO.read(in);
                if (img == null || img.getWidth() < 48 || img.getHeight() < 16) {
                    if (in != null) {
                        in.close();
                    }
                    return;
                }
                final int[] out = new int[64];
                for (int py = 0; py < 8; ++py) {
                    for (int px = 0; px < 8; ++px) {
                        final int base = img.getRGB(8 + px, 8 + py) | 0xFF000000;
                        final int hat = img.getRGB(40 + px, 8 + py);
                        out[py * 8 + px] = ((hat >>> 24 > 127) ? (hat | 0xFF000000) : base);
                    }
                }
                Face.WEB.put(key, out);
            }
        }
        catch (final Throwable t2) {}
    }
    
    private static void drawPixels(final GuiGraphicsExtractor g, final int[] px, final int x, final int y, final int size) {
        for (int j = 0; j < 8; ++j) {
            for (int i = 0; i < 8; ++i) {
                g.fill(x + i * size / 8, y + j * size / 8, x + (i + 1) * size / 8, y + (j + 1) * size / 8, px[j * 8 + i]);
            }
        }
    }
    
    private static PlayerSkin vanillaSkin(final String name) {
        try {
            final Minecraft mc = Minecraft.getInstance();
            final ClientPacketListener conn = mc.getConnection();
            if (conn != null) {
                PlayerInfo info = conn.getPlayerInfo(name);
                if (info == null && name.startsWith(".")) {
                    info = conn.getPlayerInfo(name.substring(1));
                }
                if (info == null) {
                    for (final PlayerInfo pi : conn.getOnlinePlayers()) {
                        if (pi.getProfile().name().equalsIgnoreCase(name)) {
                            info = pi;
                            break;
                        }
                    }
                }
                if (info != null) {
                    return info.getSkin();
                }
            }
            if (mc.level != null) {
                for (final AbstractClientPlayer p : mc.level.players()) {
                    if (p.getName().getString().equalsIgnoreCase(name)) {
                        return p.getSkin();
                    }
                }
            }
        }
        catch (final RuntimeException ex) {}
        return null;
    }
    
    private static int[] defaultFace() {
        final int[] f = new int[64];
        final int hair = -11914462;
        final int skin = -3564940;
        final int dark = -7644612;
        for (int i = 0; i < 64; ++i) {
            f[i] = ((i < 16) ? hair : skin);
        }
        f[23] = (f[16] = hair);
        f[33] = -1;
        f[37] = (f[34] = -12890208);
        f[38] = -1;
        for (int i = 2; i <= 5; ++i) {
            f[48 + i] = dark;
        }
        return f;
    }
    
    static {
        WEB = new ConcurrentHashMap<String, int[]>();
        REQUESTED = ConcurrentHashMap.newKeySet();
        DEFAULT = defaultFace();
    }
}
