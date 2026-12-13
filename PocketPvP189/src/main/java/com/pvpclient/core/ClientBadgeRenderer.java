package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.awt.image.BufferedImage;

/** Pixel-art Monster Client badge generated at runtime to avoid a binary asset dependency. */
public final class ClientBadgeRenderer {
    private static ResourceLocation texture;
    private static boolean attempted;
    private ClientBadgeRenderer() {}

    private static void ensureTexture() {
        if (texture != null || attempted) return;
        attempted = true;
        try {
            BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            int dark = 0xFF1E1B4B;
            int purple = 0xFFA855F7;
            int glow = 0xFFD8B4FE;
            int[][] pixels = {
                {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
                {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
                {0,0,0,dark,dark,0,0,0,0,0,dark,dark,0,0,0,0},
                {0,0,dark,purple,purple,dark,0,0,0,dark,purple,purple,dark,0,0,0},
                {0,0,dark,purple,glow,purple,dark,0,dark,purple,glow,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,dark,0,dark,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,dark,0,dark,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,dark,0,dark,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,dark,dark,dark,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,purple,dark,purple,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,purple,dark,purple,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,purple,dark,0,dark,purple,purple,purple,dark,0,0,0},
                {0,0,dark,purple,purple,dark,0,0,0,dark,purple,purple,dark,0,0,0},
                {0,0,0,dark,dark,0,0,0,0,0,dark,dark,0,0,0,0},
                {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
                {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
            };
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                int value = pixels[y][x];
                if (value != 0) image.setRGB(x, y, value);
            }
            texture = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("pocketpvp_client_badge", new DynamicTexture(image));
        } catch (Throwable error) {
            attempted = false;
            System.err.println("[POCKETPVP] Nao foi possivel criar o Client Badge: " + error.getMessage());
        }
    }

    public static void draw(int x, int y, int size) {
        ensureTexture();
        if (texture == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        net.minecraft.client.renderer.GlStateManager.disableLighting();
        net.minecraft.client.renderer.GlStateManager.enableBlend();
        net.minecraft.client.renderer.GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(texture);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(x, y, 0F, 0F, size, size, 16F, 16F);
        net.minecraft.client.renderer.GlStateManager.color(1F, 1F, 1F, 1F);
        net.minecraft.client.renderer.GlStateManager.disableBlend();
    }
}
