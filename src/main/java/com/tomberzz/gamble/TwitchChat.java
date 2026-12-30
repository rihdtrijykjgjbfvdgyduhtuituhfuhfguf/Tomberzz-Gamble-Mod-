package com.tomberzz.gamble;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

/** Read-only, anonymous Twitch chat over the IRC websocket. Messages are queued and read on the game thread. */
public final class TwitchChat {
    public enum State { OFF, CONNECTING, CONNECTED, FAILED }

    private static final String ENDPOINT = "wss://irc-ws.chat.twitch.tv:443";
    private static final ConcurrentLinkedQueue<String[]> inbox = new ConcurrentLinkedQueue<>();
    private static volatile State state = State.OFF;
    private static volatile String channel = "";
    private static volatile long lastHeard;
    private static volatile WebSocket socket;
    private static volatile int generation;

    private TwitchChat() {}

    public static State state() { return state; }
    public static String channel() { return channel; }
    public static long lastHeard() { return lastHeard; }

    public static String normalize(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.ROOT);
        int slash = s.lastIndexOf('/');
        if (slash >= 0) s = s.substring(slash + 1);
        if (s.startsWith("#")) s = s.substring(1);
        return s.matches("[a-z0-9_]{3,25}") ? s : "";
    }

    /** Next chat line as {user, text}, or null. */
    public static String[] poll() { return inbox.poll(); }

    public static void connect(String raw) {
        disconnect();
        String ch = normalize(raw);
        if (ch.isEmpty()) { state = State.FAILED; return; }
        channel = ch;
        state = State.CONNECTING;
        open(++generation, 0);
    }

    public static void disconnect() {
        generation++;
        WebSocket w = socket;
        socket = null;
        if (w != null) { try { w.abort(); } catch (Exception ignored) { } }
        state = State.OFF;
    }

    private static void open(int gen, int attempt) {
        try {
            HttpClient.newHttpClient().newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(8))
                    .buildAsync(URI.create(ENDPOINT), new Listener(gen))
                    .whenComplete((w, err) -> {
                        if (gen != generation) { if (w != null) { try { w.abort(); } catch (Exception ignored) { } } return; }
                        if (err != null || w == null) retry(gen, attempt);
                        else socket = w;
                    });
        } catch (Exception e) {
            retry(gen, attempt);
        }
    }

    private static void retry(int gen, int attempt) {
        if (gen != generation) return;
        if (attempt >= 4) { state = State.FAILED; return; }
        state = State.CONNECTING;
        CompletableFuture.delayedExecutor(2 + attempt * 2L, TimeUnit.SECONDS).execute(() -> { if (gen == generation) open(gen, attempt + 1); });
    }

    private static final class Listener implements WebSocket.Listener {
        private final int gen;
        private final StringBuilder buf = new StringBuilder();

        Listener(int gen) { this.gen = gen; }

        @Override
        public void onOpen(WebSocket w) {
            w.sendText("PASS SCHMOOPIIE", true);
            w.sendText("NICK justinfan" + (10000 + (int) (Math.random() * 80000)), true);
            w.sendText("JOIN #" + channel, true);
            w.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket w, CharSequence data, boolean last) {
            buf.append(data);
            if (last) {
                String all = buf.toString();
                buf.setLength(0);
                if (gen == generation) for (String line : all.split("\r?\n")) handle(w, line);
            }
            w.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket w, int code, String reason) {
            if (gen == generation) retry(gen, 0);
            return null;
        }

        @Override
        public void onError(WebSocket w, Throwable error) {
            if (gen == generation) retry(gen, 0);
        }
    }

    private static void handle(WebSocket w, String line) {
        if (line.isEmpty()) return;
        if (line.startsWith("PING")) { w.sendText("PONG :tmi.twitch.tv", true); return; }
        String l = line;
        if (l.startsWith("@")) { int sp = l.indexOf(' '); if (sp > 0) l = l.substring(sp + 1); }
        if (l.contains(" 001 ") || l.contains(" 366 ") || l.contains(" JOIN #")) state = State.CONNECTED;
        int pm = l.indexOf(" PRIVMSG #");
        if (pm > 0 && l.startsWith(":")) {
            int bang = l.indexOf('!');
            int colon = l.indexOf(" :", pm);
            if (bang > 0 && colon > 0) {
                String user = l.substring(1, bang);
                String text = l.substring(colon + 2);
                state = State.CONNECTED;
                lastHeard = System.currentTimeMillis();
                if (inbox.size() < 2000) inbox.add(new String[]{user, text});
            }
        }
    }
}
