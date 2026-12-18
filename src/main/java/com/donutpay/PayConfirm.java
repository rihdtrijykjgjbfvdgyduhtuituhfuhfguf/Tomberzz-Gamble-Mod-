// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Minecraft;
import java.util.regex.Matcher;
import net.minecraft.client.gui.screens.Screen;
import java.util.regex.Pattern;

final class PayConfirm
{
    private static final Pattern PAY;
    private static boolean bypass;
    private static Screen pending;
    private static int pendingTicks;
    
    private PayConfirm() {
    }
    
    static void openScreen(final Screen s) {
        open(s);
    }
    
    private static void open(final Screen s) {
        PayConfirm.pending = s;
        PayConfirm.pendingTicks = 2;
    }
    
    static boolean onCommand(final String command) {
        if (PayConfirm.bypass) {
            return true;
        }
        final DonutPayConfig c = DonutPayConfig.get();
        String cmd = command.strip();
        if (cmd.startsWith("/")) {
            cmd = cmd.substring(1);
        }
        final String lower = cmd.toLowerCase();
        SellTracker.onCommand(lower);
        if (c.streakCommands && lower.equals("win")) {
            ProfitTracker.win();
            return false;
        }
        if (c.streakCommands && lower.equals("lose")) {
            ProfitTracker.lose();
            return false;
        }
        if (!c.confirmEnabled) {
            return true;
        }
        final Matcher m = PayConfirm.PAY.matcher(cmd);
        if (!m.matches()) {
            return true;
        }
        final long amount = PaymentParser.parseAmount(m.group(2));
        if (amount <= 0L || amount < c.confirmMin) {
            return true;
        }
        open(new ConfirmPayScreen(null, m.group(1), amount, cmd));
        return false;
    }
    
    static void tick(final Minecraft mc) {
        if (PayConfirm.pending != null && --PayConfirm.pendingTicks <= 0) {
            final Screen s = PayConfirm.pending;
            PayConfirm.pending = null;
            mc.setScreenAndShow(s);
        }
    }
    
    static void send(final String command) {
        final ClientPacketListener conn = Minecraft.getInstance().getConnection();
        if (conn == null) {
            return;
        }
        PayConfirm.bypass = true;
        try {
            conn.sendCommand(command);
        }
        finally {
            PayConfirm.bypass = false;
        }
    }
    
    static {
        PAY = Pattern.compile("^pay\\s+(\\S+)\\s+(\\S+)\\s*$", 2);
        PayConfirm.bypass = false;
    }
}
