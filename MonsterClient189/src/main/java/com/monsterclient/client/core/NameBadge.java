package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/** The badge beside a nametag. Call only while the name's own transform is active. */
public final class NameBadge {
    private NameBadge() {}

    public static void draw(Entity entity, String text, float alpha) {
        if (!(entity instanceof EntityPlayer) || !ClientConfig.isEnabled("Client Badge")
                || !ClientUserManager.isActive((EntityPlayer) entity)) return;
        // Other labels (scoreboard line under the name) use different text.
        if (text == null || !text.equals(entity.getDisplayName().getFormattedText())) return;
        int halfWidth = Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) / 2;
        // Vanilla raises this one name by 10 pixels.
        int y = "deadmau5".equals(text) ? -11 : -1;
        GlStateManager.enableBlend();
        ClientBadgeRenderer.draw(-halfWidth - 11, y, 9, alpha);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
