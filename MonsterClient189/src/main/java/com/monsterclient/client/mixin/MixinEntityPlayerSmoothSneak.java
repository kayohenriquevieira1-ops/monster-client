package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayerSmoothSneak {
    @Unique private float monsterclient$eyeHeight = -1.0F;
    @Unique private int monsterclient$eyeHeightTick = Integer.MIN_VALUE;

    @Inject(method = "getEyeHeight()F", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$smoothEyeHeight(CallbackInfoReturnable<Float> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        // Only the local camera: other players and sleeping keep the vanilla height.
        if (player != Minecraft.getMinecraft().thePlayer || player.isPlayerSleeping()
                || !ClientConfig.isEnabled("1.7 Animations")
                || !ClientConfig.isAnimationEnabled("smoothSneak")) return;

        float target = player.isSneaking() ? 1.54F : 1.62F;
        if (monsterclient$eyeHeight < 0.0F) monsterclient$eyeHeight = target;
        if (monsterclient$eyeHeightTick != player.ticksExisted) {
            monsterclient$eyeHeightTick = player.ticksExisted;
            float delta = target - monsterclient$eyeHeight;
            if (delta > 0.02F) delta = 0.02F;
            if (delta < -0.02F) delta = -0.02F;
            monsterclient$eyeHeight += delta;
        }
        cir.setReturnValue(monsterclient$eyeHeight);
    }
}
