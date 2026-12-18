// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import com.google.gson.GsonBuilder;
import java.util.Locale;
import java.io.Writer;
import java.nio.file.OpenOption;
import java.io.Reader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;
import com.google.gson.Gson;

public final class DonutPayConfig
{
    public String uiAccent;
    public boolean uiRainbow;
    public boolean webSkins;
    public String uiTheme;
    public String uiBgStyle;
    public String uiBgTop;
    public String uiBgBottom;
    public int uiBgOpacity;
    public int uiBrightness;
    public int uiDim;
    public boolean uiParticles;
    public String uiIntro;
    public int uiSpeed;
    public String uiParticleStyle;
    public int uiParticleCount;
    public boolean uiGlowBorder;
    public boolean uiBorderRainbow;
    public boolean uiHoverGlow;
    public boolean uiShine;
    public boolean uiScanlines;
    public boolean uiTabColors;
    public int uiCardOpacity;
    public String uiHeaderStyle;
    public boolean filterEnabled;
    public double filterAmount;
    public String filterUnit;
    public boolean filterReceived;
    public boolean filterSent;
    public boolean chatColors;
    public String nameColor;
    public String receivedColor;
    public String sentColor;
    public String taxColor;
    public boolean nameBold;
    public boolean amountBold;
    public boolean colorTax;
    public boolean countTaxInProfit;
    public boolean profitEnabled;
    public boolean profitAutoPos;
    public double profitX;
    public double profitY;
    public float profitScale;
    public int profitBgOpacity;
    public boolean profitAccent;
    public boolean profitBorder;
    public boolean profitShowPaused;
    public String profitTitleColor;
    public String profitGainColor;
    public String profitLossColor;
    public String profitZeroColor;
    public String profitBgColor;
    public String profitAccentColor;
    public boolean popupEnabled;
    public long popupMin;
    public float popupDurationSec;
    public float popupScale;
    public double popupX;
    public double popupY;
    public boolean popupShowFace;
    public boolean popupSparkles;
    public boolean popupRainbow;
    public boolean popupShine;
    public boolean popupGlow;
    public String popupNameColor;
    public String popupAmountColor;
    public String popupBorderColor;
    public String popupBgColor;
    public String popupAnim;
    public int popupBgOpacity;
    public int popupBorderWidth;
    public int popupGlowStrength;
    public int popupSparkleCount;
    public boolean popupShowPlus;
    public boolean popupCountUp;
    public boolean popupFaceBounce;
    public boolean popupTimerBar;
    public String popupBarColor;
    public String popupStyle;
    public boolean popupBgGradient;
    public String popupBgColor2;
    public int popupFaceSize;
    public boolean popupFaceBorder;
    public boolean popupCompactQueued;
    public String popupPreset;
    public long popupBest;
    public float popupNameScale;
    public float popupAmountScale;
    public boolean popupBold;
    public boolean popupTextShadow;
    public boolean popupAmountRainbow;
    public boolean popupAmountPulse;
    public boolean popupTitleOn;
    public String popupTitleText;
    public String popupTitleColor;
    public boolean popupMessageOn;
    public String popupMessageText;
    public boolean popupRecordTag;
    public String popupRecordText;
    public String popupRecordColor;
    public String popupAnimOut;
    public int popupAnimInMs;
    public int popupAnimOutMs;
    public String popupIdle;
    public boolean popupArrivalShake;
    public boolean popupTiers;
    public boolean fxRays;
    public boolean fxShockwave;
    public boolean fxFlash;
    public int fxFlashStrength;
    public boolean fxVignette;
    public String fxVignetteColor;
    public boolean fxLightning;
    public boolean fxStars;
    public boolean fxConfetti;
    public int fxConfettiCount;
    public String fxConfettiFrom;
    public boolean fxMoneyRain;
    public int fxMoneyCount;
    public String fxMoneyColor;
    public boolean fxFireworks;
    public int fxFireworkBursts;
    public int fxFireworkSize;
    public String fxFireworkShape;
    public String fxFireworkWhere;
    public String fxFireworkColors;
    public String fxFireworkColor;
    public boolean fxFireworkTrail;
    public boolean fxFireworkCrackle;
    public boolean fxFireworkSound;
    public boolean fxWorld;
    public String fxWorldParticle;
    public int fxWorldCount;
    public boolean soundEnabled;
    public String soundId;
    public int soundVolume;
    public float soundPitch;
    public int soundRepeat;
    public boolean soundForQueued;
    public String soundId2;
    public int sound2DelayMs;
    public boolean confirmSoundEnabled;
    public String confirmSoundId;
    public boolean confirmEnabled;
    public long confirmMin;
    public float confirmDelaySec;
    public float confirmTaxPercent;
    public boolean confirmShowTax;
    public boolean confirmShowFace;
    public boolean confirmRainbow;
    public int confirmDim;
    public String confirmAccent;
    public String confirmBg;
    public String confirmNameColor;
    public String confirmAmountColor;
    public String confirmOkColor;
    public String confirmCancelColor;
    public boolean streakEnabled;
    public boolean streakSeparate;
    public boolean streakCommands;
    public boolean streakAutoPos;
    public double streakX;
    public double streakY;
    public float streakScale;
    public int streakBgOpacity;
    public boolean streakAccentBar;
    public boolean streakBorder;
    public String streakLabelColor;
    public String streakNumColor;
    public String streakBgColor;
    public String streakAccentColor;
    public boolean sellCount;
    public String sellMode;
    public boolean sellAnyTime;
    public boolean buyCount;
    public boolean taxTrack;
    public boolean taxEstimate;
    public boolean taxHud;
    public boolean taxHudAutoPos;
    public double taxHudX;
    public double taxHudY;
    public float taxHudScale;
    public String taxHudColor;
    public String taxHudAccent;
    public int taxHudBgOpacity;
    public boolean taxHudAccentBar;
    public boolean taxHudBorder;
    public String taxHudTitleColor;
    public String taxHudZeroColor;
    public String taxHudBgColor;
    public String taxHudTitleText;
    public boolean taxHudRainbow;
    public boolean taxHudShowPaused;
    public boolean trollEhxy;
    private static final Gson GSON;
    private static DonutPayConfig instance;
    
    public DonutPayConfig() {
        this.uiAccent = "#FFC400";
        this.uiRainbow = true;
        this.webSkins = true;
        this.uiTheme = "midnight";
        this.uiBgStyle = "gradient";
        this.uiBgTop = "#1C1838";
        this.uiBgBottom = "#0A0814";
        this.uiBgOpacity = 95;
        this.uiBrightness = 0;
        this.uiDim = 55;
        this.uiParticles = true;
        this.uiIntro = "pop";
        this.uiSpeed = 100;
        this.uiParticleStyle = "dots";
        this.uiParticleCount = 18;
        this.uiGlowBorder = true;
        this.uiBorderRainbow = false;
        this.uiHoverGlow = true;
        this.uiShine = true;
        this.uiScanlines = false;
        this.uiTabColors = true;
        this.uiCardOpacity = 100;
        this.uiHeaderStyle = "wave";
        this.filterEnabled = false;
        this.filterAmount = 1.0;
        this.filterUnit = "M";
        this.filterReceived = true;
        this.filterSent = true;
        this.chatColors = true;
        this.nameColor = "#FFA500";
        this.receivedColor = "#7CFF3A";
        this.sentColor = "#FF4040";
        this.taxColor = "#AAAAAA";
        this.nameBold = false;
        this.amountBold = false;
        this.colorTax = true;
        this.countTaxInProfit = true;
        this.profitEnabled = true;
        this.profitAutoPos = true;
        this.profitX = 1.0;
        this.profitY = 0.6;
        this.profitScale = 1.0f;
        this.profitBgOpacity = 60;
        this.profitAccent = true;
        this.profitBorder = true;
        this.profitShowPaused = true;
        this.profitTitleColor = "#FFC400";
        this.profitGainColor = "#7CFF3A";
        this.profitLossColor = "#FF4040";
        this.profitZeroColor = "#FFFFFF";
        this.profitBgColor = "#0B0B14";
        this.profitAccentColor = "#FFAA00";
        this.popupEnabled = true;
        this.popupMin = 5000000000L;
        this.popupDurationSec = 2.0f;
        this.popupScale = 1.0f;
        this.popupX = 0.5;
        this.popupY = 0.03;
        this.popupShowFace = true;
        this.popupSparkles = true;
        this.popupRainbow = true;
        this.popupShine = true;
        this.popupGlow = true;
        this.popupNameColor = "#FFA500";
        this.popupAmountColor = "#7CFF3A";
        this.popupBorderColor = "#FFD700";
        this.popupBgColor = "#140C28";
        this.popupAnim = "pop";
        this.popupBgOpacity = 95;
        this.popupBorderWidth = 1;
        this.popupGlowStrength = 100;
        this.popupSparkleCount = 8;
        this.popupShowPlus = true;
        this.popupCountUp = true;
        this.popupFaceBounce = true;
        this.popupTimerBar = true;
        this.popupBarColor = "#FFD700";
        this.popupStyle = "classic";
        this.popupBgGradient = true;
        this.popupBgColor2 = "#2A1650";
        this.popupFaceSize = 22;
        this.popupFaceBorder = true;
        this.popupCompactQueued = true;
        this.popupPreset = "custom";
        this.popupBest = 0L;
        this.popupNameScale = 1.0f;
        this.popupAmountScale = 1.0f;
        this.popupBold = false;
        this.popupTextShadow = true;
        this.popupAmountRainbow = false;
        this.popupAmountPulse = false;
        this.popupTitleOn = false;
        this.popupTitleText = "PAYMENT RECEIVED";
        this.popupTitleColor = "#FFFFFF";
        this.popupMessageOn = false;
        this.popupMessageText = "paid you";
        this.popupRecordTag = true;
        this.popupRecordText = "NEW RECORD!";
        this.popupRecordColor = "#FF4DFF";
        this.popupAnimOut = "fade";
        this.popupAnimInMs = 260;
        this.popupAnimOutMs = 300;
        this.popupIdle = "none";
        this.popupArrivalShake = false;
        this.popupTiers = true;
        this.fxRays = false;
        this.fxShockwave = false;
        this.fxFlash = false;
        this.fxFlashStrength = 35;
        this.fxVignette = false;
        this.fxVignetteColor = "#FFD700";
        this.fxLightning = false;
        this.fxStars = false;
        this.fxConfetti = false;
        this.fxConfettiCount = 60;
        this.fxConfettiFrom = "top";
        this.fxMoneyRain = false;
        this.fxMoneyCount = 20;
        this.fxMoneyColor = "#7CFF3A";
        this.fxFireworks = false;
        this.fxFireworkBursts = 3;
        this.fxFireworkSize = 100;
        this.fxFireworkShape = "sphere";
        this.fxFireworkWhere = "around";
        this.fxFireworkColors = "rainbow";
        this.fxFireworkColor = "#FFD700";
        this.fxFireworkTrail = true;
        this.fxFireworkCrackle = true;
        this.fxFireworkSound = true;
        this.fxWorld = false;
        this.fxWorldParticle = "firework";
        this.fxWorldCount = 3;
        this.soundEnabled = true;
        this.soundId = "levelup";
        this.soundVolume = 60;
        this.soundPitch = 1.0f;
        this.soundRepeat = 1;
        this.soundForQueued = true;
        this.soundId2 = "none";
        this.sound2DelayMs = 150;
        this.confirmSoundEnabled = true;
        this.confirmSoundId = "pling";
        this.confirmEnabled = true;
        this.confirmMin = 1000000000L;
        this.confirmDelaySec = 0.5f;
        this.confirmTaxPercent = 2.0f;
        this.confirmShowTax = true;
        this.confirmShowFace = true;
        this.confirmRainbow = true;
        this.confirmDim = 55;
        this.confirmAccent = "#FFC400";
        this.confirmBg = "#12101E";
        this.confirmNameColor = "#FFA500";
        this.confirmAmountColor = "#FF5555";
        this.confirmOkColor = "#2ECC71";
        this.confirmCancelColor = "#E74C3C";
        this.streakEnabled = true;
        this.streakSeparate = false;
        this.streakCommands = true;
        this.streakAutoPos = true;
        this.streakX = 1.0;
        this.streakY = 0.7;
        this.streakScale = 1.0f;
        this.streakBgOpacity = 60;
        this.streakAccentBar = true;
        this.streakBorder = true;
        this.streakLabelColor = "#AAAAAA";
        this.streakNumColor = "#FFD700";
        this.streakBgColor = "#0B0B14";
        this.streakAccentColor = "#FF8A00";
        this.sellCount = false;
        this.sellMode = "largest";
        this.sellAnyTime = false;
        this.buyCount = false;
        this.taxTrack = false;
        this.taxEstimate = false;
        this.taxHud = false;
        this.taxHudAutoPos = true;
        this.taxHudX = 1.0;
        this.taxHudY = 0.8;
        this.taxHudScale = 1.0f;
        this.taxHudColor = "#FF6B6B";
        this.taxHudAccent = "#FF4040";
        this.taxHudBgOpacity = 60;
        this.taxHudAccentBar = true;
        this.taxHudBorder = true;
        this.taxHudTitleColor = "#AAAAAA";
        this.taxHudZeroColor = "#FFFFFF";
        this.taxHudBgColor = "#0B0B14";
        this.taxHudTitleText = "TAX LOST";
        this.taxHudRainbow = false;
        this.taxHudShowPaused = false;
        this.trollEhxy = false;
    }
    
    public static DonutPayConfig get() {
        return DonutPayConfig.instance;
    }
    
    public long filterMinValue() {
        final String s = (this.filterUnit == null) ? "M" : this.filterUnit;
        final double mult = switch (s) {
            case "K" -> 1000.0;
            case "B" -> 1.0E9;
            default -> 1000000.0;
        };
        return Math.round(Math.max(0.0, this.filterAmount) * mult);
    }
    
    public static void resetAll() {
        DonutPayConfig.instance = new DonutPayConfig();
        save();
    }
    
    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutpay.json");
    }
    
    public static void load() {
        final Path f = path();
        if (!Files.exists(f, new LinkOption[0])) {
            save();
            return;
        }
        try (final Reader r = Files.newBufferedReader(f)) {
            final DonutPayConfig c = (DonutPayConfig)DonutPayConfig.GSON.fromJson(r, (Class)DonutPayConfig.class);
            if (c != null) {
                DonutPayConfig.instance = c;
            }
        }
        catch (final IOException | RuntimeException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not read settings, using defaults: " + String.valueOf(e));
        }
    }
    
    public static void save() {
        try (final Writer w = Files.newBufferedWriter(path(), new OpenOption[0])) {
            DonutPayConfig.GSON.toJson((Object)DonutPayConfig.instance, (Appendable)w);
        }
        catch (final IOException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not save settings: " + String.valueOf(e));
        }
    }
    
    private static String digits(final String s) {
        return s.startsWith("#") ? s.substring(1) : s;
    }
    
    public static boolean validHex(final String s) {
        if (s == null) {
            return false;
        }
        final String h = digits(s);
        return h.length() == 6 && h.chars().allMatch(ch -> Character.digit(ch, 16) >= 0);
    }
    
    public static int rgb(final String s) {
        return validHex(s) ? Integer.parseInt(digits(s), 16) : 16777215;
    }
    
    public static String normalize(final String s) {
        return "#" + digits(s).toUpperCase(Locale.ROOT);
    }
    
    static {
        GSON = new GsonBuilder().setPrettyPrinting().create();
        DonutPayConfig.instance = new DonutPayConfig();
    }
}
