package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public abstract class MixinModelBipedAnimations {
    @Shadow public ModelRenderer bipedRightArm;
    @Shadow public int heldItemRight;

    @Inject(method = "setRotationAngles(FFFFFFLnet/minecraft/entity/Entity;)V",
            at = @At("TAIL"), require = 0)
    private void monsterclient$legacyThirdPersonArm(float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor,
            Entity entity, CallbackInfo ci) {
        if (!ClientConfig.isEnabled("1.7 Animations")
                || !ClientConfig.isAnimationEnabled("thirdPersonBlock")
                || heldItemRight != 3 || bipedRightArm == null) return;
        bipedRightArm.rotateAngleY = 0.0F;
        bipedRightArm.rotateAngleX = -0.65F;
    }
}
