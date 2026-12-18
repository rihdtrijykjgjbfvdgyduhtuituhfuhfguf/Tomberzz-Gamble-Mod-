// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.donutpay.EhxySkin;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ PlayerInfo.class })
public abstract class PlayerInfoMixin
{
    @Inject(method = { "getSkin" }, at = { @At("RETURN") }, cancellable = true, require = 0)
    private void donutpay$ehxy(final CallbackInfoReturnable<PlayerSkin> cir) {
        final PlayerSkin s = EhxySkin.apply((PlayerSkin)cir.getReturnValue());
        if (s != null) {
            cir.setReturnValue((Object)s);
        }
    }
}
