package com.monsterclient.client.mixin;

import com.monsterclient.client.core.FreeLookController;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Uses independent freelook angles for third-person camera orbit and rotation. */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererFreelook {
    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;rotationYaw:F", opcode = Opcodes.GETFIELD),
            require = 0)
    private float monsterclient$cameraYaw(Entity entity) {
        return FreeLookController.cameraYaw(entity, entity.rotationYaw);
    }

    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;rotationPitch:F", opcode = Opcodes.GETFIELD),
            require = 0)
    private float monsterclient$cameraPitch(Entity entity) {
        return FreeLookController.cameraPitch(entity, entity.rotationPitch);
    }

    // The camera blends the previous and current angles every frame. Both must come from the
    // freelook camera, otherwise it shakes and snaps back towards the player's direction.
    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;prevRotationYaw:F", opcode = Opcodes.GETFIELD),
            require = 0)
    private float monsterclient$previousCameraYaw(Entity entity) {
        return FreeLookController.cameraYaw(entity, entity.prevRotationYaw);
    }

    @Redirect(method = "orientCamera(F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;prevRotationPitch:F", opcode = Opcodes.GETFIELD),
            require = 0)
    private float monsterclient$previousCameraPitch(Entity entity) {
        return FreeLookController.cameraPitch(entity, entity.prevRotationPitch);
    }
}
