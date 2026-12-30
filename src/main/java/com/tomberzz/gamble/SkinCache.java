package com.tomberzz.gamble;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/** Downloads a player's face (8x8 pixels) by name in the background, so faces show even when the tab list is empty. */
public final class SkinCache {
    private static final Map<String, int[]> faces = new ConcurrentHashMap<>();
    private static final Map<String, Long> tried = new ConcurrentHashMap<>();
    private static volatile HttpClient client;

    private SkinCache() {}

    /** Returns 64 ARGB pixels (8x8) or null while it is still loading / unavailable. */
    public static int[] get(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_]{1,16}")) return null;
        String key = name.toLowerCase(Locale.ROOT);
        int[] px = faces.get(key);
        if (px != null) return px;
        long now = System.currentTimeMillis();
        Long t = tried.get(key);
        if (t == null || now - t > 60_000L) {
            tried.put(key, now);
            fetch(name, key);
        }
        return null;
    }

    private static void fetch(String name, String key) {
        Thread th = new Thread(() -> {
            try {
                if (client == null) client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
                String[] urls = {"https://minotar.net/helm/" + name + "/64.png", "https://mc-heads.net/avatar/" + name + "/64"};
                for (String url : urls) {
                    try {
                        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(6))
                                .header("User-Agent", "TomberzzGambleMod").GET().build();
                        HttpResponse<InputStream> res = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
                        if (res.statusCode() != 200) continue;
                        BufferedImage img = ImageIO.read(res.body());
                        if (img == null) continue;
                        int[] px = new int[64];
                        int sw = img.getWidth(), sh = img.getHeight();
                        for (int y = 0; y < 8; y++)
                            for (int x = 0; x < 8; x++)
                                px[y * 8 + x] = 0xFF000000 | (img.getRGB((int) ((x + 0.5) * sw / 8), (int) ((y + 0.5) * sh / 8)) & 0xFFFFFF);
                        faces.put(key, px);
                        return;
                    } catch (Exception ignored) { }
                }
            } catch (Exception ignored) { }
        }, "tomberzz-skin");
        th.setDaemon(true);
        th.start();
    }
}
