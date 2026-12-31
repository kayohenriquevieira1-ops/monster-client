package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientBadgeRenderer;
import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.ClientUserManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity {
    @Shadow
    protected abstract boolean canRenderName(EntityLivingBase entity);

    @Inject(method = "canRenderName", at = @At("HEAD"), cancellable = true)
    private void monsterclient$showOwnNameInThirdPerson(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("Client Badge") && entity != null && entity == mc.thePlayer
                && mc.gameSettings != null && mc.gameSettings.thirdPersonView != 0
                && Minecraft.isGuiEnabled() && !entity.isInvisible()
                && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderName", at = @At("TAIL"))
    private void monsterclient$drawNametagBadge(EntityLivingBase entity, double x, double y, double z, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        // TAIL also runs when vanilla hid the name, so ask again: no badge on
        // invisible players or names hidden by the server's team rules.
        if (!ClientConfig.isEnabled("Client Badge") || !(entity instanceof EntityPlayer)
                || mc.fontRendererObj == null || !canRenderName(entity)
                || !ClientUserManager.isActive((EntityPlayer) entity)) return;
        RenderManager manager = mc.getRenderManager();
        if (manager.livingPlayer == null) return;
        double distanceSq = entity.getDistanceSqToEntity(manager.livingPlayer);
        double range = entity.isSneaking() ? 32.0D : 64.0D;
        if (distanceSq >= range * range) return;

        float height = (float) y + entity.height + 0.5F;
        // RenderPlayer moves the name up when the server shows something below it.
        if (!entity.isSneaking() && distanceSq < 100.0D
                && ((EntityPlayer) entity).getWorldScoreboard().getObjectiveInDisplaySlot(2) != null) {
            height += mc.fontRendererObj.FONT_HEIGHT * 1.15F * 0.02666667F;
        }
        int halfWidth = mc.fontRendererObj.getStringWidth(entity.getDisplayName().getFormattedText()) / 2;

        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate((float) x, height, (float) z);
            GL11.glNormal3f(0F, 1F, 0F);
            GlStateManager.rotate(-manager.playerViewY, 0F, 1F, 0F);
            GlStateManager.rotate(manager.playerViewX, 1F, 0F, 0F);
            GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.color(1F, 1F, 1F, 1F);
            // To the left of the nick (9x9).
            ClientBadgeRenderer.draw(-halfWidth - 11, -1, 9);
        } finally {
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.popMatrix();
        }
    }
}
