// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.util.Mth;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Objects;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import java.util.function.Consumer;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class SettingsScreen extends Screen
{
    private static final int SIDE_W = 96;
    private static final String[] BG_STYLES;
    private static final String[] BG_STYLE_NAMES;
    private static final String[] INTRO;
    private static final String[] INTRO_NAMES;
    private static final String[] PARTICLES;
    private static final String[] PARTICLE_NAMES;
    private static final String[] HEADER;
    private static final String[] HEADER_NAMES;
    private static final String[] UNITS;
    private static final String[] UNIT_NAMES;
    private static final String[] THEME_KEYS;
    private static final String[] THEME_NAMES;
    private static final String[][] THEME_COLORS;
    private static final String[] SELL_MODES;
    private static final String[] SELL_MODE_NAMES;
    private static final String[] POPUP_ANIMS;
    private static final String[] POPUP_ANIM_NAMES;
    private static final String[] OUT_ANIMS;
    private static final String[] OUT_NAMES;
    private static final String[] IDLE;
    private static final String[] IDLE_NAMES;
    private static final String[] STYLES;
    private static final String[] STYLE_NAMES;
    private static final String[] PRESETS;
    private static final String[] PRESET_NAMES;
    private static final String[] CONF_FROM;
    private static final String[] CONF_FROM_NAMES;
    private static final String[] SHAPES;
    private static final String[] SHAPE_NAMES;
    private static final String[] WHERE;
    private static final String[] WHERE_NAMES;
    private static final String[] FW_COLORS;
    private static final String[] FW_COLOR_NAMES;
    private static final String[] WORLD;
    private static final String[] WORLD_NAMES;
    private static final long[] POPUP_MINS;
    private final Screen parent;
    private final Ui.Anim anim;
    private Cat cat;
    private boolean resetArmed;
    private boolean taxResetArmed;
    private boolean introPlayed;
    private float indicatorY;
    private int page;
    private int pages;
    private int rowsPerPage;
    private int usedRows;
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int cx0;
    private int cy0;
    private int colW;
    private int contentW;
    private int idx;
    private int catStep;
    private boolean curVisible;
    
    public SettingsScreen(final Screen parent) {
        super((Component)Component.literal("Ehxy's DonutSMP Mod"));
        this.anim = new Ui.Anim(true);
        this.cat = Cat.GENERAL;
        this.resetArmed = false;
        this.taxResetArmed = false;
        this.introPlayed = false;
        this.indicatorY = -1.0f;
        this.page = 0;
        this.pages = 1;
        this.rowsPerPage = 8;
        this.usedRows = 0;
        this.catStep = 16;
        this.curVisible = true;
        this.parent = parent;
    }
    
    private static int accent() {
        return DonutPayConfig.rgb(DonutPayConfig.get().uiAccent);
    }
    
    private void go(final Cat c) {
        this.cat = c;
        this.page = 0;
        this.resetArmed = false;
        this.taxResetArmed = false;
        this.rebuildWidgets();
    }
    
    protected void init() {
        this.idx = 0;
        this.pw = Math.min(this.width - 12, 500);
        this.ph = Math.min(this.height - 10, 290);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        this.cx0 = this.px + 96 + 8;
        this.contentW = this.pw - 96 - 16;
        this.colW = (this.contentW - 6) / 2;
        this.cy0 = this.py + 52;
        this.rowsPerPage = Math.max(3, (this.ph - 52 - 30) / 22);
        this.addRenderableWidget((GuiEventListener)new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> DonutPayConfig.get().uiDim / 100.0));
        this.addRenderableWidget((GuiEventListener)new Ui.Panel(0, 0, this.width, this.height, this::paint));
        final Cat[] cats = Cat.values();
        this.catStep = Math.max(11, Math.min(17, (this.ph - 34 - 30) / cats.length));
        Cat c = null;
        for (int i = 0; i < cats.length; ++i) {
            c = cats[i];
            final Ui.Btn b = new Ui.Btn(this.px + 6, this.py + 34 + i * this.catStep, 88, this.catStep - 2, () -> c.label, () -> DonutPayConfig.get().uiTabColors ? c.rgb : accent(), () -> this.go(c)).selectedWhen(() -> this.cat == c);
            if (this.introPlayed) {
                b.noIntro();
            }
            else {
                b.delayed(60 + i * 30);
            }
            this.addRenderableWidget((GuiEventListener)b);
        }
        final Ui.Btn move = new Ui.Btn(this.px + 6, this.py + this.ph - 25, 88, 19, () -> "Move HUDs", SettingsScreen::accent, () -> {
            DonutPayConfig.save();
            this.minecraft.setScreenAndShow((Screen)new HudEditorScreen(this));
            return;
        });
        if (this.introPlayed) {
            move.noIntro();
        }
        else {
            move.delayed(60 + cats.length * 30);
        }
        this.addRenderableWidget((GuiEventListener)move);
        final Ui.Btn close = new Ui.Btn(this.px + this.pw - 54, this.py + 5, 48, 16, () -> "Close", () -> 16733525, this::onClose);
        if (this.introPlayed) {
            close.noIntro();
        }
        else {
            close.delayed(120);
        }
        this.addRenderableWidget((GuiEventListener)close);
        final DonutPayConfig c2 = DonutPayConfig.get();
        switch (this.cat.ordinal()) {
            case 0: {
                this.themeCycle(c2);
                this.stringCycle("Background", SettingsScreen.BG_STYLES, SettingsScreen.BG_STYLE_NAMES, () -> c.uiBgStyle, v -> c.uiBgStyle = v);
                this.color("Top color", () -> c.uiBgTop, v -> {
                    c.uiBgTop = v;
                    c.uiTheme = "custom";
                    return;
                });
                this.color("Bottom color", () -> c.uiBgBottom, v -> {
                    c.uiBgBottom = v;
                    c.uiTheme = "custom";
                    return;
                });
                this.color("Accent", () -> c.uiAccent, v -> c.uiAccent = v);
                this.stepper("Opacity", () -> c.uiBgOpacity, v -> c.uiBgOpacity = (int)Math.round(v), 5.0, 30.0, 100.0, "%.0f%%");
                this.stepper("Brightness", () -> c.uiBrightness, v -> c.uiBrightness = (int)Math.round(v), 5.0, -60.0, 40.0, "%+.0f%%");
                this.stepper("Dim game", () -> c.uiDim, v -> c.uiDim = (int)Math.round(v), 5.0, 0.0, 100.0, "%.0f%%");
                this.stringCycle("Open animation", SettingsScreen.INTRO, SettingsScreen.INTRO_NAMES, () -> c.uiIntro, v -> c.uiIntro = v);
                this.stepper("Anim speed", () -> c.uiSpeed, v -> c.uiSpeed = (int)Math.round(v), 10.0, 40.0, 300.0, "%.0f%%");
                this.stringCycle("Particles", SettingsScreen.PARTICLES, SettingsScreen.PARTICLE_NAMES, () -> c.uiParticleStyle, v -> c.uiParticleStyle = v);
                this.stepper("Particle count", () -> c.uiParticleCount, v -> c.uiParticleCount = (int)Math.round(v), 2.0, 0.0, 60.0, "%.0f");
                this.stringCycle("Title style", SettingsScreen.HEADER, SettingsScreen.HEADER_NAMES, () -> c.uiHeaderStyle, v -> c.uiHeaderStyle = v);
                this.toggle("Rainbow line", () -> c.uiRainbow, v -> c.uiRainbow = v);
                this.toggle("Glow border", () -> c.uiGlowBorder, v -> c.uiGlowBorder = v);
                this.toggle("Rainbow border", () -> c.uiBorderRainbow, v -> c.uiBorderRainbow = v);
                this.toggle("Hover glow", () -> c.uiHoverGlow, v -> c.uiHoverGlow = v);
                this.toggle("Shine on hover", () -> c.uiShine, v -> c.uiShine = v);
                this.toggle("Scanlines", () -> c.uiScanlines, v -> c.uiScanlines = v);
                this.toggle("Colored tabs", () -> c.uiTabColors, v -> c.uiTabColors = v);
                this.stepper("Card strength", () -> c.uiCardOpacity, v -> c.uiCardOpacity = (int)Math.round(v), 10.0, 0.0, 200.0, "%.0f%%");
                this.toggle("Web skins", () -> c.webSkins, v -> c.webSkins = v);
                this.button(() -> this.resetArmed ? "Click again to RESET ALL" : "Reset all settings", () -> {
                    if (this.resetArmed) {
                        DonutPayConfig.resetAll();
                        this.resetArmed = false;
                        this.rebuildWidgets();
                    }
                    else {
                        this.resetArmed = true;
                    }
                    return;
                });
                break;
            }
            case 2: {
                this.toggle("Hide small", () -> c.filterEnabled, v -> c.filterEnabled = v);
                this.toggle("Hide received", () -> c.filterReceived, v -> c.filterReceived = v);
                this.numberField("Minimum", () -> trimNum(c.filterAmount), v -> {
                    try {
                        final double d = Double.parseDouble(v.replace(',', '.'));
                        if (d >= 0.0 && d < 1000000.0) {
                            c.filterAmount = d;
                        }
                    }
                    catch (final NumberFormatException ex) {}
                    return;
                });
                this.stringCycle("Unit", SettingsScreen.UNITS, SettingsScreen.UNIT_NAMES, () -> c.filterUnit, v -> c.filterUnit = v);
                this.toggle("Hide sent", () -> c.filterSent, v -> c.filterSent = v);
                break;
            }
            case 1: {
                this.toggle("Chat colors", () -> c.chatColors, v -> c.chatColors = v);
                this.toggle("Count tax in profit", () -> c.countTaxInProfit, v -> c.countTaxInProfit = v);
                this.color("Name", () -> c.nameColor, v -> c.nameColor = v);
                this.color("Received $", () -> c.receivedColor, v -> c.receivedColor = v);
                this.color("Sent $", () -> c.sentColor, v -> c.sentColor = v);
                this.color("Tax text", () -> c.taxColor, v -> c.taxColor = v);
                this.toggle("Color the tax", () -> c.colorTax, v -> c.colorTax = v);
                this.toggle("Bold names", () -> c.nameBold, v -> c.nameBold = v);
                this.toggle("Bold amounts", () -> c.amountBold, v -> c.amountBold = v);
                break;
            }
            case 3: {
                this.toggle("Show HUD", () -> c.profitEnabled, v -> c.profitEnabled = v);
                this.toggle("Accent bar", () -> c.profitAccent, v -> c.profitAccent = v);
                this.toggle("Border", () -> c.profitBorder, v -> c.profitBorder = v);
                this.toggle("Show paused", () -> c.profitShowPaused, v -> c.profitShowPaused = v);
                this.stepper("Size", () -> c.profitScale, v -> c.profitScale = (float)v, 0.1, 0.6, 2.0, "%.1fx");
                this.stepper("Opacity", () -> c.profitBgOpacity, v -> c.profitBgOpacity = (int)Math.round(v), 5.0, 0.0, 100.0, "%.0f%%");
                this.color("Title", () -> c.profitTitleColor, v -> c.profitTitleColor = v);
                this.color("Gain", () -> c.profitGainColor, v -> c.profitGainColor = v);
                this.color("Loss", () -> c.profitLossColor, v -> c.profitLossColor = v);
                this.color("Zero", () -> c.profitZeroColor, v -> c.profitZeroColor = v);
                this.color("Background", () -> c.profitBgColor, v -> c.profitBgColor = v);
                this.color("Accent", () -> c.profitAccentColor, v -> c.profitAccentColor = v);
                this.button(() -> "Reset position", () -> c.profitAutoPos = true);
                break;
            }
            case 4: {
                this.toggle("Show streak", () -> c.streakEnabled, v -> c.streakEnabled = v);
                this.toggle("Separate HUD", () -> c.streakSeparate, v -> c.streakSeparate = v);
                this.toggle("/win and /lose", () -> c.streakCommands, v -> c.streakCommands = v);
                this.stepper("Size", () -> c.streakScale, v -> c.streakScale = (float)v, 0.1, 0.6, 2.0, "%.1fx");
                this.toggle("Accent bar", () -> c.streakAccentBar, v -> c.streakAccentBar = v);
                this.toggle("Border", () -> c.streakBorder, v -> c.streakBorder = v);
                this.stepper("Opacity", () -> c.streakBgOpacity, v -> c.streakBgOpacity = (int)Math.round(v), 5.0, 0.0, 100.0, "%.0f%%");
                this.skip();
                this.color("Label", () -> c.streakLabelColor, v -> c.streakLabelColor = v);
                this.color("Number", () -> c.streakNumColor, v -> c.streakNumColor = v);
                this.color("Background", () -> c.streakBgColor, v -> c.streakBgColor = v);
                this.color("Accent", () -> c.streakAccentColor, v -> c.streakAccentColor = v);
                this.button(() -> "Reset position", () -> c.streakAutoPos = true);
                this.button(() -> "Reset streak to 0", ProfitTracker::lose);
                this.button(() -> "+1 win (test)", ProfitTracker::win);
                break;
            }
            case 5: {
                this.toggle("Track tax lost", () -> c.taxTrack, v -> c.taxTrack = v);
                this.toggle("Show tax HUD", () -> c.taxHud, v -> c.taxHud = v);
                this.toggle("Estimate 2%", () -> c.taxEstimate, v -> c.taxEstimate = v);
                this.toggle("Accent bar", () -> c.taxHudAccentBar, v -> c.taxHudAccentBar = v);
                this.toggle("Border", () -> c.taxHudBorder, v -> c.taxHudBorder = v);
                this.toggle("Rainbow", () -> c.taxHudRainbow, v -> c.taxHudRainbow = v);
                this.toggle("Show paused", () -> c.taxHudShowPaused, v -> c.taxHudShowPaused = v);
                this.stepper("Size", () -> c.taxHudScale, v -> c.taxHudScale = (float)v, 0.1, 0.6, 2.0, "%.1fx");
                this.stepper("Opacity", () -> c.taxHudBgOpacity, v -> c.taxHudBgOpacity = (int)Math.round(v), 5.0, 0.0, 100.0, "%.0f%%");
                this.skip();
                this.textField("Title text", () -> c.taxHudTitleText, v -> c.taxHudTitleText = v);
                this.color("Title", () -> c.taxHudTitleColor, v -> c.taxHudTitleColor = v);
                this.color("Amount", () -> c.taxHudColor, v -> c.taxHudColor = v);
                this.color("Zero", () -> c.taxHudZeroColor, v -> c.taxHudZeroColor = v);
                this.color("Background", () -> c.taxHudBgColor, v -> c.taxHudBgColor = v);
                this.color("Accent", () -> c.taxHudAccent, v -> c.taxHudAccent = v);
                this.button(() -> "Reset position", () -> c.taxHudAutoPos = true);
                this.button(() -> this.taxResetArmed ? "Click again: reset!" : "Reset tax total", () -> {
                    if (this.taxResetArmed) {
                        ProfitTracker.resetTax();
                        this.taxResetArmed = false;
                    }
                    else {
                        this.taxResetArmed = true;
                    }
                    return;
                });
                break;
            }
            case 6: {
                this.toggle("Count /sell", () -> c.sellCount, v -> c.sellCount = v);
                this.stringCycle("Sell lines", SettingsScreen.SELL_MODES, SettingsScreen.SELL_MODE_NAMES, () -> c.sellMode, v -> c.sellMode = v);
                this.toggle("'sold' msgs", () -> c.sellAnyTime, v -> c.sellAnyTime = v);
                this.skip();
                this.toggle("Remove AH buys", () -> c.buyCount, v -> c.buyCount = v);
                this.button(() -> "Edit profit...", () -> {
                    DonutPayConfig.save();
                    this.minecraft.setScreenAndShow((Screen)new EditProfitScreen(this));
                    return;
                });
                break;
            }
            case 7: {
                this.toggle("Show popup", () -> c.popupEnabled, v -> c.popupEnabled = v);
                this.amountRow("Popup min", () -> c.popupMin, v -> c.popupMin = v);
                this.stepper("Duration", () -> c.popupDurationSec, v -> c.popupDurationSec = (float)v, 0.5, 1.0, 10.0, "%.1fs");
                this.stepper("Size", () -> c.popupScale, v -> c.popupScale = (float)v, 0.1, 0.5, 3.0, "%.1fx");
                this.toggle("Bigger = cooler", () -> c.popupTiers, v -> c.popupTiers = v);
                this.toggle("Skin face", () -> c.popupShowFace, v -> c.popupShowFace = v);
                this.toggle("+ before amount", () -> c.popupShowPlus, v -> c.popupShowPlus = v);
                this.toggle("Count-up amount", () -> c.popupCountUp, v -> c.popupCountUp = v);
                this.toggle("Timer bar", () -> c.popupTimerBar, v -> c.popupTimerBar = v);
                this.color("Timer color", () -> c.popupBarColor, v -> c.popupBarColor = v);
                this.stringCycle("Position", SettingsScreen.PRESETS, SettingsScreen.PRESET_NAMES, () -> c.popupPreset, v -> c.popupPreset = v);
                this.button(() -> "Reset position", () -> {
                    c.popupPreset = "custom";
                    c.popupX = 0.5;
                    c.popupY = 0.03;
                    return;
                });
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                    return;
                });
                this.button(() -> "Test small $500K", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test(500000L);
                    this.onClose();
                    return;
                });
                this.button(() -> "Test huge $20B", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test(20000000000L);
                    this.onClose();
                    return;
                });
                this.button(() -> "Reset popup best", () -> c.popupBest = 0L);
                break;
            }
            case 8: {
                this.stringCycle("Style", SettingsScreen.STYLES, SettingsScreen.STYLE_NAMES, () -> c.popupStyle, v -> c.popupStyle = v);
                this.toggle("Gradient", () -> c.popupBgGradient, v -> c.popupBgGradient = v);
                this.color("Background", () -> c.popupBgColor, v -> c.popupBgColor = v);
                this.color("Gradient end", () -> c.popupBgColor2, v -> c.popupBgColor2 = v);
                this.color("Border", () -> c.popupBorderColor, v -> c.popupBorderColor = v);
                this.toggle("Rainbow border", () -> c.popupRainbow, v -> c.popupRainbow = v);
                this.stepper("Opacity", () -> c.popupBgOpacity, v -> c.popupBgOpacity = (int)Math.round(v), 5.0, 20.0, 100.0, "%.0f%%");
                this.stepper("Border width", () -> c.popupBorderWidth, v -> c.popupBorderWidth = (int)Math.round(v), 1.0, 1.0, 3.0, "%.0fpx");
                this.toggle("Glow", () -> c.popupGlow, v -> c.popupGlow = v);
                this.stepper("Glow strength", () -> c.popupGlowStrength, v -> c.popupGlowStrength = (int)Math.round(v), 25.0, 0.0, 300.0, "%.0f%%");
                this.toggle("Shine", () -> c.popupShine, v -> c.popupShine = v);
                this.toggle("Sparkles", () -> c.popupSparkles, v -> c.popupSparkles = v);
                this.stepper("Sparkle count", () -> c.popupSparkleCount, v -> c.popupSparkleCount = (int)Math.round(v), 2.0, 2.0, 24.0, "%.0f");
                this.stepper("Face size", () -> c.popupFaceSize, v -> c.popupFaceSize = (int)Math.round(v), 2.0, 12.0, 40.0, "%.0fpx");
                this.toggle("Face border", () -> c.popupFaceBorder, v -> c.popupFaceBorder = v);
                this.toggle("Face bounce", () -> c.popupFaceBounce, v -> c.popupFaceBounce = v);
                break;
            }
            case 9: {
                this.color("Name color", () -> c.popupNameColor, v -> c.popupNameColor = v);
                this.color("Amount color", () -> c.popupAmountColor, v -> c.popupAmountColor = v);
                this.stepper("Name size", () -> c.popupNameScale, v -> c.popupNameScale = (float)v, 0.1, 0.5, 2.5, "%.1fx");
                this.stepper("Amount size", () -> c.popupAmountScale, v -> c.popupAmountScale = (float)v, 0.1, 0.5, 2.5, "%.1fx");
                this.toggle("Bold", () -> c.popupBold, v -> c.popupBold = v);
                this.toggle("Text shadow", () -> c.popupTextShadow, v -> c.popupTextShadow = v);
                this.toggle("Rainbow amount", () -> c.popupAmountRainbow, v -> c.popupAmountRainbow = v);
                this.toggle("Pulsing amount", () -> c.popupAmountPulse, v -> c.popupAmountPulse = v);
                this.toggle("Title on top", () -> c.popupTitleOn, v -> c.popupTitleOn = v);
                this.color("Title color", () -> c.popupTitleColor, v -> c.popupTitleColor = v);
                this.textField("Title text", () -> c.popupTitleText, v -> c.popupTitleText = v);
                this.toggle("Message after name", () -> c.popupMessageOn, v -> c.popupMessageOn = v);
                this.skip();
                this.textField("Message", () -> c.popupMessageText, v -> c.popupMessageText = v);
                this.toggle("Record tag", () -> c.popupRecordTag, v -> c.popupRecordTag = v);
                this.color("Record color", () -> c.popupRecordColor, v -> c.popupRecordColor = v);
                this.textField("Record text", () -> c.popupRecordText, v -> c.popupRecordText = v);
                break;
            }
            case 10: {
                this.stringCycle("Come in", SettingsScreen.POPUP_ANIMS, SettingsScreen.POPUP_ANIM_NAMES, () -> c.popupAnim, v -> c.popupAnim = v);
                this.stepper("Come in time", () -> c.popupAnimInMs, v -> c.popupAnimInMs = (int)Math.round(v), 20.0, 60.0, 1200.0, "%.0fms");
                this.stringCycle("Leave", SettingsScreen.OUT_ANIMS, SettingsScreen.OUT_NAMES, () -> c.popupAnimOut, v -> c.popupAnimOut = v);
                this.stepper("Leave time", () -> c.popupAnimOutMs, v -> c.popupAnimOutMs = (int)Math.round(v), 20.0, 60.0, 1500.0, "%.0fms");
                this.stringCycle("While showing", SettingsScreen.IDLE, SettingsScreen.IDLE_NAMES, () -> c.popupIdle, v -> c.popupIdle = v);
                this.toggle("Shake on arrival", () -> c.popupArrivalShake, v -> c.popupArrivalShake = v);
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                    return;
                });
                break;
            }
            case 11: {
                this.toggle("Light rays", () -> c.fxRays, v -> c.fxRays = v);
                this.toggle("Shockwave", () -> c.fxShockwave, v -> c.fxShockwave = v);
                this.toggle("Screen flash", () -> c.fxFlash, v -> c.fxFlash = v);
                this.stepper("Flash power", () -> c.fxFlashStrength, v -> c.fxFlashStrength = (int)Math.round(v), 5.0, 5.0, 90.0, "%.0f%%");
                this.toggle("Vignette", () -> c.fxVignette, v -> c.fxVignette = v);
                this.color("Vignette color", () -> c.fxVignetteColor, v -> c.fxVignetteColor = v);
                this.toggle("Lightning", () -> c.fxLightning, v -> c.fxLightning = v);
                this.toggle("Twinkle stars", () -> c.fxStars, v -> c.fxStars = v);
                this.toggle("Confetti", () -> c.fxConfetti, v -> c.fxConfetti = v);
                this.stepper("Confetti amount", () -> c.fxConfettiCount, v -> c.fxConfettiCount = (int)Math.round(v), 10.0, 10.0, 200.0, "%.0f");
                this.stringCycle("Confetti", SettingsScreen.CONF_FROM, SettingsScreen.CONF_FROM_NAMES, () -> c.fxConfettiFrom, v -> c.fxConfettiFrom = v);
                this.skip();
                this.toggle("Money rain", () -> c.fxMoneyRain, v -> c.fxMoneyRain = v);
                this.stepper("Money amount", () -> c.fxMoneyCount, v -> c.fxMoneyCount = (int)Math.round(v), 5.0, 5.0, 100.0, "%.0f");
                this.color("Money color", () -> c.fxMoneyColor, v -> c.fxMoneyColor = v);
                this.skip();
                this.toggle("Game particles", () -> c.fxWorld, v -> c.fxWorld = v);
                this.stringCycle("Particle", SettingsScreen.WORLD, SettingsScreen.WORLD_NAMES, () -> c.fxWorldParticle, v -> c.fxWorldParticle = v);
                this.stepper("Particle amount", () -> c.fxWorldCount, v -> c.fxWorldCount = (int)Math.round(v), 1.0, 1.0, 12.0, "%.0f");
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                    return;
                });
                break;
            }
            case 12: {
                this.toggle("Fireworks", () -> c.fxFireworks, v -> c.fxFireworks = v);
                this.stepper("Rockets", () -> c.fxFireworkBursts, v -> c.fxFireworkBursts = (int)Math.round(v), 1.0, 1.0, 10.0, "%.0f");
                this.stepper("Size", () -> c.fxFireworkSize, v -> c.fxFireworkSize = (int)Math.round(v), 10.0, 30.0, 300.0, "%.0f%%");
                this.stringCycle("Shape", SettingsScreen.SHAPES, SettingsScreen.SHAPE_NAMES, () -> c.fxFireworkShape, v -> c.fxFireworkShape = v);
                this.stringCycle("Where", SettingsScreen.WHERE, SettingsScreen.WHERE_NAMES, () -> c.fxFireworkWhere, v -> c.fxFireworkWhere = v);
                this.stringCycle("Colors", SettingsScreen.FW_COLORS, SettingsScreen.FW_COLOR_NAMES, () -> c.fxFireworkColors, v -> c.fxFireworkColors = v);
                this.color("Custom color", () -> c.fxFireworkColor, v -> c.fxFireworkColor = v);
                this.toggle("Sparkle trails", () -> c.fxFireworkTrail, v -> c.fxFireworkTrail = v);
                this.toggle("Crackle", () -> c.fxFireworkCrackle, v -> c.fxFireworkCrackle = v);
                this.toggle("Firework sounds", () -> c.fxFireworkSound, v -> c.fxFireworkSound = v);
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                    return;
                });
                break;
            }
            case 13: {
                this.toggle("Popup sound", () -> c.soundEnabled, v -> c.soundEnabled = v);
                this.soundCycle("Sound", () -> c.soundId, v -> c.soundId = v);
                this.soundCycle("2nd sound", () -> c.soundId2, v -> c.soundId2 = v);
                this.stepper("2nd delay", () -> c.sound2DelayMs, v -> c.sound2DelayMs = (int)Math.round(v), 50.0, 0.0, 1500.0, "%.0fms");
                this.stepper("Volume", () -> c.soundVolume, v -> c.soundVolume = (int)Math.round(v), 10.0, 0.0, 200.0, "%.0f%%");
                this.stepper("Pitch", () -> c.soundPitch, v -> c.soundPitch = (float)v, 0.1, 0.5, 2.0, "%.1f");
                this.stepper("Repeat", () -> c.soundRepeat, v -> c.soundRepeat = (int)Math.round(v), 1.0, 1.0, 4.0, "%.0fx");
                this.toggle("Also when queued", () -> c.soundForQueued, v -> c.soundForQueued = v);
                this.button(() -> "Preview popup sound", Sounds::playPopup);
                this.skip();
                this.toggle("Confirm sound", () -> c.confirmSoundEnabled, v -> c.confirmSoundEnabled = v);
                this.soundCycle("Confirm", () -> c.confirmSoundId, v -> c.confirmSoundId = v);
                this.button(() -> "Preview confirm sound", Sounds::playConfirm);
                break;
            }
            case 14: {
                this.toggle("Ask before /pay", () -> c.confirmEnabled, v -> c.confirmEnabled = v);
                this.amountRow("Ask from", () -> c.confirmMin, v -> c.confirmMin = v);
                this.stepper("Delay", () -> c.confirmDelaySec, v -> c.confirmDelaySec = (float)v, 0.5, 0.0, 5.0, "%.1fs");
                this.stepper("Tax %", () -> c.confirmTaxPercent, v -> c.confirmTaxPercent = (float)v, 0.5, 0.0, 10.0, "%.1f");
                this.toggle("Show tax", () -> c.confirmShowTax, v -> c.confirmShowTax = v);
                this.toggle("Skin face", () -> c.confirmShowFace, v -> c.confirmShowFace = v);
                this.toggle("Rainbow border", () -> c.confirmRainbow, v -> c.confirmRainbow = v);
                this.stepper("Dim screen", () -> c.confirmDim, v -> c.confirmDim = (int)Math.round(v), 5.0, 0.0, 100.0, "%.0f%%");
                this.color("Accent", () -> c.confirmAccent, v -> c.confirmAccent = v);
                this.color("Background", () -> c.confirmBg, v -> c.confirmBg = v);
                this.color("Name", () -> c.confirmNameColor, v -> c.confirmNameColor = v);
                this.color("Amount", () -> c.confirmAmountColor, v -> c.confirmAmountColor = v);
                this.color("Confirm btn", () -> c.confirmOkColor, v -> c.confirmOkColor = v);
                this.color("Cancel btn", () -> c.confirmCancelColor, v -> c.confirmCancelColor = v);
                this.button(() -> "Test confirm screen", () -> {
                    DonutPayConfig.save();
                    this.minecraft.setScreenAndShow((Screen)new ConfirmPayScreen(this, "ExamplePlayer", 10000000000L, null));
                    return;
                });
                break;
            }
        }
        final int perPage = this.rowsPerPage * 2;
        this.pages = Math.max(1, (this.idx + perPage - 1) / perPage);
        if (this.page >= this.pages) {
            this.page = this.pages - 1;
        }
        final int onPage = Math.min(perPage, this.idx - this.page * perPage);
        this.usedRows = Math.max(0, (onPage + 1) / 2);
        if (this.pages > 1) {
            final int by = this.py + this.ph - 22;
            final Ui.Btn prev = new Ui.Btn(this.cx0 + this.contentW - 110, by, 22, 15, () -> "<", SettingsScreen::accent, () -> {
                this.page = Math.floorMod(this.page - 1, this.pages);
                this.rebuildWidgets();
                return;
            });
            final Ui.Btn next = new Ui.Btn(this.cx0 + this.contentW - 22, by, 22, 15, () -> ">", SettingsScreen::accent, () -> {
                this.page = Math.floorMod(this.page + 1, this.pages);
                this.rebuildWidgets();
                return;
            });
            prev.noIntro();
            next.noIntro();
            this.addRenderableWidget((GuiEventListener)prev);
            this.addRenderableWidget((GuiEventListener)next);
        }
        this.addRenderableWidget((GuiEventListener)new Ui.End());
        this.introPlayed = true;
    }
    
    private int[] cell() {
        final int perPage = this.rowsPerPage * 2;
        final int slot = this.idx++;
        this.curVisible = (slot / perPage == this.page);
        final int in = slot % perPage;
        return new int[] { this.cx0 + in % 2 * (this.colW + 6), this.cy0 + in / 2 * 22 };
    }
    
    private void skip() {
        ++this.idx;
    }
    
    private void add(final AbstractWidget w) {
        if (this.curVisible) {
            this.addRenderableWidget((GuiEventListener)w);
        }
    }
    
    private int stagger() {
        return 60 + (this.idx - 1) % (this.rowsPerPage * 2) * 22;
    }
    
    private void toggle(final String label, final BooleanSupplier get, final Consumer<Boolean> set) {
        final int[] p = this.cell();
        this.add(new Ui.Toggle(p[0], p[1], this.colW, label, get, v -> {
            set.accept(v);
            DonutPayConfig.save();
        }, SettingsScreen::accent).delayed(this.stagger()));
    }
    
    private void button(final Supplier<String> label, final Runnable run) {
        final int[] p = this.cell();
        this.add(new Ui.Btn(p[0], p[1], this.colW, 20, label, SettingsScreen::accent, () -> {
            run.run();
            DonutPayConfig.save();
        }).delayed(this.stagger()));
    }
    
    private void stepper(final String label, final DoubleSupplier get, final DoubleConsumer set, final double step, final double min, final double max, final String fmt) {
        final int[] p = this.cell();
        this.add(new Ui.Stepper(p[0], p[1], this.colW, label, get, v -> {
            set.accept(v);
            DonutPayConfig.save();
        }, step, min, max, fmt).delayed(this.stagger()));
    }
    
    private void soundCycle(final String label, final Supplier<String> get, final Consumer<String> set) {
        final int[] p = this.cell();
        this.add(new Ui.Cycle(p[0], p[1], this.colW, label, () -> Sounds.byKey(get.get()).label(), () -> {
            set.accept(Sounds.step(get.get(), 1).key());
            DonutPayConfig.save();
            Sounds.play(get.get());
        }, () -> {
            set.accept(Sounds.step(get.get(), -1).key());
            DonutPayConfig.save();
            Sounds.play(get.get());
        }, SettingsScreen::accent).delayed(this.stagger()));
    }
    
    private static String trimNum(final double d) {
        return (d == Math.floor(d)) ? Long.toString((long)d) : Double.toString(d);
    }
    
    private void numberField(final String label, final Supplier<String> get, final Consumer<String> set) {
        final int[] p = this.cell();
        final int d = this.stagger();
        this.add(new Ui.Label(p[0], p[1], this.colW, 20, label).delayed(d));
        final Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 58, p[1], this.colW - 58, 20, (Component)Component.literal(label));
        box.delayed(d);
        box.setMaxLength(9);
        box.setValue((String)get.get());
        box.setResponder(s -> {
            set.accept(s);
            DonutPayConfig.save();
            return;
        });
        this.add((AbstractWidget)box);
    }
    
    private void amountRow(final String label, final LongSupplier get, final LongConsumer set) {
        final int[] p = this.cell();
        final int d = this.stagger();
        if (!this.curVisible) {
            return;
        }
        AmountInput.add(w -> this.addRenderableWidget((GuiEventListener)w), p[0], p[1], this.colW, 58, label, get, set, d);
    }
    
    private void themeCycle(final DonutPayConfig c) {
        final int[] p = this.cell();
        final Runnable next = () -> this.applyTheme(c, 1);
        final Runnable prev = () -> this.applyTheme(c, -1);
        this.add(new Ui.Cycle(p[0], p[1], this.colW, "Theme", () -> {
            int i = 0;
            while (i < SettingsScreen.THEME_KEYS.length) {
                if (SettingsScreen.THEME_KEYS[i].equals(c.uiTheme)) {
                    return SettingsScreen.THEME_NAMES[i];
                }
                else {
                    ++i;
                }
            }
            return "Custom";
        }, next, prev, SettingsScreen::accent).delayed(this.stagger()));
    }
    
    private void applyTheme(final DonutPayConfig c, final int dir) {
        int i = -1;
        for (int k = 0; k < SettingsScreen.THEME_KEYS.length; ++k) {
            if (SettingsScreen.THEME_KEYS[k].equals(c.uiTheme)) {
                i = k;
            }
        }
        final int n = Math.floorMod(i + dir, SettingsScreen.THEME_KEYS.length);
        c.uiTheme = SettingsScreen.THEME_KEYS[n];
        c.uiBgTop = SettingsScreen.THEME_COLORS[n][0];
        c.uiBgBottom = SettingsScreen.THEME_COLORS[n][1];
        c.uiAccent = SettingsScreen.THEME_COLORS[n][2];
        DonutPayConfig.save();
        Ui.later(() -> {
            if (this.minecraft != null && this.minecraft.gui.screen() == this) {
                this.rebuildWidgets();
            }
        });
    }
    
    private void stringCycle(final String label, final String[] keys, final String[] names, final Supplier<String> get, final Consumer<String> set) {
        final int[] p = this.cell();
        final Runnable next = () -> shiftKey(keys, get, set, 1);
        final Runnable prev = () -> shiftKey(keys, get, set, -1);
        this.add(new Ui.Cycle(p[0], p[1], this.colW, label, () -> {
            int i = 0;
            while (i < keys.length) {
                if (keys[i].equals(get.get())) {
                    return names[i];
                }
                else {
                    ++i;
                }
            }
            return names[0];
        }, next, prev, SettingsScreen::accent).delayed(this.stagger()));
    }
    
    private static void shiftKey(final String[] keys, final Supplier<String> get, final Consumer<String> set, final int dir) {
        int i = 0;
        for (int k = 0; k < keys.length; ++k) {
            if (keys[k].equals(get.get())) {
                i = k;
                break;
            }
        }
        set.accept(keys[Math.floorMod(i + dir, keys.length)]);
        DonutPayConfig.save();
    }
    
    private void color(final String label, final Supplier<String> get, final Consumer<String> set) {
        final int[] p = this.cell();
        final int d = this.stagger();
        this.add(new Ui.Label(p[0], p[1], this.colW, 20, label).delayed(d));
        final Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 66, p[1], this.colW - 66 - 24, 20, (Component)Component.literal(label));
        box.delayed(d);
        box.setMaxLength(7);
        box.setValue((String)get.get());
        box.setResponder(s -> {
            if (DonutPayConfig.validHex(s)) {
                set.accept(DonutPayConfig.normalize(s));
                DonutPayConfig.save();
            }
            return;
        });
        this.add((AbstractWidget)box);
        final int x = p[0] + this.colW - 22;
        final int y = p[1];
        final Ui.AnimEditBox obj = box;
        Objects.requireNonNull(obj);
        final Supplier<String> get2 = obj::getValue;
        final Ui.AnimEditBox obj2 = box;
        Objects.requireNonNull(obj2);
        this.add(new Ui.Swatch(x, y, get2, obj2::setValue).delayed(d));
    }
    
    private void textField(final String label, final Supplier<String> get, final Consumer<String> set) {
        if (this.idx % 2 == 1) {
            ++this.idx;
        }
        final int[] p = this.cell();
        ++this.idx;
        final int d = this.stagger();
        final int w = this.colW * 2 + 6;
        this.add(new Ui.Label(p[0], p[1], 70, 20, label).delayed(d));
        final Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 72, p[1], w - 72, 20, (Component)Component.literal(label));
        box.delayed(d);
        box.setMaxLength(32);
        box.setValue((get.get() == null) ? "" : get.get());
        box.setResponder(s -> {
            set.accept(s);
            DonutPayConfig.save();
            return;
        });
        this.add((AbstractWidget)box);
    }
    
    private void particles(final GuiGraphicsExtractor g, final DonutPayConfig c, final long now, final float a, final int accent) {
        final String style = (c.uiParticleStyle == null) ? "dots" : c.uiParticleStyle;
        if (style.equals("off")) {
            return;
        }
        for (int n = Mth.clamp(c.uiParticleCount, 0, 60), i = 0; i < n; ++i) {
            final float sp = 0.6f + i % 4 * 0.25f;
            final String s = style;
            switch (s) {
                case "snow": {
                    final float fy = (now * 0.012f * sp + i * 41) % this.ph;
                    final float fx = i * 53 % this.pw + (float)Math.sin(now / 900.0 + i) * 6.0f;
                    final int x = this.px + Mth.clamp((int)fx, 0, this.pw - 3);
                    final int y = this.py + (int)fy;
                    g.fill(x, y, x + 2, y + 2, Gfx.argb(0.28f * a, 16777215));
                    break;
                }
                case "stars": {
                    final int x2 = this.px + (i * 97 + 13) % (this.pw - 4);
                    final int y2 = this.py + (i * 61 + 7) % (this.ph - 4);
                    final float tw = 0.5f + 0.5f * (float)Math.sin(now / 400.0 + i * 1.7);
                    g.fill(x2, y2, x2 + 1, y2 + 1, Gfx.argb(0.55f * tw * a, 16777215));
                    if (tw > 0.8f) {
                        final int arm = Gfx.argb(0.3f * a, 16777215);
                        g.fill(x2 - 1, y2, x2, y2 + 1, arm);
                        g.fill(x2 + 1, y2, x2 + 2, y2 + 1, arm);
                        g.fill(x2, y2 - 1, x2 + 1, y2, arm);
                        g.fill(x2, y2 + 1, x2 + 1, y2 + 2, arm);
                    }
                    break;
                }
                case "bubbles": {
                    final float fy = this.ph - (now * 0.018f * sp + i * 43) % this.ph;
                    final float fx = i * 59 % this.pw + (float)Math.sin(now / 700.0 + i) * 5.0f;
                    final int x = this.px + Mth.clamp((int)fx, 0, this.pw - 6);
                    final int y = this.py + (int)fy;
                    Gfx.outline(g, x, y, 5, 5, Gfx.argb(0.25f * a, accent));
                    break;
                }
                case "embers": {
                    final float fy = this.ph - (now * 0.022f * sp + i * 29) % this.ph;
                    final float fx = i * 71 % this.pw + (float)Math.sin(now / 500.0 + i * 2) * 8.0f;
                    final int x = this.px + Mth.clamp((int)fx, 0, this.pw - 3);
                    final int y = this.py + (int)fy;
                    final float life = fy / this.ph;
                    g.fill(x, y, x + 2, y + 2, Gfx.argb(0.5f * (1.0f - life) * a, Gfx.lerp(16756736, 16723984, life) & 0xFFFFFF));
                    break;
                }
                default: {
                    final float fx2 = (i * 53 + now * (0.006f + i % 3 * 0.004f)) % this.pw;
                    final float fy2 = this.ph - (now * (0.012f + i % 4 * 0.006f) + i * 37) % this.ph;
                    g.fill(this.px + (int)fx2, this.py + (int)fy2, this.px + (int)fx2 + 2, this.py + (int)fy2 + 2, Gfx.argb(0.12f * a, accent));
                    break;
                }
            }
        }
    }
    
    private void paint(final GuiGraphicsExtractor g, final int mx, final int my) {
        final DonutPayConfig c = DonutPayConfig.get();
        final long now = System.currentTimeMillis();
        final int accent = accent();
        final float a = Ui.globalAlpha;
        final int edge = c.uiBorderRainbow ? Gfx.rainbow(now, 0.0f) : accent;
        for (int i = 5; i >= 1; --i) {
            Gfx.rounded(g, this.px - i, this.py - i, this.pw + 2 * i, this.ph + 2 * i, Gfx.argb(0.06f * a, 0));
        }
        if (c.uiGlowBorder) {
            final float pulse = 0.7f + 0.3f * (float)Math.sin(now / 420.0);
            for (int j = 6; j >= 2; --j) {
                Gfx.rounded(g, this.px - j, this.py - j, this.pw + 2 * j, this.ph + 2 * j, Gfx.argb(0.035f * (7 - j) * pulse * a, edge));
            }
        }
        Gfx.rounded(g, this.px - 1, this.py - 1, this.pw + 2, this.ph + 2, Gfx.argb(0.85f * a, edge));
        final float op = c.uiBgOpacity / 100.0f;
        final int top = Gfx.shade(DonutPayConfig.rgb(c.uiBgTop), c.uiBrightness);
        final int bot = Gfx.shade(DonutPayConfig.rgb(c.uiBgBottom), c.uiBrightness);
        final String uiBgStyle = c.uiBgStyle;
        switch (uiBgStyle) {
            case "solid": {
                g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, Gfx.argb(op * a, top));
                break;
            }
            case "glass": {
                Gfx.vgradient(g, this.px, this.py, this.pw, this.ph, Gfx.argb(Math.min(op, 0.55f) * a, top), Gfx.argb(Math.min(op, 0.35f) * a, bot));
                g.fill(this.px, this.py, this.px + this.pw, this.py + 28, Gfx.argb(0.06f * a, 16777215));
                break;
            }
            case "grid": {
                Gfx.vgradient(g, this.px, this.py, this.pw, this.ph, Gfx.argb(op * a, top), Gfx.argb(op * a, bot));
                final int off = (int)(now / 60L % 16L);
                for (int gx = this.px + 16 - off; gx < this.px + this.pw; gx += 16) {
                    g.fill(gx, this.py, gx + 1, this.py + this.ph, Gfx.argb(0.05f * a, 16777215));
                }
                for (int gy = this.py + 16 - off; gy < this.py + this.ph; gy += 16) {
                    g.fill(this.px, gy, this.px + this.pw, gy + 1, Gfx.argb(0.05f * a, 16777215));
                }
                break;
            }
            case "stripes": {
                Gfx.vgradient(g, this.px, this.py, this.pw, this.ph, Gfx.argb(op * a, top), Gfx.argb(op * a, bot));
                final int off = (int)(now / 80L % 24L);
                for (int sx = this.px - 24 + off; sx < this.px + this.pw; sx += 24) {
                    final int l = Math.max(sx, this.px);
                    final int r = Math.min(sx + 10, this.px + this.pw);
                    if (l < r) {
                        g.fill(l, this.py, r, this.py + this.ph, Gfx.argb(0.04f * a, 16777215));
                    }
                }
                break;
            }
            case "aurora": {
                Gfx.vgradient(g, this.px, this.py, this.pw, this.ph, Gfx.argb(op * a, top), Gfx.argb(op * a, bot));
                final int[] cols = { accent, this.cat.rgb, 5945599 };
                for (int b = 0; b < 3; ++b) {
                    final float k = 0.5f + 0.5f * (float)Math.sin(now / 1900.0 + b * 2.1);
                    final int by = this.py + 30 + (int)(k * (this.ph - 80));
                    for (int s = 0; s < 14; ++s) {
                        final float edgeFade = 1.0f - Math.abs(s - 7) / 7.0f;
                        g.fill(this.px, by + s, this.px + this.pw, by + s + 1, Gfx.argb(0.07f * edgeFade * a, cols[b]));
                    }
                }
                break;
            }
            default: {
                Gfx.vgradient(g, this.px, this.py, this.pw, this.ph, Gfx.argb(op * a, top), Gfx.argb(op * a, bot));
                break;
            }
        }
        this.particles(g, c, now, a, accent);
        if (c.uiScanlines) {
            for (int y = this.py + 1; y < this.py + this.ph; y += 3) {
                g.fill(this.px, y, this.px + this.pw, y + 1, Gfx.argb(0.05f * a, 0));
            }
        }
        g.fill(this.px, this.py + 28, this.px + 96, this.py + this.ph, Gfx.argb(0.28f * a, 0));
        g.fill(this.px + 96, this.py + 28, this.px + 96 + 1, this.py + this.ph, Gfx.argb(0.3f * a, accent));
        final int sel = this.cat.ordinal();
        final float targetY = (float)(this.py + 34 + sel * this.catStep);
        if (this.indicatorY < 0.0f) {
            this.indicatorY = targetY;
        }
        this.indicatorY += (targetY - this.indicatorY) * 0.3f;
        g.fill(this.px + 2, (int)this.indicatorY + 1, this.px + 5, (int)this.indicatorY + this.catStep - 3, Gfx.argb(a, this.cat.rgb));
        final String title = "Ehxy's DonutSMP Mod";
        final float ts = 1.3f;
        int tx = this.px + 8;
        final String hs = (c.uiHeaderStyle == null) ? "wave" : c.uiHeaderStyle;
        for (int m = 0; m < title.length(); ++m) {
            final String ch = String.valueOf(title.charAt(m));
            final String s3 = hs;
            final int col = switch (s3) {
                case "rainbow" -> Gfx.rainbow(now, m * 0.035f);
                case "accent" -> accent;
                case "gradient" -> Gfx.lerp(accent, this.cat.rgb, m / (float)title.length()) & 0xFFFFFF;
                default -> Gfx.lerp(accent, 16777215, 0.35f + 0.35f * (float)Math.sin(now / 250.0 - m * 0.5)) & 0xFFFFFF;
            };
            final int dy = hs.equals("wave") ? Math.round((float)Math.sin(now / 220.0 - m * 0.55) * 1.5f) : 0;
            Gfx.text(g, this.font, ch, tx, this.py + 8 + dy, ts, col, a, true);
            tx += Math.max(1, (int)Math.ceil(this.font.width(ch) * ts));
        }
        final int shineX = this.px + (int)(now % 2400L / 2400.0f * (this.pw + 60)) - 30;
        final int sl = Math.max(shineX, this.px);
        final int sr = Math.min(shineX + 24, this.px + this.pw);
        if (sl < sr) {
            g.fill(sl, this.py + 1, sr, this.py + 27, Gfx.argb(0.07f * a, 16777215));
        }
        for (int segs = 44, s2 = 0; s2 < segs; ++s2) {
            final int x1 = this.px + s2 * this.pw / segs;
            final int x2 = this.px + (s2 + 1) * this.pw / segs;
            final int col2 = c.uiRainbow ? Gfx.rainbow(now, s2 / (float)segs) : accent;
            g.fill(x1, this.py + 26, x2, this.py + 28, Gfx.argb(a, col2));
        }
        final int lw = Gfx.width(this.font, this.cat.label, 1.15f);
        Gfx.text(g, this.font, this.cat.label, this.cx0, this.py + 33, 1.15f, this.cat.rgb, a, true);
        Gfx.fitText(g, this.font, this.cat.desc, this.cx0 + lw + 8, this.py + 35, 0.85f, Math.max(20, this.contentW - lw - 8), 11184810, a);
        g.fill(this.cx0, this.py + 46, this.cx0 + (int)(this.contentW * Ui.easeOut((now - this.anim.opened) / 400.0f)), this.py + 47, Gfx.argb(0.55f * a, this.cat.rgb));
        if (this.pages > 1) {
            final String pg = this.page + 1 + " / " + this.pages;
            final int bx = this.cx0 + this.contentW - 110 + 22;
            final int bw = this.contentW - 22 - (this.contentW - 110 + 22);
            Gfx.text(g, this.font, pg, bx + (bw - Gfx.width(this.font, pg, 1.0f)) / 2, this.py + this.ph - 18, 1.0f, 16777215, a, true);
            for (int i2 = 0; i2 < this.pages; ++i2) {
                final int dx = bx + bw / 2 - this.pages * 4 + i2 * 8;
                g.fill(dx, this.py + this.ph - 7, dx + 5, this.py + this.ph - 5, Gfx.argb(((i2 == this.page) ? 0.9f : 0.25f) * a, accent));
            }
        }
        final int below = this.cy0 + this.usedRows * 22 + 6;
        if (this.cat == Cat.CHAT && a > 0.95f && this.page == 0) {
            g.text(this.font, "Preview", this.cx0, below, -7829368, true);
            g.text(this.font, ChatFormat.received("ExamplePlayer", "$5B"), this.cx0, below + 12, -1, true);
            g.text(this.font, ChatFormat.sent("ExamplePlayer", "$1M", "(+$20K tax)"), this.cx0, below + 24, -1, true);
        }
        if (this.cat == Cat.FILTER) {
            final String info = c.filterEnabled ? ("Payments below $" + Money.format(c.filterMinValue()) + " are hidden in chat.") : "Filter is off: all payments are shown.";
            Gfx.text(g, this.font, info, this.cx0, below + 2, 1.0f, 14540253, a, true);
            Gfx.text(g, this.font, "Hidden payments still count for the profit and the popup.", this.cx0, below + 14, 0.9f, 8947848, a, true);
        }
        if (this.cat == Cat.TAX && this.page == 0) {
            Gfx.text(g, this.font, "Tax lost so far: $" + Money.format(ProfitTracker.getTaxLost()), this.cx0, below, 1.0f, 16744576, a, true);
        }
        if (this.cat == Cat.SELLBUY) {
            Gfx.text(g, this.font, "After /sell the $ lines in chat are added to your profit.", this.cx0, below + 2, 0.85f, 8947848, a, true);
            Gfx.text(g, this.font, "Auction buys (\"You bought 1 Elytra for $ 689M\") are taken off the profit.", this.cx0, below + 13, 0.85f, 8947848, a, true);
        }
        if (this.cat == Cat.POPUP && c.popupBest > 0L && this.page == 0) {
            Gfx.text(g, this.font, "Biggest payment so far: $" + Money.format(c.popupBest), this.cx0, below, 0.9f, 16767078, a, true);
        }
        Gfx.fitText(g, this.font, "Tip: click a color square for presets, or type a hex code like #FF0000", this.cx0, this.py + this.ph - 10, 0.7f, this.contentW - ((this.pages > 1) ? 120 : 0), 8947848, a);
    }
    
    public void onClose() {
        DonutPayConfig.save();
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
    
    static {
        BG_STYLES = new String[] { "gradient", "solid", "glass", "grid", "stripes", "aurora" };
        BG_STYLE_NAMES = new String[] { "Gradient", "Solid", "Glass", "Grid", "Stripes", "Aurora" };
        INTRO = new String[] { "pop", "slide", "zoom", "fade", "drop" };
        INTRO_NAMES = new String[] { "Pop", "Slide down", "Zoom", "Fade", "Drop" };
        PARTICLES = new String[] { "dots", "snow", "stars", "bubbles", "embers", "off" };
        PARTICLE_NAMES = new String[] { "Dots", "Snow", "Stars", "Bubbles", "Embers", "Off" };
        HEADER = new String[] { "wave", "rainbow", "accent", "gradient" };
        HEADER_NAMES = new String[] { "Wave", "Rainbow", "Plain", "Gradient" };
        UNITS = new String[] { "K", "M", "B" };
        UNIT_NAMES = new String[] { "K (thousand)", "M (million)", "B (billion)" };
        THEME_KEYS = new String[] { "midnight", "ocean", "forest", "sunset", "graphite", "black", "royal", "candy", "mint", "crimson" };
        THEME_NAMES = new String[] { "Midnight", "Ocean", "Forest", "Sunset", "Graphite", "Pure black", "Royal", "Candy", "Mint", "Crimson" };
        THEME_COLORS = new String[][] { { "#1C1838", "#0A0814", "#FFC400" }, { "#0F2A4A", "#06121F", "#00E5FF" }, { "#12301F", "#07120C", "#7CFF3A" }, { "#3A1530", "#16060F", "#FF8A00" }, { "#2E2E34", "#101012", "#B8B8D0" }, { "#000000", "#000000", "#FFFFFF" }, { "#2A1650", "#0D0620", "#B26BFF" }, { "#4A1B45", "#1A0820", "#FF5FD2" }, { "#0F3A3A", "#061818", "#00E676" }, { "#3A0F14", "#150507", "#FF4040" } };
        SELL_MODES = new String[] { "largest", "last", "sum" };
        SELL_MODE_NAMES = new String[] { "Biggest line", "Last line", "All lines added" };
        POPUP_ANIMS = new String[] { "pop", "slide", "side", "right", "rise", "zoom", "spin", "drop", "bounce", "fade" };
        POPUP_ANIM_NAMES = new String[] { "Pop", "Slide down", "Slide from left", "Slide from right", "Rise up", "Zoom", "Spin", "Drop", "Bounce", "Fade" };
        OUT_ANIMS = new String[] { "fade", "shrink", "up", "zoomout", "explode", "cut" };
        OUT_NAMES = new String[] { "Fade", "Shrink", "Float up", "Zoom out", "Explode", "Instant" };
        IDLE = new String[] { "none", "float", "shake", "pulse", "wiggle" };
        IDLE_NAMES = new String[] { "None", "Floating", "Shaking", "Pulsing", "Wiggle" };
        STYLES = new String[] { "classic", "neon", "glass", "banner", "minimal" };
        STYLE_NAMES = new String[] { "Classic", "Neon", "Glass", "Banner", "Minimal" };
        PRESETS = new String[] { "custom", "top", "topleft", "topright", "center", "lower", "bottom" };
        PRESET_NAMES = new String[] { "Custom (drag)", "Top center", "Top left", "Top right", "Center", "Lower middle", "Bottom" };
        CONF_FROM = new String[] { "top", "popup", "burst" };
        CONF_FROM_NAMES = new String[] { "Falls from top", "Fountain", "Burst" };
        SHAPES = new String[] { "sphere", "ring", "star", "heart", "mix" };
        SHAPE_NAMES = new String[] { "Sphere", "Ring", "Star", "Heart", "Mix" };
        WHERE = new String[] { "around", "screen", "top" };
        WHERE_NAMES = new String[] { "Around popup", "Whole screen", "Top of screen" };
        FW_COLORS = new String[] { "rainbow", "gold", "theme", "custom" };
        FW_COLOR_NAMES = new String[] { "Rainbow", "Gold", "Popup colors", "Custom color" };
        WORLD = new String[] { "end_rod", "firework", "heart", "flame", "totem", "enchant", "villager" };
        WORLD_NAMES = new String[] { "End rod", "Firework", "Hearts", "Flames", "Totem", "Enchant", "Happy" };
        POPUP_MINS = new long[] { 500000000L, 1000000000L, 2000000000L, 5000000000L, 10000000000L, 25000000000L, 50000000000L, 100000000000L };
    }
    
    private enum Cat
    {
        GENERAL("Menu look", "Theme, colors, animations of this menu", 12105936), 
        CHAT("Chat", "How payment messages look in chat", 8191802), 
        FILTER("Chat filter", "Hide small payments in chat", 5945599), 
        PROFIT("Profit HUD", "The Profit of the day box", 16761856), 
        STREAK("Win streak", "Win streak counter (/win, /lose or keybinds)", 16747008), 
        TAX("Tax HUD", "Tax lost tracker and its box", 16739179), 
        SELLBUY("Sell & buy", "/sell and auction purchases in the profit", 10157978), 
        POPUP("Popup alert", "The alert for big payments you receive", 16736210), 
        LOOK("Popup look", "Style, colors, face, glow", 16751336), 
        TEXT("Popup text", "Sizes, titles, messages, record tag", 16757744), 
        MOTION("Popup motion", "How the popup comes, stays and leaves", 13081599), 
        FX("Popup effects", "Rays, flash, confetti, lightning ...", 16769126), 
        FIREWORKS("Fireworks", "Fireworks when you get paid", 16743001), 
        SOUND("Sounds", "Sound effects for alerts and confirmations", 58879), 
        CONFIRM("Pay confirm", "The screen that asks before a big /pay", 16733525);
        
        final String label;
        final String desc;
        final int rgb;
        
        private Cat(final String label, final String desc, final int rgb) {
            this.label = label;
            this.desc = desc;
            this.rgb = rgb;
        }
    }
}
