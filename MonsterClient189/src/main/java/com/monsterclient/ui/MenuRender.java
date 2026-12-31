package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

final class MenuRender {
    private MenuRender() {}

    /** Draws part of a texture (UV from 0 to 1) with soft alpha edges. */
    static void texture(ResourceLocation location, float x, float y, float w, float h,
                        float u0, float v0, float u1, float v1, int color) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(location);
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        GlStateManager.color(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F,
                (color & 255) / 255.0F, ((color >>> 24) & 255) / 255.0F);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(x, y + h, 0).tex(u0, v1).endVertex();
        buffer.pos(x + w, y + h, 0).tex(u1, v1).endVertex();
        buffer.pos(x + w, y, 0).tex(u1, v0).endVertex();
        buffer.pos(x, y, 0).tex(u0, v0).endVertex();
        tessellator.draw();
        GlStateManager.enableAlpha();
        GlStateManager.color(1, 1, 1, 1);
    }
}
