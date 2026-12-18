// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.io.Writer;
import java.nio.file.OpenOption;
import java.io.Reader;
import java.io.IOException;
import java.util.Properties;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;

public final class ProfitTracker
{
    private static boolean tracking;
    private static long profit;
    private static int streak;
    private static long streakChangedMs;
    private static long taxLost;
    
    private ProfitTracker() {
    }
    
    public static long getTaxLost() {
        return ProfitTracker.taxLost;
    }
    
    public static boolean isTracking() {
        return ProfitTracker.tracking;
    }
    
    public static long getProfit() {
        return ProfitTracker.profit;
    }
    
    public static int getStreak() {
        return ProfitTracker.streak;
    }
    
    public static long streakChangedMs() {
        return ProfitTracker.streakChangedMs;
    }
    
    public static void set(final long value) {
        ProfitTracker.profit = value;
        save();
    }
    
    public static void addTax(final long tax) {
        if (tax <= 0L) {
            return;
        }
        ProfitTracker.taxLost += tax;
        save();
    }
    
    public static void resetTax() {
        ProfitTracker.taxLost = 0L;
        save();
    }
    
    public static void toggle() {
        ProfitTracker.tracking = !ProfitTracker.tracking;
        save();
    }
    
    public static void reset() {
        ProfitTracker.profit = 0L;
        save();
    }
    
    public static void add(final long amount) {
        if (!ProfitTracker.tracking) {
            return;
        }
        ProfitTracker.profit += amount;
        save();
    }
    
    public static void win() {
        ++ProfitTracker.streak;
        ProfitTracker.streakChangedMs = System.currentTimeMillis();
        save();
    }
    
    public static void lose() {
        ProfitTracker.streak = 0;
        ProfitTracker.streakChangedMs = System.currentTimeMillis();
        save();
    }
    
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutpay.properties");
    }
    
    public static void load() {
        final Path f = file();
        if (!Files.exists(f, new LinkOption[0])) {
            return;
        }
        try (final Reader r = Files.newBufferedReader(f)) {
            final Properties p = new Properties();
            p.load(r);
            ProfitTracker.tracking = Boolean.parseBoolean(p.getProperty("tracking", "false"));
            ProfitTracker.profit = Long.parseLong(p.getProperty("profit", "0"));
            ProfitTracker.streak = Integer.parseInt(p.getProperty("streak", "0"));
            ProfitTracker.taxLost = Long.parseLong(p.getProperty("taxLost", "0"));
        }
        catch (final IOException | NumberFormatException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not read data: " + String.valueOf(e));
        }
    }
    
    private static void save() {
        try (final Writer w = Files.newBufferedWriter(file(), new OpenOption[0])) {
            final Properties p = new Properties();
            p.setProperty("tracking", Boolean.toString(ProfitTracker.tracking));
            p.setProperty("profit", Long.toString(ProfitTracker.profit));
            p.setProperty("streak", Integer.toString(ProfitTracker.streak));
            p.setProperty("taxLost", Long.toString(ProfitTracker.taxLost));
            p.store(w, "Ehxy's DonutSMP Mod - saved data");
        }
        catch (final IOException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not save data: " + String.valueOf(e));
        }
    }
    
    static {
        ProfitTracker.tracking = false;
        ProfitTracker.profit = 0L;
        ProfitTracker.streak = 0;
        ProfitTracker.streakChangedMs = 0L;
        ProfitTracker.taxLost = 0L;
    }
}
