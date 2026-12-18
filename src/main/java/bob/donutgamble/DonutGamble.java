package bob.donutgamble;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Donut Gamble by BOB: client-side DonutSMP earnings pill, auctions and donation nukes. */
public class DonutGamble implements ClientModInitializer {
    private static KeyMapping menuKey;
    private static KeyMapping pillKey;
    private static boolean openMenuNext = false;

    private static Pattern paidPattern;
    private static String paidPatternSrc = "";

    @Override
    public void onInitializeClient() {
        Cfg.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("donutgamble", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.donutgamble.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        pillKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.donutgamble.pill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        ClientTickEvents.END_CLIENT_TICK.register(DonutGamble::tick);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay) {
                try {
                    onChat(message.getString());
                } catch (Throwable t) {
                    System.err.println("[Donut Gamble] chat handler error: " + t);
                }
            }
            return true;
        });

        // /dg is handled locally, so the server never sees it
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> !handleCommand(command));

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("donutgamble", "hud"),
            Fx::render);
    }

    // ---------------------------------------------------------------- tick

    private static void tick(Minecraft mc) {
        if (mc.level == null) return;

        while (menuKey.consumeClick()) openMenuNext = true;
        while (pillKey.consumeClick()) Tracker.showPill(5000L);

        if (openMenuNext) {
            openMenuNext = false;
            mc.setScreenAndShow(new MenuScreen(mc.gui.screen()));
        }

        if (Tracker.onDonutSmp(mc)) Tracker.tick(mc);
        AuctionState.tick();
    }

    // ---------------------------------------------------------------- chat

    private static void onChat(String raw) {
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return;
        String text = raw.replaceAll("\u00A7.", "").trim();
        Cfg c = Cfg.get();
        if (paidPattern == null || !c.paidRegex.equals(paidPatternSrc)) {
            try {
                paidPattern = Pattern.compile(c.paidRegex);
            } catch (Exception e) {
                paidPattern = Pattern.compile("(?!)");
            }
            paidPatternSrc = c.paidRegex;
        }
        Matcher m = paidPattern.matcher(text);
        if (!m.find()) return;
        String name = m.group(1);
        String unit = m.groupCount() >= 3 && m.group(3) != null ? m.group(3) : "";
        long amount = Money.parse(m.group(2), unit);
        if (amount > 0) handlePayment(name, amount);
    }

    /** A payment arrived: it is either an auction bid or a donation. */
    static void handlePayment(String name, long amount) {
        Tracker.showPill(5000L);
        if (AuctionState.onPayment(name, amount)) return;
        int tier = Fx.tierFor(amount);
        if (tier == 0) {
            Fx.toast(name + " paid $" + Money.fmt(amount));
        } else {
            Fx.nuke(tier, name, amount);
        }
    }

    // ---------------------------------------------------------------- commands

    /** Returns true when the command was ours. The command comes without the leading slash. */
    private static boolean handleCommand(String command) {
        String[] parts = command.trim().split("\\s+");
        if (parts.length == 0 || !parts[0].equalsIgnoreCase("dg")) return false;

        if (parts.length == 1) {
            openMenuNext = true;
            return true;
        }
        switch (parts[1].toLowerCase()) {
            case "testpay" -> {
                if (parts.length < 4) {
                    Fx.toast("Use: /dg testpay <name> <amount>");
                } else {
                    long amt = Money.parseLoose(parts[3]);
                    if (amt <= 0) Fx.toast("Bad amount: " + parts[3]);
                    else handlePayment(parts[2], amt);
                }
            }
            case "resetday" -> {
                Tracker.resetDay();
                Tracker.showPill(5000L);
                Fx.toast("Earnings of the day reset");
            }
            case "debug" -> {
                Cfg c = Cfg.get();
                c.debug = !c.debug;
                Cfg.save();
                Fx.toast("Debug " + (c.debug ? "on" : "off"));
            }
            default -> Fx.toast("Commands: /dg, testpay, resetday, debug");
        }
        return true;
    }
}
