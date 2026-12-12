package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies a subtle red tint to the armor layer while its wearer is taking damage.
 * The tint is scoped to the armor render call and the vanilla GL color is restored
 * immediately afterwards.
 */
@Mixin(LayerArmorBase.class)
public abstract class MixinLayerArmorBaseRed {
    @Inject(
        method = "renderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFFI)V",
        at = @At("HEAD"),
        require = 0
    )
    private void pocketpvp$beginRedArmor(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, int armorSlot, CallbackInfo ci) {
        if (ClientConfig.isEnabled("1.7 Animations")
                && ClientConfig.isAnimationEnabled("redArmor")
                && entity != null && entity.hurtTime > 0) {
            GlStateManager.color(1.0F, 0.28F, 0.28F, 1.0F);
        }
    }

    @Inject(
        method = "renderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFFI)V",
        at = @At("RETURN"),
        require = 0
    )
    private void pocketpvp$endRedArmor(EntityLivingBase entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch, float scale, int armorSlot, CallbackInfo ci) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
