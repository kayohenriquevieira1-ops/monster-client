package com.pvpclient.mixin;

import com.pvpclient.core.ClientBadgeRenderer;
import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.ClientUserManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity {
    @Inject(method = "canRenderName", at = @At("HEAD"), cancellable = true)
    private void pocketpvp$showOwnNameInThirdPerson(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("Client Badge") && entity != null && entity == mc.thePlayer
                && mc.gameSettings != null && mc.gameSettings.thirdPersonView != 0) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderName", at = @At("TAIL"))
    private void pocketpvp$drawNametagBadge(EntityLivingBase entity, double x, double y, double z, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!ClientConfig.isEnabled("Client Badge") || !(entity instanceof EntityPlayer)
                || !ClientUserManager.isActive((EntityPlayer) entity) || mc.fontRendererObj == null) return;
        if (mc.getRenderManager().livingPlayer == null
                || entity.getDistanceSqToEntity(mc.getRenderManager().livingPlayer) > 4096.0D) return;
        RenderManager manager = mc.getRenderManager();
        String label = entity.getDisplayName().getFormattedText();
        float width = mc.fontRendererObj.getStringWidth(label);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate((float)x, (float)y + entity.height + 0.5F, (float)z);
            GL11.glNormal3f(0F, 1F, 0F);
            GlStateManager.rotate(-manager.playerViewY, 0F, 1F, 0F);
            GlStateManager.rotate(manager.playerViewX, 1F, 0F, 0F);
            GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.color(1F, 1F, 1F, 1F);
            ClientBadgeRenderer.draw((int)(width / 2.0F + 2.0F), -1, 9);
        } finally {
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }
}
