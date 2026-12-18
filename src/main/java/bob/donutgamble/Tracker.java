package bob.donutgamble;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Reads the balance from the sidebar and keeps the earnings-of-the-day numbers. No tax logic. */
public final class Tracker {
    private Tracker() {}

    public static long balance = -1L;
    public static long pillUntil = 0L;
    public static final List<String> sidebarLines = new ArrayList<>();

    private static Pattern sidebarPattern;
    private static String sidebarPatternSrc = "";

    public static boolean onDonutSmp(Minecraft mc) {
        try {
            if (mc.level == null) return false;
            var data = mc.getCurrentServer();
            return data != null && data.ip != null && data.ip.toLowerCase().contains("donutsmp");
        } catch (Throwable t) {
            return false;
        }
    }

    public static void showPill(long ms) {
        pillUntil = Math.max(pillUntil, System.currentTimeMillis() + ms);
    }

    public static boolean pillVisible() {
        return Cfg.get().pillAlwaysOn || System.currentTimeMillis() < pillUntil;
    }

    public static long earned() {
        Cfg c = Cfg.get();
        if (balance < 0 || c.dayStart < 0) return 0L;
        return balance - c.dayStart;
    }

    public static void resetDay() {
        Cfg c = Cfg.get();
        c.dayKey = LocalDate.now().toString();
        c.dayStart = balance >= 0 ? balance : -1L;
        Cfg.save();
    }

    private static Pattern pattern() {
        String src = Cfg.get().sidebarRegex;
        if (sidebarPattern == null || !src.equals(sidebarPatternSrc)) {
            try {
                sidebarPattern = Pattern.compile(src);
            } catch (Exception e) {
                sidebarPattern = Pattern.compile("(?!)");
            }
            sidebarPatternSrc = src;
        }
        return sidebarPattern;
    }

    /** Called every client tick while connected. */
    public static void tick(Minecraft mc) {
        readSidebar(mc);
        long found = -1L;
        Pattern p = pattern();
        for (String line : sidebarLines) {
            Matcher m = p.matcher(line);
            if (m.find()) {
                String unit = m.groupCount() >= 2 && m.group(2) != null ? m.group(2) : "";
                long v = Money.parse(m.group(1), unit);
                if (v >= 0) { found = v; break; }
            }
        }
        if (found < 0) return;
        long prev = balance;
        balance = found;
        Cfg c = Cfg.get();
        String today = LocalDate.now().toString();
        if (!today.equals(c.dayKey) || c.dayStart < 0) {
            c.dayKey = today;
            c.dayStart = balance;
            Cfg.save();
        }
        if (prev >= 0 && prev != balance) showPill(5000L);
    }

    private static void readSidebar(Minecraft mc) {
        sidebarLines.clear();
        try {
            if (mc.level == null) return;
            Scoreboard sb = mc.level.getScoreboard();
            Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (obj == null) return;
            sidebarLines.add(obj.getDisplayName().getString());
            for (var e : sb.listPlayerScores(obj)) {
                String owner = e.owner();
                Component base = e.display() != null ? e.display() : Component.literal(owner);
                Component full = PlayerTeam.formatNameForTeam(sb.getPlayersTeam(owner), base);
                sidebarLines.add(full.getString());
            }
        } catch (Throwable t) {
            // leave the list as it is
        }
    }
}
