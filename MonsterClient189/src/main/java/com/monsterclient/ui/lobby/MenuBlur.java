package com.monsterclient.ui.lobby;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;

/**
 * Softens what is already on screen by copying it down to a quarter size and stretching it back.
 * No shaders or extra framebuffers. Turns itself off on a GL error or on slow devices.
 */
final class MenuBlur {
    private int texture, textureWidth, textureHeight;
    private boolean disabled, checked;
    private long lastFrame;
    private float frameMillis = 16.0F;

    void apply(int width, int height) {
        long now = Minecraft.getSystemTime();
        if (lastFrame != 0L && now - lastFrame < 500L) frameMillis += (now - lastFrame - frameMillis) * 0.02F;
        lastFrame = now;
        if (frameMillis > 45.0F) disabled = true;
        if (disabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        int w = mc.displayWidth, h = mc.displayHeight;
        if (!checked) while (GL11.glGetError() != GL11.GL_NO_ERROR) { /* drop older errors */ }
        allocate(w, h);
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.disableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.bindTexture(texture);
        GlStateManager.color(1, 1, 1, 1);

        // Full size, then half, then quarter. Each pass reuses the lower left of one texture.
        copy(w, h);
        int sourceWidth = w, sourceHeight = h;
        for (int pass = 0; pass < 2; pass++) {
            int targetWidth = Math.max(1, sourceWidth / 2), targetHeight = Math.max(1, sourceHeight / 2);
            GlStateManager.viewport(0, 0, targetWidth, targetHeight);
            quad(width, height, sourceWidth, sourceHeight, 0, 0);
            copy(targetWidth, targetHeight);
            sourceWidth = targetWidth;
            sourceHeight = targetHeight;
        }
        GlStateManager.viewport(0, 0, w, h);
        quad(width, height, sourceWidth, sourceHeight, 0, 0);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1, 1, 1, 0.3F);
        quad(width, height, sourceWidth, sourceHeight, 1.5F, 0);
        quad(width, height, sourceWidth, sourceHeight, -1.5F, 0);
        quad(width, height, sourceWidth, sourceHeight, 0, 1.5F);

        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        if (!checked) {
            checked = true;
            if (GL11.glGetError() != GL11.GL_NO_ERROR) {
                disabled = true;
                System.err.println("[MONSTERCLIENT] Desfoque do menu desativado neste renderizador.");
            }
        }
    }

    private void allocate(int w, int h) {
        int needWidth = powerOfTwo(w), needHeight = powerOfTwo(h);
        if (texture != 0 && needWidth == textureWidth && needHeight == textureHeight) return;
        release();
        textureWidth = needWidth;
        textureHeight = needHeight;
        texture = TextureUtil.glGenTextures();
        GlStateManager.bindTexture(texture);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, textureWidth, textureHeight, 0,
                GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 33071);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 33071);
    }

    private static int powerOfTwo(int value) {
        int result = 1;
        while (result < value) result <<= 1;
        return result;
    }

    private static void copy(int w, int h) {
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);
    }

    /** offset is in texels of the source. */
    private void quad(int width, int height, int sourceWidth, int sourceHeight, float offsetX, float offsetY) {
        double u0 = offsetX / textureWidth, v0 = offsetY / textureHeight;
        double u1 = u0 + (sourceWidth - 0.5) / textureWidth, v1 = v0 + (sourceHeight - 0.5) / textureHeight;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(0, height, 0).tex(u0, v0).endVertex();
        buffer.pos(width, height, 0).tex(u1, v0).endVertex();
        buffer.pos(width, 0, 0).tex(u1, v1).endVertex();
        buffer.pos(0, 0, 0).tex(u0, v1).endVertex();
        tessellator.draw();
    }

    void release() {
        if (texture != 0) TextureUtil.deleteTexture(texture);
        texture = 0;
    }
}
