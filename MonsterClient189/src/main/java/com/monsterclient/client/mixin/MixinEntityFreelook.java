package com.monsterclient.client.mixin;

import com.monsterclient.client.core.FreeLookController;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures mouse look for the camera without changing the local player's aim. */
@Mixin(Entity.class)
public abstract class MixinEntityFreelook {
    @Inject(method = "setAngles(FF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$cameraOnlyLook(float yaw, float pitch, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer == (Object) this && FreeLookController.isActive()) {
            FreeLookController.applyMouseDelta(yaw, pitch);
            ci.cancel();
        }
    }
}
