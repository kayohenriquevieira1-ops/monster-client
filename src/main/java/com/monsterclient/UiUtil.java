package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Helpers de desenho leves (poucas chamadas de GL) para manter o FPS alto. */
public class UiUtil {

    public static final int PURPLE = 0xFF8B5CF6;
    public static final int PURPLE_DARK = 0xFF5B34B8;
    public static final int PURPLE_LIGHT = 0xFFC4B5FD;
    public static final int PANEL = 0xAA120A22;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFFA79CC4;

    /** Retângulo com cantos arredondados, usando só ~2r+1 chamadas de drawRect. */
    public static void roundedRect(int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            Gui.drawRect(x, y, x + w, y + h, color);
            return;
        }
        Gui.drawRect(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            Gui.drawRect(x + inset, y + i, x + w - inset, y + i + 1, color);
            Gui.drawRect(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Painel com borda de 1px. */
    public static void panel(int x, int y, int w, int h, int r, int border, int fill) {
        roundedRect(x, y, w, h, r, border);
        roundedRect(x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    public static void drawScaled(String text, float x, float y, float scale, int color) {
        FontRenderer fr = Minecraft.getMinecraft().fontRendererObj;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0f);
        GlStateManager.scale(scale, scale, 1f);
        fr.drawStringWithShadow(text, 0f, 0f, color);
        GlStateManager.popMatrix();
    }

    public static void drawCenteredScaled(String text, float cx, float y, float scale, int color) {
        FontRenderer fr = Minecraft.getMinecraft().fontRendererObj;
        float w = fr.getStringWidth(text) * scale;
        drawScaled(text, cx - w / 2f, y, scale, color);
    }

    public static void toggleSwitch(int x, int y, boolean on) {
        roundedRect(x, y, 26, 12, 6, on ? PURPLE : 0xFF3A3050);
        roundedRect(on ? x + 15 : x + 1, y + 1, 10, 10, 5, WHITE);
    }

    private static final Map<String, ResourceLocation> TEX = new HashMap<String, ResourceLocation>();

    private static ResourceLocation tex(String path) {
        ResourceLocation rl = TEX.get(path);
        if (rl == null) {
            rl = new ResourceLocation("monsterclient", "textures/gui/" + path + ".png");
            TEX.put(path, rl);
        }
        return rl;
    }

    /** Desenha uma imagem esticada para w x h, com cor de tinta (0xAARRGGBB). */
    public static void image(String path, int x, int y, int w, int h, int argb) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex(path));
        float a = ((argb >> 24) & 255) / 255f;
        float r = ((argb >> 16) & 255) / 255f;
        float g = ((argb >> 8) & 255) / 255f;
        float b = (argb & 255) / 255f;
        GlStateManager.enableBlend();
        GlStateManager.color(r, g, b, a);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0f, 0f, w, h, (float) w, (float) h);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    public static void icon(String name, int x, int y, int size, int argb) {
        image("icons/" + name, x, y, size, size, argb);
    }
}
