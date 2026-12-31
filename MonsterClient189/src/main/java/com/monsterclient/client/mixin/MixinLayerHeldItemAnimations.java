package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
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
    @Unique private boolean monsterclient$legacyTransformPushed;

    @Inject(method = "doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            at = @At("HEAD"), require = 0)
    private void monsterclient$beginLegacySwordPose(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, CallbackInfo ci) {
        monsterclient$legacyTransformPushed = false;
        if (!ClientConfig.isEnabled("1.7 Animations")
                || !ClientConfig.isAnimationEnabled("thirdPersonBlock")
                || !(entity instanceof EntityPlayer) || !((EntityPlayer) entity).isBlocking()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(-0.025F, 0.035F, 0.045F);
        GlStateManager.rotate(-12.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-8.0F, 0.0F, 1.0F, 0.0F);
        monsterclient$legacyTransformPushed = true;
    }

    @Inject(method = "doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            at = @At("RETURN"), require = 0)
    private void monsterclient$endLegacySwordPose(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, CallbackInfo ci) {
        if (monsterclient$legacyTransformPushed) {
            GlStateManager.popMatrix();
            monsterclient$legacyTransformPushed = false;
        }
    }
}
