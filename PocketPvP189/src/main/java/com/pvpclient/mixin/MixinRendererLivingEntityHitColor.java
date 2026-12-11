package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies a short red tint to living entities while their hurt animation is active. */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntityHitColor {
    @Inject(method = "renderModel", at = @At("HEAD"), require = 0)
    private void pocketpvp$hitTint(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, CallbackInfo ci) {
        if (ClientConfig.isEnabled("Hit Color") && entity != null && entity.hurtTime > 0) {
            GL11.glColor4f(1.0F, 0.32F, 0.32F, 1.0F);
        }
    }

    @Inject(method = "renderModel", at = @At("RETURN"), require = 0)
    private void pocketpvp$resetTint(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, CallbackInfo ci) {
        if (ClientConfig.isEnabled("Hit Color") && entity != null && entity.hurtTime > 0) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
