package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayerSmoothSneak {
    @Unique private float pocketpvp$eyeHeight = -1.0F;
    @Unique private int pocketpvp$eyeHeightTick = Integer.MIN_VALUE;

    @Inject(method = "getEyeHeight()F", at = @At("HEAD"), cancellable = true, require = 0)
    private void pocketpvp$smoothEyeHeight(CallbackInfoReturnable<Float> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        // Only the local camera: other players and sleeping keep the vanilla height.
        if (player != Minecraft.getMinecraft().thePlayer || player.isPlayerSleeping()
                || !ClientConfig.isEnabled("1.7 Animations")
                || !ClientConfig.isAnimationEnabled("smoothSneak")) return;

        float target = player.isSneaking() ? 1.54F : 1.62F;
        if (pocketpvp$eyeHeight < 0.0F) pocketpvp$eyeHeight = target;
        if (pocketpvp$eyeHeightTick != player.ticksExisted) {
            pocketpvp$eyeHeightTick = player.ticksExisted;
            float delta = target - pocketpvp$eyeHeight;
            if (delta > 0.02F) delta = 0.02F;
            if (delta < -0.02F) delta = -0.02F;
            pocketpvp$eyeHeight += delta;
        }
        cir.setReturnValue(pocketpvp$eyeHeight);
    }
}
