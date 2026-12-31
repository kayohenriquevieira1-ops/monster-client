package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

/** Smooth menu font (Inter, SIL OFL) from a pre-rendered atlas. Falls back to the vanilla font. */
final class MenuFont {
    private static final ResourceLocation ATLAS = new ResourceLocation("monsterclient", "textures/menu/font.png");
    private static final int[] WIDTHS = {7,8,14,17,17,26,17,8,10,10,14,18,8,12,8,10,17,11,16,17,17,16,17,15,17,17,8,9,18,18,18,14,26,19,17,19,19,16,15,19,19,7,15,18,15,24,20,20,17,20,17,17,17,19,19,27,19,19,17,10,10,10,13,12,9,15,16,15,16,15,10,16,16,7,7,15,7,23,16,16,16,16,10,14,9,16,15,22,15,15,15,12,9,12,18,7,8,15,16,19,15,8,15,16,24,12,16,18,0,17,12,12,18,12,12,9,16,16,8,9,8,12,16,22,23,24,14,19,19,19,19,19,19,26,19,16,16,16,16,7,7,7,7,20,20,20,20,20,20,20,18,20,19,19,19,19,19,17,17,15,15,15,15,15,15,24,15,15,15,15,15,7,7,7,7,15,16,16,16,16,16,16,18,16,16,16,16,16,15,16,15};

    private MenuFont() {}

    private static int index(char c) {
        if (c >= 32 && c < 127) return c - 32;
        if (c >= 160 && c < 256) return c - 160 + 95;
        return -1;
    }

    private static boolean supported(String text) {
        for (int i = 0; i < text.length(); i++) if (index(text.charAt(i)) < 0) return false;
        return true;
    }

    static float width(String raw, float size) {
        String text = EnumChatFormatting.getTextWithoutFormattingCodes(raw);
        if (!supported(text)) return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) * size / 10.0F;
        float total = 0;
        for (int i = 0; i < text.length(); i++) total += WIDTHS[index(text.charAt(i))];
        return total * size / 26.0F;
    }

    static String trim(String text, float size, float max) {
        String result = EnumChatFormatting.getTextWithoutFormattingCodes(text);
        if (width(result, size) <= max) return result;
        while (result.length() > 0 && width(result + "...", size) > max) result = result.substring(0, result.length() - 1);
        return result + "...";
    }

    /** y is the top of the line; a line is about 1.3 * size tall. */
    static void draw(String raw, float x, float y, float size, int color) {
        String text = EnumChatFormatting.getTextWithoutFormattingCodes(raw);
        if (!supported(text)) {
            Minecraft.getMinecraft().fontRendererObj.drawString(text, x, y + size * 0.2F, color, false);
            return;
        }
        float k = size / 26.0F;
        for (int i = 0; i < text.length(); i++) {
            int n = index(text.charAt(i));
            float u = (n % 16) * 32 / 512.0F, v = (n / 16) * 40 / 512.0F;
            MenuRender.texture(ATLAS, x - 2 * k, y - 4 * k, 32 * k, 40 * k, u, v, u + 32 / 512.0F, v + 40 / 512.0F, color);
            x += WIDTHS[n] * k;
        }
    }
}
