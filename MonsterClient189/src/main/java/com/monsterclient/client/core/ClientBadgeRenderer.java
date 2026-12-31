package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.awt.image.BufferedImage;

/** Pixel-art 16x16 badge, based on the supplied Monster Client artwork. */
public final class ClientBadgeRenderer {
    private static ResourceLocation texture;
    private static boolean attempted;

    // 0 transparent, 1 outline, 2 deep purple, 3 neon purple, 4 lilac highlight.
    private static final int[][] ICON_PIXELS = {
        {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
        {0,1,1,1,0,0,0,0,0,0,0,0,0,1,1,1},
        {1,2,4,3,1,0,0,0,0,0,0,1,3,4,2,1},
        {1,2,3,4,3,1,0,0,0,0,1,3,4,3,2,1},
        {1,2,3,3,4,3,1,0,0,1,3,4,3,3,2,1},
        {1,2,3,2,3,4,3,1,1,3,4,3,2,3,2,1},
        {1,2,3,2,2,3,4,3,3,4,3,2,2,3,2,1},
        {1,2,3,2,1,2,3,4,4,3,2,1,2,3,2,1},
        {1,2,3,2,1,1,2,3,3,2,1,1,2,3,2,1},
        {1,2,3,2,1,0,1,2,2,1,0,1,2,3,2,1},
        {1,2,3,2,1,0,0,1,1,0,0,1,2,3,2,1},
        {1,2,3,2,1,0,0,0,0,0,0,1,2,3,2,1},
        {1,2,3,2,1,0,0,0,0,0,0,1,2,3,2,1},
        {1,2,2,2,1,0,0,0,0,0,0,1,2,2,2,1},
        {0,1,1,1,0,0,0,0,0,0,0,0,1,1,1,0},
        {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
    };

    private ClientBadgeRenderer() {}

    private static void ensureTexture() {
        if (texture != null || attempted) return;
        attempted = true;
        try {
            BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            final int[] colors = {
                0x00000000, 0xFF1E1B4B, 0xFF7E22CE, 0xFFA855F7, 0xFFD8B4FE
            };
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    image.setRGB(x, y, colors[ICON_PIXELS[y][x]]);
                }
            }
            texture = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("monster_badge", new DynamicTexture(image));
        } catch (Throwable error) {
            attempted = false;
            System.err.println("[MONSTERCLIENT] Failed to create Client Badge texture: " + error.getMessage());
        }
    }

    /** Draws the badge at the requested GUI/nametag coordinates. */
    public static void draw(int x, int y, int size) {
        draw(x, y, size, 1.0F);
    }

    public static void draw(int x, int y, int size, float alpha) {
        ensureTexture();
        if (texture == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        try {
            GlStateManager.enableTexture2D();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableLighting();
            GlStateManager.color(1F, 1F, 1F, alpha);
            mc.getTextureManager().bindTexture(texture);
            // Whole 16x16 icon scaled down; the unscaled call only showed its left part.
            net.minecraft.client.gui.Gui.drawScaledCustomSizeModalRect(
                    x, y, 0F, 0F, 16, 16, size, size, 16F, 16F);
        } finally {
            // Blend/lighting are restored by each caller: the TAB list and the
            // world nametag need different states afterwards.
            GlStateManager.popMatrix();
        }
    }
}
