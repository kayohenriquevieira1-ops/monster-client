package com.pvpclient.mixin;

import com.pvpclient.core.FreeLookController;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Constant;

/** Uses the independent freelook angles for both third-person camera orbit and rotation. */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererFreelook {
    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;rotationYaw:F", opcode = org.spongepowered.asm.mixin.injection.Redirect.Opcode.GETFIELD),
            require = 0)
    private float pocketpvp$cameraYaw(Entity entity) {
        return FreeLookController.cameraYaw(entity, entity.rotationYaw);
    }

    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;rotationPitch:F", opcode = org.spongepowered.asm.mixin.injection.Redirect.Opcode.GETFIELD),
            require = 0)
    private float pocketpvp$cameraPitch(Entity entity) {
        return FreeLookController.cameraPitch(entity, entity.rotationPitch);
    }
}
