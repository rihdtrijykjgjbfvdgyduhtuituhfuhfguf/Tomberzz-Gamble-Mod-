// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class ChatFormat
{
    private ChatFormat() {
    }
    
    private static MutableComponent colored(final String text, final int rgb, final boolean bold) {
        return Component.literal(text).withStyle(s -> s.withColor(rgb).withBold(Boolean.valueOf(bold)));
    }
    
    static Component received(final String name, final String amountText) {
        final DonutPayConfig c = DonutPayConfig.get();
        return (Component)Component.literal("").append((Component)colored(name, DonutPayConfig.rgb(c.nameColor), c.nameBold)).append((Component)Component.literal(" paid you ")).append((Component)colored(amountText, DonutPayConfig.rgb(c.receivedColor), c.amountBold));
    }
    
    static Component sent(final String name, final String amountText, final String rest) {
        final DonutPayConfig c = DonutPayConfig.get();
        final MutableComponent line = Component.literal("You paid ").append((Component)colored(name, DonutPayConfig.rgb(c.nameColor), c.nameBold)).append((Component)Component.literal(" ")).append((Component)colored(amountText, DonutPayConfig.rgb(c.sentColor), c.amountBold));
        if (rest != null && !rest.isBlank()) {
            line.append((Component)Component.literal(" "));
            if (c.colorTax) {
                line.append((Component)colored(rest.strip(), DonutPayConfig.rgb(c.taxColor), false));
            }
            else {
                line.append((Component)Component.literal(rest.strip()));
            }
        }
        return (Component)line;
    }
    
    static String cleanAmount(final String amountText) {
        return "$" + amountText.replace("$", "").strip();
    }
}
