package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Defines every page and option shown in the settings screen. */
public final class Settings {
    public record Page(String name, int color, String subtitle, Opt[] opts) {}

    private static final String[] THEMES = {"midnight", "royal", "ocean", "sunset", "forest", "ink", "custom"};
    private static final String[] BG = {"glass", "gradient", "solid", "aurora"};
    private static final String[] PARTICLES = {"none", "dots", "stars", "snow", "embers"};
    private static final String[] INTRO = {"none", "fade", "pop", "slide"};
    private static final String[] HEADER = {"plain", "rainbow", "wave"};
    private static final String[] PRESETS = {"top", "center", "bottom", "topleft", "topright", "custom"};
    private static final String[] PRESET_NAMES = {"Top", "Center", "Bottom", "Top left", "Top right", "Custom"};
    private static final String[] STYLES = {"theme", "classic", "neon", "minimal", "gradient"};
    private static final String[] ANIM_IN = {"pop", "slide", "drop", "zoom", "fade", "bounce"};
    private static final String[] ANIM_OUT = {"fade", "slide", "shrink", "none"};
    private static final String[] IDLE = {"none", "pulse", "float", "wobble"};
    private static final String[] CONF_FROM = {"top", "center", "sides"};
    private static final String[] SHAPES = {"sphere", "ring", "star"};
    private static final String[] WHERE = {"around", "top", "center"};
    private static final String[] FWCOL = {"rainbow", "gold", "custom"};
    private static final String[] SELL_MODES = {"largest", "all"};
    private static final String[] SELL_NAMES = {"Largest line only", "Every line"};

    private Settings() {}

    private static String[] cap(String[] v) {
        String[] o = new String[v.length];
        for (int i = 0; i < v.length; i++) o[i] = v[i].substring(0, 1).toUpperCase() + v[i].substring(1);
        return o;
    }

    private static Opt cyc(String label, String field, String[] v) { return Opt.cycle(label, field, v, cap(v)); }
    private static Opt pct(String label, String field, double min, double max) { return Opt.step(label, field, min, max, 0.05, "%.0f%%", 100); }
    private static Opt size(String label, String field) { return Opt.step(label, field, 0.5, 3, 0.1, "%.1fx"); }
    private static Runnable test(Runnable r) { return () -> SettingsScreen.testAndReturn(r); }

    private static long testAmount() { return Math.max(Cfg.I.popupMin, 1_000_000_000L); }

    public static void applyTheme() {
        Cfg c = Cfg.I;
        boolean known = true;
        switch (c.uiTheme) {
            case "midnight" -> { c.uiAccent = 0xFFFFFFFF; c.uiBgTop = 0xFF9E9E9E; c.uiBgBottom = 0xFF000000; }
            case "royal" -> { c.uiAccent = 0xFFFFC400; c.uiBgTop = 0xFF0B0B18; c.uiBgBottom = 0xFF1B1033; }
            case "ocean" -> { c.uiAccent = 0xFF4DD2FF; c.uiBgTop = 0xFF06141F; c.uiBgBottom = 0xFF0B3050; }
            case "sunset" -> { c.uiAccent = 0xFFFF6B6B; c.uiBgTop = 0xFF1F0B14; c.uiBgBottom = 0xFF40152B; }
            case "forest" -> { c.uiAccent = 0xFF4ADE80; c.uiBgTop = 0xFF08140C; c.uiBgBottom = 0xFF123320; }
            case "ink" -> { c.uiAccent = 0xFFFFFFFF; c.uiBgTop = 0xFF111111; c.uiBgBottom = 0xFF000000; }
            default -> known = false;
        }
        if (known) {
            c.uiBgStyle = "glass";
            c.uiParticleStyle = c.uiTheme.equals("ink") ? "none" : "stars";
            c.uiParticleCount = 40;
        }
    }

    public static List<Page> pages() {
        List<Page> p = new ArrayList<>();

        p.add(new Page("Quick actions", 0xFF8A93A8, "One-click buttons for everything", new Opt[]{
                Opt.button("Open auction menu", () -> Minecraft.getInstance().setScreenAndShow(new AuctionScreen(SettingsScreen.last))),
                Opt.button("Open giveaway menu", () -> Minecraft.getInstance().setScreenAndShow(new GiveawayScreen(SettingsScreen.last))),
                Opt.button("Move HUDs", () -> Minecraft.getInstance().setScreenAndShow(new HudEditorScreen(SettingsScreen.last))),
                Opt.button("Pause / resume profit", Profit::togglePause),
                Opt.button("Reset profit", Profit::resetProfit),
                Opt.button("Reset tax lost", Profit::resetTax),
                Opt.button("Win  (+1 streak)", Streak::win),
                Opt.button("Lose  (-1 streak)", Streak::loss),
                Opt.button("Reset streak to 0", Streak::reset),
                Opt.button("Start auction", Settings::startAuction),
                Opt.button("Stop auction", () -> { AuctionState.stop(); Fx.toast("Auction stopped"); }),
                Opt.button("Show / hide profit HUD", () -> { Cfg.I.profitEnabled = !Cfg.I.profitEnabled; Cfg.save(); }),
                Opt.button("Show / hide popup", () -> { Cfg.I.popupEnabled = !Cfg.I.popupEnabled; Cfg.save(); }),
                Opt.button("Test popup", test(() -> PaymentPopup.test(testAmount()))),
                Opt.button("Test big popup", test(() -> PaymentPopup.test(testAmount() * 25))),
                Opt.button("Start giveaway entries", Giveaway::startEntries),
                Opt.button("Draw giveaway now", Giveaway::drawNow),
        }));

        p.add(new Page("Menu look", 0xFF8A93A8, "Theme, colors, animations of this menu", new Opt[]{
                cyc("Theme", "uiTheme", THEMES).then(Settings::applyTheme), cyc("Background", "uiBgStyle", BG),
                Opt.color("Top color", "uiBgTop"), Opt.color("Bottom color", "uiBgBottom"),
                Opt.color("Accent", "uiAccent"), Opt.step("Brightness", "uiBrightness", -0.5, 0.5, 0.05, "%+.0f%%", 100),
                pct("Opacity", "uiBgOpacity", 0.2, 1),
                pct("Dim game", "uiDim", 0, 0.9), cyc("Open animation", "uiIntro", INTRO),
                Opt.step("Anim speed", "uiSpeed", 0.5, 3, 0.1, "%.0f%%", 100), cyc("Particles", "uiParticleStyle", PARTICLES),
                Opt.step("Particle count", "uiParticleCount", 0, 200, 10, "%.0f"), cyc("Title style", "uiHeaderStyle", HEADER),
                Opt.toggle("Rainbow line", "uiRainbowLine"), Opt.toggle("Rainbow accent", "uiRainbow"),
                Opt.toggle("Glow border", "uiGlowBorder"), Opt.toggle("Rainbow border", "uiBorderRainbow"),
                Opt.toggle("Hover glow", "uiHoverGlow"), Opt.toggle("Shine on hover", "uiShine"),
                Opt.toggle("Scanlines", "uiScanlines"), pct("Card strength", "uiCardOpacity", 0.1, 1),
        }));

        p.add(new Page("Chat", 0xFF4C8C3A, "Colors for payment messages in chat", new Opt[]{
                Opt.toggle("Chat colors", "chatColors"), Opt.color("Name", "nameColor"),
                Opt.color("Received $", "receivedColor"), Opt.color("Sent $", "sentColor"),
                Opt.toggle("Bold names", "nameBold"), Opt.toggle("Bold amounts", "amountBold"),
                Opt.toggle("Color the tax", "colorTax"), Opt.color("Tax text", "taxColor"),
        }));

        p.add(new Page("Chat filter", 0xFF3F6E8C, "Hide small payments from chat", new Opt[]{
                Opt.toggle("Hide small", "filterEnabled"), Opt.amount("Minimum", "filterAmount"),
                Opt.toggle("Hide received", "filterReceived"), Opt.toggle("Hide sent", "filterSent"),
        }));

        p.add(new Page("Profit HUD", 0xFFB08A1E, "Profit of the day: look and tracking", new Opt[]{
                Opt.toggle("Show HUD", "profitEnabled"), Opt.toggle("Follow menu theme", "profitTheme"), Opt.toggle("Rainbow", "profitRainbow"), Opt.text("Title", "profitTitle"),
                Opt.step("Amount size", "profitValueScale", 1, 4, 0.1, "%.1fx"), size("Size", "profitScale"),
                pct("Opacity", "profitBgOpacity", 0, 1), Opt.color("Background", "profitBgColor"),
                Opt.color("Title color", "profitTitleColor"), Opt.color("Gain color", "profitGainColor"),
                Opt.color("Loss color", "profitLossColor"), Opt.color("Zero color", "profitZeroColor"),
                Opt.toggle("Accent bar", "profitAccentBar"), Opt.step("Bar width", "profitBarWidth", 1, 8, 1, "%.0fpx"),
                Opt.color("Accent color", "profitAccentColor"), Opt.toggle("Border", "profitBorder"),
                Opt.toggle("Show paused", "profitShowPaused"), Opt.toggle("Show win streak", "profitShowStreak"),
                Opt.toggle("Reset every day", "profitDaily"), Opt.toggle("Count tax in profit", "countTaxInProfit"),
                Opt.button("PAUSE / RESUME", Profit::togglePause), Opt.button("RESET PROFIT", Profit::resetProfit),
        }));

        p.add(new Page("Win streak", 0xFFB0661E, "= adds a win, - starts a losing streak", new Opt[]{
                Opt.toggle("Show streak", "showStreak"), Opt.toggle("Separate HUD", "streakSeparate"), Opt.toggle("Follow menu theme", "streakTheme"), Opt.toggle("Rainbow", "streakRainbow"),
                Opt.toggle("/win and /lose", "streakCommands"), Opt.text("Win label", "streakLabel"),
                Opt.text("Lose label", "streakLoseLabel"), Opt.color("Label color", "streakLabelColor"),
                Opt.color("Win color", "streakWinColor"), Opt.color("Lose color", "streakLoseColor"),
                Opt.color("Zero color", "streakZeroColor"), size("Size", "streakScale"),
                pct("Opacity", "streakBgOpacity", 0, 1), Opt.color("Background", "streakBgColor"),
                Opt.color("Accent color", "streakAccentColor"), Opt.toggle("Accent bar", "streakAccentBar"),
                Opt.toggle("Border", "streakBorder"),
                Opt.button("WIN  (+1)", Streak::win), Opt.button("LOSE  (-1)", Streak::loss),
                Opt.button("RESET TO 0", Streak::reset),
        }));

        p.add(new Page("Tax HUD", 0xFF9C4A4A, "Tax is paid on top of what you send", new Opt[]{
                Opt.toggle("Track tax lost", "taxTrack"), Opt.step("Tax %", "taxPercent", 0, 20, 0.5, "%.1f%%"),
                Opt.toggle("Show tax HUD", "taxHud"), Opt.toggle("Follow menu theme", "taxHudTheme"),
                Opt.toggle("Rainbow (whole HUD)", "taxHudRainbow"), Opt.text("Title text", "taxHudTitle"),
                size("Size", "taxHudScale"), Opt.step("Amount size", "taxHudValueScale", 1, 4, 0.1, "%.1fx"),
                pct("Opacity", "taxHudBgOpacity", 0, 1), Opt.toggle("Accent bar", "taxHudAccentBar"),
                Opt.toggle("Border", "taxHudBorder"), Opt.color("Amount color", "taxHudColor"),
                Opt.color("Title color", "taxHudTitleColor"), Opt.color("Zero color", "taxHudZeroColor"),
                Opt.color("Background", "taxHudBgColor"), Opt.color("Accent color", "taxHudAccent"),
                Opt.button("RESET TAX", Profit::resetTax),
        }));

        p.add(new Page("Sell & buy", 0xFF3F8C4A, "Count /sell and purchases in your profit", new Opt[]{
                Opt.toggle("Count /sell", "sellCount"), Opt.cycle("Sell lines", "sellMode", SELL_MODES, SELL_NAMES),
                Opt.toggle("Count buys", "buyCount"), Opt.toggle("Show sell notices", "sellNotice"),
                Opt.toggle("Tell me unreadable sell lines", "sellDebug"),
        }));

        p.add(new Page("Auction", 0xFFD9822B, "Run auctions with anti-snipe", new Opt[]{
                Opt.button("OPEN AUCTION MENU", () -> Minecraft.getInstance().setScreenAndShow(new AuctionScreen(SettingsScreen.last))),
                Opt.button("START AUCTION", Settings::startAuction),
                Opt.button("STOP AUCTION", () -> { AuctionState.stop(); Fx.toast("Auction stopped"); }),
                Opt.text("Item", "auctionItem"), Opt.step("Count", "auctionCount", 1, 2304, 1, "%.0f"),
                Opt.step("Duration", "auctionSeconds", 5, 600, 5, "%.0fs"), Opt.amount("Min bid", "auctionMinBid"),
                Opt.toggle("Add up bids", "addUpBids"), Opt.toggle("Anti-snipe", "antiSnipe"),
                Opt.step("Extend by", "antiSnipeSeconds", 1, 60, 1, "%.0fs"),
                Opt.header("Floating display"),
                Opt.toggle("Show display", "showPanel"), Opt.toggle("Follow menu theme", "panelTheme"), size("Display size", "panelScale"),
                pct("Opacity", "panelOpacity", 0.1, 1), Opt.step("Item size", "holoItemScale", 2, 8, 0.5, "%.1fx"),
                Opt.toggle("Floating item", "holoFloat"), Opt.toggle("Item glow", "holoGlow"),
                Opt.toggle("Sparkles", "holoSparkles"), Opt.toggle("Show all bids", "holoShowAll"),
                Opt.step("Bids shown", "holoMaxBids", 1, 12, 1, "%.0f"), Opt.toggle("Bid faces", "holoFaces"),
                Opt.color("Accent", "panelAccent"), Opt.color("Background", "panelBg"),
                Opt.color("Anti-snipe color", "snipeColor"),
        }));

        p.add(new Page("Giveaway", 0xFF9146FF, "Twitch giveaways with 50 minigames", new Opt[]{
                Opt.button("OPEN GIVEAWAY MENU", () -> Minecraft.getInstance().setScreenAndShow(new GiveawayScreen(SettingsScreen.last))),
                Opt.button("START ENTRIES", Giveaway::startEntries),
                Opt.button("DRAW NOW", Giveaway::drawNow),
                Opt.button("TEST GAME", () -> Giveaway.testGame(Games.byId(Cfg.I.gwGame))),
                Opt.button("CONNECT TWITCH", () -> TwitchChat.connect(Cfg.I.gwChannel)),
                Opt.button("DISCONNECT", TwitchChat::disconnect),
                Opt.text("Twitch channel", "gwChannel"), Opt.text("Join word (!word IGN)", "gwWord"),
                Opt.text("Prize", "gwPrize"), Opt.cycle("Minigame", "gwGame", Games.ids(), Games.names()),
                Opt.step("Entry time", "gwSeconds", 0, 7200, 10, "%.0fs"), Opt.step("Winners", "gwWinners", 1, 50, 1, "%.0f"),
                Opt.step("Players shown", "gwShown", 4, 24, 1, "%.0f"), Opt.step("Animation speed", "gwAnimSpeed", 0.5, 3, 0.1, "%.0f%%", 100),
                Opt.toggle("Sounds", "gwSounds"), Opt.toggle("Test viewers", "gwTestViewers"),
                Opt.toggle("Allow IGN change", "gwAllowChange"), Opt.toggle("Check IGN format", "gwCheckIgn"),
                Opt.toggle("Auto-connect", "gwAutoConnect"), Opt.toggle("Show giveaway HUD", "gwHud"),
                Opt.toggle("HUD follows menu theme", "gwTheme"), Opt.toggle("HUD rainbow", "gwRainbow"),
                size("HUD size", "gwScale"), pct("HUD opacity", "gwOpacity", 0.1, 1),
                Opt.color("HUD accent", "gwAccent"),
        }));

        p.add(new Page("Popup alert", 0xFF8A3F8C, "Big popup when someone pays you", new Opt[]{
                Opt.toggle("Show popup", "popupEnabled"), Opt.amount("Popup min", "popupMin"),
                Opt.step("Duration", "popupSeconds", 1, 15, 0.5, "%.1fs"), size("Size", "popupScale"),
                Opt.cycle("Position", "popupPreset", PRESETS, PRESET_NAMES), cyc("Style", "popupStyle", STYLES),
                Opt.toggle("Bigger = cooler", "popupTiers"), Opt.toggle("Compact queued", "popupCompactQueued"),
                Opt.toggle("Avatar", "popupShowFace"), Opt.step("Avatar size", "popupFaceSize", 0.5, 2, 0.1, "%.1fx"),
                Opt.button("TEST POPUP", test(() -> PaymentPopup.test(testAmount()))),
                Opt.button("TEST BIG POPUP", test(() -> PaymentPopup.test(testAmount() * 25))),
                Opt.button("RESET BEST RECORD", () -> { Cfg.I.popupBest = 0; Cfg.save(); }),
        }));

        p.add(new Page("Popup look", 0xFF7A4F8C, "Colors, border and glow of the popup", new Opt[]{
                Opt.color("Name color", "popupNameColor"), Opt.color("Amount color", "popupAmountColor"),
                Opt.color("Border", "popupBorderColor"), Opt.color("Background", "popupBgColor"),
                Opt.toggle("Gradient", "popupBgGradient"), Opt.color("Gradient end", "popupBgColor2"),
                pct("Opacity", "popupBgOpacity", 0.1, 1), Opt.step("Border width", "popupBorderWidth", 1, 6, 1, "%.0fpx"),
                Opt.toggle("Rainbow border", "popupRainbow"), Opt.toggle("Glow", "popupGlow"),
                Opt.step("Glow strength", "popupGlowStrength", 0.2, 2, 0.1, "%.1fx"), Opt.toggle("Shine", "popupShine"),
                Opt.toggle("Sparkles", "popupSparkles"), Opt.step("Sparkle count", "popupSparkleCount", 0, 60, 4, "%.0f"),
                Opt.color("Timer color", "popupBarColor"),
                Opt.button("TEST POPUP", test(() -> PaymentPopup.test(testAmount()))),
        }));

        p.add(new Page("Popup text", 0xFF6F5A8C, "Words and numbers on the popup", new Opt[]{
                Opt.toggle("Title on top", "popupTitleOn"), Opt.text("Title", "popupTitleText"),
                Opt.color("Title color", "popupTitleColor"), Opt.toggle("Message after name", "popupMessageOn"),
                Opt.text("Message", "popupMessageText"), Opt.toggle("Record tag", "popupRecordTag"),
                Opt.text("Record text", "popupRecordText"), Opt.color("Record color", "popupRecordColor"),
                Opt.step("Name size", "popupNameScale", 0.8, 3, 0.1, "%.1fx"), Opt.step("Amount size", "popupAmountScale", 1, 5, 0.1, "%.1fx"),
                Opt.toggle("Text shadow", "popupTextShadow"), Opt.toggle("+ before amount", "popupShowPlus"),
                Opt.toggle("Count-up amount", "popupCountUp"), Opt.toggle("Rainbow amount", "popupAmountRainbow"),
                Opt.toggle("Pulsing amount", "popupAmountPulse"),
                Opt.button("TEST POPUP", test(() -> PaymentPopup.test(testAmount()))),
        }));

        p.add(new Page("Popup motion", 0xFF5A5A9C, "How the popup moves", new Opt[]{
                cyc("Come in", "popupAnimIn", ANIM_IN), Opt.step("Come in time", "popupInMs", 100, 1500, 50, "%.0fms"),
                cyc("Go out", "popupAnimOut", ANIM_OUT), Opt.step("Go out time", "popupOutMs", 100, 1500, 50, "%.0fms"),
                cyc("While showing", "popupIdle", IDLE), Opt.toggle("Shake on arrival", "popupShake"),
                Opt.toggle("Avatar bounce", "popupFaceBounce"), Opt.toggle("Timer bar", "popupTimerBar"),
                Opt.button("TEST POPUP", test(() -> PaymentPopup.test(testAmount()))),
        }));

        p.add(new Page("Popup effects", 0xFF8C8C2A, "Screen effects for big payments", new Opt[]{
                Opt.toggle("Shockwave", "fxShockwave"), Opt.toggle("Screen flash", "fxFlash"),
                pct("Flash power", "fxFlashStrength", 0.1, 1), Opt.toggle("Vignette", "fxVignette"),
                Opt.color("Vignette color", "fxVignetteColor"), Opt.toggle("Lightning", "fxLightning"),
                Opt.toggle("Twinkle stars", "fxStars"), Opt.toggle("Confetti", "fxConfetti"),
                Opt.step("Confetti amount", "fxConfettiCount", 10, 400, 10, "%.0f"), cyc("Confetti from", "fxConfettiFrom", CONF_FROM),
                Opt.toggle("Money rain", "fxMoneyRain"), Opt.step("Money amount", "fxMoneyCount", 5, 150, 5, "%.0f"),
                Opt.color("Money color", "fxMoneyColor"),
                Opt.button("TEST BIG POPUP", test(() -> PaymentPopup.test(testAmount() * 25))),
        }));

        p.add(new Page("Fireworks", 0xFF9C4A2A, "Fireworks that go off with the popup", new Opt[]{
                Opt.toggle("Fireworks", "fxFireworks"), Opt.step("Rockets", "fxFireworkBursts", 1, 12, 1, "%.0f"),
                cyc("Shape", "fxFireworkShape", SHAPES), Opt.step("Size", "fxFireworkSize", 0.5, 2.5, 0.1, "%.1fx"),
                cyc("Where", "fxFireworkWhere", WHERE), cyc("Colors", "fxFireworkColors", FWCOL),
                Opt.color("Custom color", "fxFireworkColor"), Opt.toggle("Sparkle trails", "fxFireworkTrail"),
                Opt.toggle("Crackle", "fxFireworkCrackle"), Opt.toggle("Firework sounds", "fxFireworkSound"),
                Opt.button("TEST BIG POPUP", test(() -> PaymentPopup.test(testAmount() * 25))),
        }));

        p.add(new Page("Sounds", 0xFF1A8C8C, "Sounds for popups and confirm", new Opt[]{
                Opt.toggle("Popup sound", "soundEnabled"), Opt.cycle("Sound", "soundId", Sounds.IDS, Sounds.NAMES).then(() -> Sounds.play(Cfg.I.soundId, Cfg.I.soundVolume, Cfg.I.soundPitch)),
                Opt.step("Volume", "soundVolume", 0, 2, 0.1, "%.0f%%", 100).then(() -> Sounds.play(Cfg.I.soundId, Cfg.I.soundVolume, Cfg.I.soundPitch)), Opt.step("Pitch", "soundPitch", 0.5, 2, 0.05, "%.2f").then(() -> Sounds.play(Cfg.I.soundId, Cfg.I.soundVolume, Cfg.I.soundPitch)),
                Opt.step("Repeat", "soundRepeat", 1, 5, 1, "%.0fx"), Opt.toggle("Also when queued", "soundForQueued"),
                Opt.cycle("2nd sound", "soundId2", Sounds.IDS, Sounds.NAMES).then(() -> Sounds.play(Cfg.I.soundId2, Cfg.I.soundVolume, Cfg.I.soundPitch)), Opt.step("2nd delay", "sound2DelayMs", 0, 2000, 50, "%.0fms"),
                Opt.toggle("Confirm sound", "confirmSoundEnabled"), Opt.cycle("Confirm sound id", "confirmSoundId", Sounds.IDS, Sounds.NAMES).then(() -> Sounds.play(Cfg.I.confirmSoundId, Cfg.I.soundVolume, 1f)),
                Opt.button("TEST SOUND", () -> Sounds.play(Cfg.I.soundId, Cfg.I.soundVolume, Cfg.I.soundPitch)),
        }));

        p.add(new Page("Pay confirm", 0xFF8C2A2A, "Ask before big /pay commands (uses the menu theme)", new Opt[]{
                Opt.toggle("Ask before /pay", "confirmEnabled"), Opt.amount("Ask from", "confirmMin"),
                Opt.step("Delay", "confirmDelaySec", 0, 5, 1, "%.0fs"), Opt.toggle("Show tax", "confirmShowTax"),
                Opt.toggle("Show face", "confirmShowFace"), Opt.toggle("Rainbow accent", "confirmRainbow"),
                Opt.toggle("Dim screen", "confirmDim"), Opt.color("Name color", "confirmNameColor"),
                Opt.color("Amount color", "confirmAmountColor"), Opt.color("Confirm button", "confirmOkColor"),
                Opt.color("Cancel button", "confirmCancelColor"),
        }));

        p.add(new Page("Other", 0xFF3F6FB0, "Notification banners, chat patterns and extras", new Opt[]{
                Opt.toggle("Show notification banners", "showToasts"), Opt.step("Banner stays on screen", "toastSeconds", 1, 30, 1, "%.0fs"),
                size("Banner size", "toastScale"), pct("Banner opacity", "toastOpacity", 0.1, 1), Opt.toggle("Banner follows menu theme", "toastTheme"),
                Opt.toggle("Only on DonutSMP", "donutOnly"), Opt.text("Received pattern", "paidRegex"),
                Opt.text("Sent pattern", "sentRegex"),
                Opt.button("MOVE HUDs", () -> Minecraft.getInstance().setScreenAndShow(new HudEditorScreen(SettingsScreen.last))),
        }));
        return p;
    }

    public static void startAuction() {
        Cfg c = Cfg.I;
        AuctionState.start(c.auctionItem, Math.round(c.auctionCount), c.auctionMinBid, Math.round(c.auctionSeconds),
                c.addUpBids, c.antiSnipe, Math.round(c.antiSnipeSeconds));
        Fx.toast("Auction started: " + Math.round(c.auctionCount) + "x " + c.auctionItem);
    }
}
