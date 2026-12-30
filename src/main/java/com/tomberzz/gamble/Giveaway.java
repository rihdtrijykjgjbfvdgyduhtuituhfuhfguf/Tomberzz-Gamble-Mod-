package com.tomberzz.gamble;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

/** The giveaway itself: who joined (from Twitch chat or by hand), the entry timer, and drawing winners. */
public final class Giveaway {
    public enum State { IDLE, OPEN, PLAYING, DONE }

    public static final class Entry {
        public final String twitch;
        public String ign;
        Entry(String twitch, String ign) { this.twitch = twitch; this.ign = ign; }
    }

    public static State state = State.IDLE;
    public static long endsAt;
    public static final Map<String, Entry> entries = new LinkedHashMap<>(); // key = twitch name (lower case)
    public static final List<String> winners = new ArrayList<>();
    public static final List<String> log = new ArrayList<>();
    public static final SecureRandom RNG = new SecureRandom();

    private static final Pattern IGN = Pattern.compile("[A-Za-z0-9_.]{3,16}");
    private static final String[] FAKE = {"PixelPanda", "NoodleKnight", "Zephyr_X", "CosmicCarrot", "DrDonutt", "ToastyTom",
            "BlockBandit", "LlamaLord", "SneakyPotato", "VoidWalker", "CrimsonFox", "HoneyBadger7", "LunaTick", "GigaGoblin",
            "MossyBoots", "TNT_Tina", "ObsidianOwl", "WaffleWizard", "RedstoneRex", "FrostyFinn", "AmberAxe", "QuartzQueen",
            "BedrockBen", "CreeperCora"};
    private static long nextFake;
    private static int fakeIdx;
    private static int announcedMin = -1;

    private Giveaway() {}

    private static void log(String s) {
        log.add(s);
        while (log.size() > 8) log.remove(0);
    }

    public static String command() { return "!" + Cfg.I.gwWord.trim().toLowerCase(Locale.ROOT); }
    public static String how() { return command() + " IGN"; }

    public static List<String> igns() {
        List<String> out = new ArrayList<>();
        for (Entry e : entries.values()) out.add(e.ign);
        return out;
    }

    public static int secondsLeft() {
        return endsAt <= 0 ? -1 : (int) Math.max(0, (endsAt - System.currentTimeMillis() + 999) / 1000);
    }

    public static void startEntries() {
        entries.clear();
        winners.clear();
        log.clear();
        state = State.OPEN;
        float secs = Cfg.I.gwSeconds;
        endsAt = secs > 0 ? System.currentTimeMillis() + (long) (secs * 1000) : 0;
        nextFake = System.currentTimeMillis() + 800;
        if (Cfg.I.gwAutoConnect && TwitchChat.state() == TwitchChat.State.OFF) TwitchChat.connect(Cfg.I.gwChannel);
        log("Entries are open! Type " + how());
        Fx.toast("Giveaway open: type " + how());
    }

    public static void reset() {
        state = State.IDLE;
        entries.clear();
        winners.clear();
        log.clear();
        endsAt = 0;
    }

    private static String cleanIgn(String raw) { return raw.replaceAll("[\"'<>@,;:()\\[\\]]", "").trim(); }

    /** Handles one chat line. Returns true if it was an entry that was accepted. */
    public static boolean onChat(String user, String text) {
        if (state != State.OPEN) return false;
        String[] parts = text.trim().split("\\s+");
        if (parts.length < 2 || !parts[0].equalsIgnoreCase(command())) return false;
        String ign = cleanIgn(parts[1]);
        Cfg c = Cfg.I;
        if (c.gwCheckIgn && !IGN.matcher(ign).matches()) { log(user + ": '" + ign + "' is not a valid IGN"); return false; }
        if (ign.isEmpty()) return false;
        String key = user.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Entry> e : entries.entrySet())
            if (e.getValue().ign.equalsIgnoreCase(ign) && !e.getKey().equals(key)) { log(user + ": " + ign + " is already in"); return false; }
        Entry cur = entries.get(key);
        if (cur != null) {
            if (!c.gwAllowChange || cur.ign.equalsIgnoreCase(ign)) return false;
            cur.ign = ign;
            log(user + " changed IGN to " + ign);
            return true;
        }
        entries.put(key, new Entry(user, ign));
        log(user + " joined as " + ign);
        Face.remember(ign);
        return true;
    }

    /** Host adds a player by hand. Returns an error text or null. */
    public static String addManual(String ign) {
        String s = cleanIgn(ign);
        if (Cfg.I.gwCheckIgn && !IGN.matcher(s).matches()) return "Not a valid IGN";
        for (Entry e : entries.values()) if (e.ign.equalsIgnoreCase(s)) return "Already in";
        entries.put("hand:" + s.toLowerCase(Locale.ROOT), new Entry("(host)", s));
        log("Host added " + s);
        return null;
    }

    public static void remove(String ign) {
        entries.values().removeIf(e -> e.ign.equalsIgnoreCase(ign));
    }

    public static void tick() {
        String[] m;
        while ((m = TwitchChat.poll()) != null) onChat(m[0], m[1]);
        if (state != State.OPEN) return;
        long now = System.currentTimeMillis();
        if (Cfg.I.gwTestViewers && now >= nextFake) {
            nextFake = now + 500 + RNG.nextInt(900);
            String name = FAKE[fakeIdx % FAKE.length] + (fakeIdx >= FAKE.length ? (fakeIdx / FAKE.length) : "");
            onChat("viewer" + fakeIdx, command() + " " + name);
            fakeIdx++;
        }
        if (endsAt > 0 && now >= endsAt) drawNow();
    }

    /** Close entries and run the minigame. */
    public static void drawNow() {
        if (state != State.OPEN) return;
        if (entries.isEmpty()) { state = State.DONE; log("Nobody joined"); Fx.toast("Nobody joined the giveaway"); return; }
        state = State.PLAYING;
        play(igns(), Games.byId(Cfg.I.gwGame), Math.max(1, Math.round(Cfg.I.gwWinners)), false);
    }

    public static void play(List<String> pool, GameDef def, int winnerCount, boolean test) {
        Minecraft.getInstance().setScreenAndShow(new GiveawayPlayScreen(GiveawayScreen.last, pool, def, winnerCount, test));
    }

    public static void testGame(GameDef def) {
        List<String> pool = new ArrayList<>();
        for (int i = 0; i < 12; i++) pool.add(FAKE[i]);
        play(pool, def, 1, true);
    }

    static void finished(List<String> won, boolean test) {
        if (test) return;
        winners.clear();
        winners.addAll(won);
        state = State.DONE;
    }

    public static List<String> fakeNames(int n) {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < n; i++) l.add(FAKE[i % FAKE.length]);
        return l;
    }
}
