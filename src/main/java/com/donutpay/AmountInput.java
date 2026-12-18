// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import net.minecraft.client.gui.components.AbstractWidget;
import java.util.function.Consumer;

final class AmountInput
{
    private static final String[] UNITS;
    
    private AmountInput() {
    }
    
    static void add(final Consumer<AbstractWidget> adder, final int x, final int y, final int w, final int labelW, final String label, final LongSupplier get, final LongConsumer set, final int delay) {
        final String[] init = Money.splitAmount(get.getAsLong());
        final String[] num = { init[0] };
        final String[] unit = { init[1] };
        final int unitW = 30;
        final int boxW = w - labelW - unitW - 4;
        adder.accept(new Ui.Label(x, y, labelW, 20, label).delayed(delay));
        final Ui.AnimEditBox box = new Ui.AnimEditBox(Minecraft.getInstance().font, x + labelW + 2, y, boxW, 20, (Component)Component.literal(label));
        box.delayed(delay);
        box.setMaxLength(12);
        box.setValue(num[0]);
        final Runnable apply = () -> {
            try {
                final double d = num[0].isEmpty() ? 0.0 : Double.parseDouble(num[0]);
                if (d >= 0.0 && d < 1.0E9) {
                    set.accept(Math.round(d * Money.unitMult(unit[0])));
                    DonutPayConfig.save();
                }
            }
            catch (final NumberFormatException ex) {}
            return;
        };
        box.setResponder(s -> {
            num[0] = s;
            apply.run();
            return;
        });
        adder.accept((AbstractWidget)box);
        adder.accept(new Ui.Btn(x + w - unitW, y, unitW, 20, () -> unit[0], () -> DonutPayConfig.rgb(DonutPayConfig.get().uiAccent), () -> {
            int i = 0;
            for (int k = 0; k < AmountInput.UNITS.length; ++k) {
                if (AmountInput.UNITS[k].equals(unit[0])) {
                    i = k;
                }
            }
            unit[0] = AmountInput.UNITS[(i + 1) % AmountInput.UNITS.length];
            apply.run();
        }).delayed(delay));
    }
    
    static {
        UNITS = new String[] { "K", "M", "B", "T" };
    }
}
