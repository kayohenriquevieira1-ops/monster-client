package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.item.EnumAction;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Legacy first-person animation transforms with independent user switches. */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRendererAnimations {
    @Shadow private void transformFirstPersonItem(float equipProgress, float swingProgress) {}

    @Redirect(
        method = "renderItemInFirstPerson(F)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"),
        require = 0
    )
    private void monsterclient$legacyItemTransform(ItemRenderer renderer, float equipProgress,
                                                float swingProgress, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!ClientConfig.isEnabled("1.7 Animations") || mc == null || mc.thePlayer == null) {
            transformFirstPersonItem(equipProgress, swingProgress);
            return;
        }

        net.minecraft.item.ItemStack usingStack = mc.thePlayer.getItemInUse();
        EnumAction action = usingStack == null ? EnumAction.NONE : usingStack.getItemUseAction();
        boolean blocking = mc.thePlayer.isBlocking() && action == EnumAction.BLOCK
                && ClientConfig.isAnimationEnabled("blockHit");
        boolean eating = (action == EnumAction.EAT || action == EnumAction.DRINK)
                && ClientConfig.isAnimationEnabled("eatAndDrink");
        boolean bow = action == EnumAction.BOW && ClientConfig.isAnimationEnabled("bow");

        if (blocking) {
            // Classic 1.7 sword-in-front offset, applied only to the blocking pose.
            GlStateManager.translate(-0.045F, 0.075F, 0.0F);
        }

        if (blocking || eating || bow) {
            int style = ClientConfig.getSetting("1.7 Animations", "Estilo", 0);
            int strength = Math.max(1, Math.min(10,
                    ClientConfig.getSetting("1.7 Animations", "Forca", 8)));
            float swing = mc.thePlayer.getSwingProgress(partialTicks);
            float legacyEquip = style == 0 ? 0.0F : 1.0F - (strength / 10.0F);
            float legacySwing = style == 0 ? swing : swing * (strength / 10.0F);
            transformFirstPersonItem(legacyEquip, legacySwing);
        } else {
            transformFirstPersonItem(equipProgress, swingProgress);
        }
    }
}