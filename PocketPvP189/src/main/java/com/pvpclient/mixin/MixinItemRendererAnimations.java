package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Recreates the classic 1.7 block-hit pose in the 1.8.9 first-person renderer.
 * The BLOCK branch uses the interpolated swing progress and the legacy hand offset.
 */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRendererAnimations {
    @Shadow private void transformFirstPersonItem(float equipProgress, float swingProgress) {}

    @Redirect(
        method = "renderItemInFirstPerson",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"),
        require = 1
    )
    private void pocketpvp$legacyBlockSwing(ItemRenderer renderer, float equipProgress, float swingProgress, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("1.7 Animations") && mc != null && mc.thePlayer != null
                && mc.thePlayer.isBlocking()) {
            // 1.7 block-hit transform: fixed equip offset plus the real interpolated swing.
            transformFirstPersonItem(0.2F, mc.thePlayer.getSwingProgress(partialTicks));
        } else {
            transformFirstPersonItem(equipProgress, swingProgress);
        }
    }

    @Inject(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemRenderer;doBlockTransformations()V",
            shift = At.Shift.AFTER
        ),
        require = 1
    )
    private void pocketpvp$legacyBlockOffset(float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("1.7 Animations") && mc != null && mc.thePlayer != null
                && mc.thePlayer.isBlocking()) {
            // Legacy 1.7 sword-block placement.
            GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        }
    }
}
