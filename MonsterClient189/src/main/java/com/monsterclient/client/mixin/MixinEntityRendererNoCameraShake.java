package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Disables only the hurt-camera roll/shake; the red hurt vignette remains untouched. */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererNoCameraShake {
    @Inject(method = "hurtCameraEffect(F)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableHurtCamera(float partialTicks, CallbackInfo ci) {
        if (ClientConfig.isEnabled("No Camera Shake")) ci.cancel();
    }
}
