package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces the 1.8 sword-block transform with a legacy 1.7-style raised-arm swing. */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRendererAnimations {
    @Shadow private void transformFirstPersonItem(float equipProgress, float swingProgress) {}

    @Redirect(
        method = "renderItemInFirstPerson(F)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"),
        require = 1
    )
    private void pocketpvp$legacyBlockSwing(ItemRenderer renderer, float equipProgress, float swingProgress, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("1.7 Animations") && mc != null && mc.thePlayer != null
                && mc.thePlayer.isBlocking()) {
            transformFirstPersonItem(0.0F, mc.thePlayer.getSwingProgress(partialTicks));
        } else {
            transformFirstPersonItem(equipProgress, swingProgress);
        }
    }
}
