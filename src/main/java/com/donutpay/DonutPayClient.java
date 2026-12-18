// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.client.KeyMapping;
import net.fabricmc.api.ClientModInitializer;

public class DonutPayClient implements ClientModInitializer
{
    public static final String MOD_ID = "donutpay";
    public static KeyMapping toggleProfitKey;
    public static KeyMapping resetProfitKey;
    public static KeyMapping openSettingsKey;
    public static KeyMapping winKey;
    public static KeyMapping loseKey;
    public static KeyMapping trollKey;
    
    public void onInitializeClient() {
        DonutPayConfig.load();
        ProfitTracker.load();
        final KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("donutpay", "main"));
        DonutPayClient.toggleProfitKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.toggle_profit", InputConstants.Type.KEYSYM, 74, category));
        DonutPayClient.resetProfitKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.reset_profit", InputConstants.Type.KEYSYM, 75, category));
        DonutPayClient.openSettingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.open_settings", InputConstants.Type.KEYSYM, 79, category));
        DonutPayClient.winKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.win", InputConstants.Type.KEYSYM, 61, category));
        DonutPayClient.loseKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.lose", InputConstants.Type.KEYSYM, 45, category));
        DonutPayClient.trollKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.donutpay.troll", InputConstants.Type.KEYSYM, 48, category));
        ClientReceiveMessageEvents.ALLOW_GAME.register((Object)DonutPayClient::allowGameMessage);
        ClientReceiveMessageEvents.MODIFY_GAME.register((Object)DonutPayClient::onGameMessage);
        ClientSendMessageEvents.ALLOW_COMMAND.register((Object)PayConfirm::onCommand);
        ClientTickEvents.END_CLIENT_TICK.register((Object)(client -> {
            while (DonutPayClient.toggleProfitKey.consumeClick()) {
                ProfitTracker.toggle();
            }
            while (DonutPayClient.resetProfitKey.consumeClick()) {
                ProfitTracker.reset();
            }
            while (DonutPayClient.openSettingsKey.consumeClick()) {
                client.setScreenAndShow((Screen)new SettingsScreen(null));
            }
            while (DonutPayClient.winKey.consumeClick()) {
                ProfitTracker.win();
            }
            while (DonutPayClient.loseKey.consumeClick()) {
                ProfitTracker.lose();
            }
            while (DonutPayClient.trollKey.consumeClick()) {
                client.setScreenAndShow((Screen)new TrollScreen(null));
            }
            Sounds.tick();
            PopupFx.tick(client);
            SellTracker.tick();
            PayConfirm.tick(client);
            Ui.runLater();
        }));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("donutpay", "payment_popup"), PaymentPopup::render);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("donutpay", "profit_hud"), ProfitHud::render);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("donutpay", "streak_hud"), StreakHud::render);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("donutpay", "tax_hud"), TaxHud::render);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("donutpay", "notices"), Notices::render);
    }
    
    private static boolean allowGameMessage(final Component message, final boolean overlay) {
        if (overlay) {
            return true;
        }
        final String text = message.getString();
        SellTracker.onMessage(text);
        BuyTracker.onMessage(text);
        final PaymentParser.Payment p = PaymentParser.parse(text);
        if (p == null) {
            return true;
        }
        final DonutPayConfig c = DonutPayConfig.get();
        if (!p.received() && c.taxTrack) {
            long tax = p.tax();
            if (tax <= 0L && c.taxEstimate) {
                tax = Math.round(p.amount() * 0.02);
            }
            ProfitTracker.addTax(tax);
        }
        final long delta = p.received() ? p.amount() : (-(p.amount() + (c.countTaxInProfit ? p.tax() : 0L)));
        ProfitTracker.add(delta);
        if (p.received() && c.popupEnabled && p.amount() >= c.popupMin) {
            PaymentPopup.push(p.name(), p.amount());
        }
        final boolean applies = p.received() ? c.filterReceived : c.filterSent;
        final boolean hide = c.filterEnabled && applies && p.amount() < c.filterMinValue();
        return !hide;
    }
    
    private static Component onGameMessage(final Component message, final boolean overlay) {
        if (overlay) {
            return message;
        }
        final PaymentParser.Payment p = PaymentParser.parse(message.getString());
        if (p == null) {
            return message;
        }
        final DonutPayConfig c = DonutPayConfig.get();
        if (!c.chatColors) {
            return message;
        }
        final String amount = ChatFormat.cleanAmount(p.amountText());
        return p.received() ? ChatFormat.received(p.name(), amount) : ChatFormat.sent(p.name(), amount, p.rest());
    }
}
