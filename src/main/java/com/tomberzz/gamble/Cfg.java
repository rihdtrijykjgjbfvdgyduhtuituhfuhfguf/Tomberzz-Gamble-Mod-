package com.tomberzz.gamble;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** All settings. Every public field is saved to config/tomberzzgamble.json. */
public final class Cfg {
    public static Cfg I = new Cfg();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int VERSION = 6;

    /** Old config files are reset once when this number is behind VERSION. */
    public int migrated = 0;

    // ---- detection
    public String paidRegex = "^([.\\w]{1,32}) paid you \\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z])\\s*$";
    public String sentRegex = "^You paid ([.\\w]{1,32}) \\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z])(.*)$";
    /** When true the trackers only run on DonutSMP; when false they run everywhere. */
    public boolean donutOnly = false;

    // ---- menu look
    public String uiTheme = "midnight";
    public int uiAccent = 0xFFFFFFFF;
    public boolean uiRainbow = false;
    public String uiBgStyle = "glass";
    public int uiBgTop = 0xFF9E9E9E, uiBgBottom = 0xFF000000;
    public float uiBgOpacity = 0.75f, uiDim = 0.55f;
    public String uiIntro = "pop";
    public float uiSpeed = 1f;
    public String uiParticleStyle = "stars";
    public float uiParticleCount = 40;
    public String uiHeaderStyle = "wave";
    public boolean uiRainbowLine = true, uiGlowBorder = true, uiBorderRainbow = false, uiHoverGlow = true,
            uiShine = true, uiScanlines = false;
    public float uiCardOpacity = 0.7f, uiBrightness = 0f;

    // ---- chat
    public boolean chatColors = true, nameBold = true, amountBold = true, colorTax = true;
    public int nameColor = 0xFFFFA500, receivedColor = 0xFF7CFF3A, sentColor = 0xFFFF6B6B, taxColor = 0xFFAAAAAA;
    public boolean filterEnabled = false, filterReceived = true, filterSent = true;
    public long filterAmount = 1_000_000L;

    // ---- profit of the day (also shows the win streak line)
    public boolean profitEnabled = true, profitPaused = false, profitDaily = true, profitShowStreak = true,
            profitAccentBar = true, profitBorder = true, profitShowPaused = true, countTaxInProfit = true;
    public String profitTitle = "PROFIT OF THE DAY", profitDay = "";
    public long profitValue = 0;
    public float profitX = 0.14f, profitY = 0.08f, profitScale = 1f, profitValueScale = 2f,
            profitBgOpacity = 0.72f, profitBarWidth = 3;
    public int profitTitleColor = 0xFFFFFFFF, profitGainColor = 0xFF39FF7A, profitLossColor = 0xFFFF3D5A,
            profitZeroColor = 0xFFFFFFFF, profitBgColor = 0xFF0A0A18, profitAccentColor = 0xFF00E5FF;

    // ---- win streak (current streak only; a loss resets it to 0)
    public boolean showStreak = true, streakSeparate = false, streakCommands = true,
            streakAccentBar = true, streakBorder = true;
    public String streakLabel = "Win streak:", streakLoseLabel = "Lose streak:";
    public int streak = 0;
    public float streakX = 0.14f, streakY = 0.25f, streakScale = 1f, streakBgOpacity = 0.72f;
    public int streakLabelColor = 0xFFB4B4C8, streakWinColor = 0xFF39FF7A, streakLoseColor = 0xFFFF3D5A,
            streakZeroColor = 0xFFFFFFFF, streakBgColor = 0xFF0A0A18, streakAccentColor = 0xFFB86BFF;

    // ---- tax
    public boolean taxTrack = true, taxHud = false, taxHudRainbow = false, taxHudAccentBar = true;
    public float taxPercent = 2f;
    public String taxHudTitle = "TAX LOST";
    public long taxLost = 0;
    public float taxHudX = 0.14f, taxHudY = 0.40f, taxHudScale = 1f, taxHudBgOpacity = 0.72f;
    public int taxHudColor = 0xFFFF4D6D, taxHudTitleColor = 0xFFFFFFFF, taxHudZeroColor = 0xFFFFFFFF,
            taxHudBgColor = 0xFF0A0A18, taxHudAccent = 0xFFFF4D6D;

    // ---- sell & buy
    public boolean profitTheme = false, profitRainbow = false, streakTheme = false, streakRainbow = false,
            taxHudTheme = false, taxHudBorder = true, gwTheme = true, gwRainbow = false, toastTheme = true, panelTheme = true;
    public float taxHudValueScale = 1.7f;
    public boolean sellCount = true, buyCount = true, sellNotice = true, sellDebug = true;
    public String sellMode = "largest";

    // ---- payment popup
    public boolean popupEnabled = true, popupShowFace = true, popupFaceBounce = true, popupShowPlus = true,
            popupCountUp = true, popupTimerBar = true, popupTitleOn = true, popupMessageOn = true,
            popupRecordTag = true, popupBgGradient = true, popupGlow = true, popupShine = true,
            popupSparkles = true, popupRainbow = false, popupAmountRainbow = false, popupAmountPulse = true,
            popupTextShadow = true, popupShake = true, popupTiers = true, popupCompactQueued = true;
    public long popupMin = 1_000_000_000L, popupBest = 0;
    public float popupSeconds = 5f, popupScale = 1f, popupX = 0.5f, popupY = 0.06f, popupFaceSize = 1f,
            popupNameScale = 1.2f, popupAmountScale = 2.4f, popupBgOpacity = 0.92f, popupBorderWidth = 2,
            popupGlowStrength = 1f, popupSparkleCount = 24, popupInMs = 450, popupOutMs = 350;
    public String popupPreset = "top", popupStyle = "theme", popupAnimIn = "pop", popupAnimOut = "fade",
            popupIdle = "pulse", popupTitleText = "PAYMENT RECEIVED", popupMessageText = "paid you",
            popupRecordText = "NEW RECORD!";
    public int popupNameColor = 0xFFFFA500, popupAmountColor = 0xFFFFD700, popupBorderColor = 0xFFFFC400,
            popupBgColor = 0xFF12121C, popupBgColor2 = 0xFF2A1450, popupBarColor = 0xFFFFC400,
            popupTitleColor = 0xFFB8B8C8, popupRecordColor = 0xFFFF4DFF;

    // ---- popup effects
    public boolean fxShockwave = true, fxFlash = true, fxVignette = true, fxLightning = true, fxStars = true,
            fxConfetti = true, fxMoneyRain = true, fxFireworks = true, fxFireworkTrail = true,
            fxFireworkCrackle = true, fxFireworkSound = true;
    public float fxFlashStrength = 0.6f, fxConfettiCount = 120, fxMoneyCount = 40, fxFireworkBursts = 4,
            fxFireworkSize = 1f;
    public String fxConfettiFrom = "top", fxFireworkShape = "sphere", fxFireworkWhere = "around",
            fxFireworkColors = "rainbow";
    public int fxVignetteColor = 0xFFFFC400, fxMoneyColor = 0xFF4ADE80, fxFireworkColor = 0xFFFFD700;

    // ---- sounds
    public boolean soundEnabled = true, soundForQueued = true, confirmSoundEnabled = true;
    public String soundId = "entity.player.levelup", soundId2 = "none", confirmSoundId = "block.note_block.pling";
    public float soundVolume = 1f, soundPitch = 1f, soundRepeat = 1, sound2DelayMs = 300;

    // ---- confirm /pay
    public boolean confirmEnabled = false, confirmShowTax = true, confirmShowFace = true, confirmRainbow = false,
            confirmDim = true;
    public long confirmMin = 100_000_000L;
    public float confirmDelaySec = 1;
    public int confirmAccent = 0xFFFFC400, confirmBg = 0xFF12121C, confirmNameColor = 0xFFFFA500,
            confirmAmountColor = 0xFFFFD700, confirmOkColor = 0xFF2ECC71, confirmCancelColor = 0xFFE74C3C;

    // ---- giveaway
    public String gwChannel = "", gwWord = "enter", gwPrize = "Mystery prize", gwGame = "ender_dragon";
    public float gwSeconds = 120, gwWinners = 1, gwShown = 14, gwAnimSpeed = 1f;
    public float gwX = 0.88f, gwY = 0.10f, gwScale = 1f, gwOpacity = 0.75f;
    public boolean gwHud = true, gwAllowChange = true, gwCheckIgn = true, gwSounds = true, gwAutoConnect = false,
            gwTestViewers = false;
    public int gwAccent = 0xFF9146FF;

    // ---- auction + panel + toasts
    public String auctionItem = "Shard";
    public long auctionMinBid = 1_000_000L;
    public float auctionSeconds = 60, auctionCount = 1, antiSnipeSeconds = 10;
    public boolean addUpBids = true, antiSnipe = true, showPanel = true, showToasts = true;
    public int positive = 0xFF4ADE80, negative = 0xFFF87171, panelBg = 0xFF12121C, panelAccent = 0xFFFFB347,
            snipeColor = 0xFFFF5D73;
    public float panelOpacity = 0.85f, panelX = 0.5f, panelY = 0.14f, panelScale = 1f;
    public boolean holoShowAll = true, holoFloat = true, holoGlow = true, holoSparkles = true, holoFaces = true;
    public float holoMaxBids = 6, holoItemScale = 4f;
    public float toastSeconds = 4, toastX = 0.5f, toastY = 0.20f, toastScale = 1f, toastOpacity = 0.92f;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tomberzzgamble.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (BufferedReader r = Files.newBufferedReader(f)) {
                    Cfg c = GSON.fromJson(r, Cfg.class);
                    if (c != null) I = c;
                }
            }
            if (I.migrated < 3) { // very old files had wrong chat patterns: start fresh once
                I = new Cfg();
                I.migrated = VERSION;
            } else if (I.migrated < VERSION) {
                Cfg d = new Cfg();
                if (I.migrated < 4) { I.panelX = 0.5f; I.panelY = 0.14f; }
                // v5: vivid HUD colours and the new streak colours
                I.profitGainColor = d.profitGainColor; I.profitLossColor = d.profitLossColor;
                I.profitBgColor = d.profitBgColor; I.profitAccentColor = d.profitAccentColor;
                I.profitBgOpacity = d.profitBgOpacity; I.profitBorder = true;
                I.streakBgColor = d.streakBgColor; I.streakAccentColor = d.streakAccentColor;
                I.streakBgOpacity = d.streakBgOpacity; I.streakBorder = true;
                I.taxHudColor = d.taxHudColor; I.taxHudAccent = d.taxHudAccent; I.taxHudBgColor = d.taxHudBgColor;
                I.taxHudBgOpacity = d.taxHudBgOpacity;
                if (I.migrated < 6) I.popupStyle = "theme"; // v6: popup follows the menu theme
                I.migrated = VERSION;
            }
        } catch (Exception e) {
            System.err.println("[Tomberzz's Gamble Mod] could not load config: " + e);
        }
        save();
    }

    public static void save() {
        try (BufferedWriter w = Files.newBufferedWriter(file())) {
            GSON.toJson(I, w);
        } catch (Exception e) {
            System.err.println("[Tomberzz's Gamble Mod] could not save config: " + e);
        }
    }
}
