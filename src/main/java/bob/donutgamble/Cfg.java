package bob.donutgamble;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Saved settings. Fields are public so the menu can edit them directly. */
public final class Cfg {
    // Regexes (guesses, editable in config/donutgamble.json)
    public String sidebarRegex = "(?i)(?:money|balance|bal)\\D{0,8}\\$?\\s*([\\d,]*\\.?\\d+)\\s*([kmbt]?)";
    public String paidRegex = "^([.\\w]{1,32}) paid you \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";

    // Earnings pill
    public boolean pillAlwaysOn = false;
    public String dayKey = "";
    public long dayStart = -1L;

    // Auction settings
    public String auctionItem = "diamond";
    public long auctionMinBid = 1_000_000L;
    public int auctionSeconds = 60;
    public int auctionCount = 1;
    public boolean addUpBids = true;
    public boolean antiSnipe = true;
    public int antiSnipeSeconds = 10;

    // Look
    public int pillBg = 0xFF101418;
    public int pillText = 0xFFFFFFFF;
    public int positive = 0xFF4ADE80;
    public int negative = 0xFFF87171;
    public int panelBg = 0xFF14181F;
    public int panelAccent = 0xFFFFB347;
    public int snipeColor = 0xFFFF3B3B;
    public float pillOpacity = 0.85f;
    public float panelOpacity = 0.85f;

    // Layout: positions are fractions of the screen, sizes are scale factors
    public float pillX = 0.01f, pillY = 0.02f, pillScale = 1.0f;
    public float panelX = 0.72f, panelY = 0.15f, panelScale = 1.0f;
    public float toastX = 0.35f, toastY = 0.08f, toastScale = 1.0f;

    public boolean debug = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Cfg inst = new Cfg();

    public static Cfg get() { return inst; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutgamble.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (Reader r = Files.newBufferedReader(f)) {
                    Cfg c = GSON.fromJson(r, Cfg.class);
                    if (c != null) inst = c;
                }
            }
        } catch (Exception e) {
            System.err.println("[Donut Gamble] Could not read config: " + e);
        }
        save();
    }

    public static void save() {
        try {
            try (Writer w = Files.newBufferedWriter(file())) {
                GSON.toJson(inst, w);
            }
        } catch (Exception e) {
            System.err.println("[Donut Gamble] Could not save config: " + e);
        }
    }
}
