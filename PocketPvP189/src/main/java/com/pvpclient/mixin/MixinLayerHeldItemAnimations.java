package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LayerHeldItem.class)
public abstract class MixinLayerHeldItemAnimations {
    @Unique private boolean pocketpvp$legacyTransformPushed;

    @Inject(method = "doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            at = @At("HEAD"), require = 0)
    private void pocketpvp$beginLegacySwordPose(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, CallbackInfo ci) {
        pocketpvp$legacyTransformPushed = false;
        if (!ClientConfig.isEnabled("1.7 Animations")
                || !ClientConfig.isAnimationEnabled("Bloqueio em 3ª pessoa")
                || !(entity instanceof EntityPlayer) || !((EntityPlayer) entity).isBlocking()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(-0.025F, 0.035F, 0.045F);
        GlStateManager.rotate(-12.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-8.0F, 0.0F, 1.0F, 0.0F);
        pocketpvp$legacyTransformPushed = true;
    }

    @Inject(method = "doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            at = @At("RETURN"), require = 0)
    private void pocketpvp$endLegacySwordPose(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, CallbackInfo ci) {
        if (pocketpvp$legacyTransformPushed) {
            GlStateManager.popMatrix();
            pocketpvp$legacyTransformPushed = false;
        }
    }
}
