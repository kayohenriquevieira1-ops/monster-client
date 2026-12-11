package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Applies a configurable legacy first-person item transform while the player
 * is actively blocking with a sword. The normal 1.8 transform is preserved
 * whenever the module is disabled or the player is not blocking.
 */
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
        if (!ClientConfig.isEnabled("1.7 Animations") || mc == null || mc.thePlayer == null
                || !mc.thePlayer.isBlocking()) {
            transformFirstPersonItem(equipProgress, swingProgress);
            return;
        }

        int style = ClientConfig.getSetting("1.7 Animations", "Estilo", 0);
        int strength = Math.max(1, Math.min(10,
                ClientConfig.getSetting("1.7 Animations", "Forca", 8)));
        float legacyEquip = style == 0 ? 0.0F : 1.0F - (strength / 10.0F);
        float legacySwing = style == 0
                ? mc.thePlayer.getSwingProgress(partialTicks)
                : mc.thePlayer.getSwingProgress(partialTicks) * (strength / 10.0F);
        transformFirstPersonItem(legacyEquip, legacySwing);
    }
}
