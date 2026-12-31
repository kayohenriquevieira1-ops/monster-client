package com.monsterclient.client.hud;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;

/** WASD, mouse buttons with CPS and space bar, with a short fade when a key is released. */
public final class Keystrokes {
    public static final int WIDTH = 70;
    private final float[] glow = new float[7];
    private long lastFrame;

    private static final int[] ACCENTS = {0xA855F7, 0x3B82F6, 0xEF4444, 0x22C55E, 0xEC4899};

    private static int accent() {
        return ACCENTS[Math.max(0, Math.min(ACCENTS.length - 1, ClientConfig.getSetting("Keys", "Cor", 0)))];
    }

    private static int alpha(int base) {
        int opacity = Math.max(2, Math.min(10, ClientConfig.getSetting("Keys", "Opacidade", 10)));
        return (base * opacity / 10) << 24;
    }

    public static float scale() {
        int mode = ClientConfig.getSetting("Keys", "Escala", 1);
        return mode == 0 ? 0.8F : (mode == 2 ? 1.3F : 1.0F);
    }

    private static boolean mouse() { return ClientConfig.getSetting("Keys", "Mostrar Mouse", 0) == 0; }
    private static boolean space() { return ClientConfig.getSetting("Keys", "Mostrar SPACE", 0) == 0; }
    public static int height() { return 46 + (mouse() ? 22 : 0) + (space() ? 13 : 0); }

    void draw(Minecraft mc, int x, int y, int leftCps, int rightCps) {
        long now = Minecraft.getSystemTime();
        float fade = Math.min(1.0F, (now - lastFrame) / 140.0F);
        lastFrame = now;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0.0F);
        GlStateManager.scale(scale(), scale(), 1.0F);
        FontRenderer f = mc.fontRendererObj;
        key(f, 0, fade, mc.gameSettings.keyBindForward, "W", 24, 0, 22, 22);
        key(f, 1, fade, mc.gameSettings.keyBindLeft, "A", 0, 24, 22, 22);
        key(f, 2, fade, mc.gameSettings.keyBindBack, "S", 24, 24, 22, 22);
        key(f, 3, fade, mc.gameSettings.keyBindRight, "D", 48, 24, 22, 22);
        int next = 48;
        if (mouse()) {
            button(f, 4, fade, mc.gameSettings.keyBindAttack, "LMB", leftCps, 0, next);
            button(f, 5, fade, mc.gameSettings.keyBindUseItem, "RMB", rightCps, 36, next);
            next += 22;
        }
        if (space()) key(f, 6, fade, mc.gameSettings.keyBindJump, null, 0, next, WIDTH, 11);
        GlStateManager.popMatrix();
    }

    private void background(int index, float fade, KeyBinding binding, int x, int y, int w, int h) {
        boolean down = binding.isKeyDown();
        glow[index] = down ? 1.0F : Math.max(0.0F, glow[index] - fade);
        int style = ClientConfig.getSetting("Keys", "Estilo", 0);
        int accent = style == 0 ? accent() : (style == 1 ? 0xDDDDDD : 0x777777);
        RenderUtils.roundedRect(x, y, w, h, 4, alpha(0x8C) | 0x0B0810);
        if (glow[index] > 0.02F) {
            RenderUtils.roundedRect(x, y, w, h, 4, alpha((int) (225 * glow[index])) | accent);
        }
        if (style == 0) RenderUtils.rect(x + 4, y + h - 1, w - 8, 1, alpha(0x99) | accent());
    }

    private int textColor(int index) {
        return glow[index] > 0.5F && ClientConfig.getSetting("Keys", "Estilo", 0) == 1 ? 0xFF111111 : 0xFFFFFFFF;
    }

    private void key(FontRenderer f, int index, float fade, KeyBinding binding, String label,
                     int x, int y, int w, int h) {
        background(index, fade, binding, x, y, w, h);
        if (label == null) {
            RenderUtils.rect(x + w / 2 - 12, y + h / 2.0F - 1, 24, 2, textColor(index));
        } else {
            f.drawString(label, x + (w - f.getStringWidth(label)) / 2, y + (h - 7) / 2, textColor(index));
        }
    }

    private void button(FontRenderer f, int index, float fade, KeyBinding binding, String label,
                        int cps, int x, int y) {
        background(index, fade, binding, x, y, 34, 20);
        if (ClientConfig.getSetting("Keys", "CPS nas teclas", 1) != 0) {
            f.drawString(label, x + (34 - f.getStringWidth(label)) / 2, y + 7, textColor(index));
            return;
        }
        f.drawString(label, x + (34 - f.getStringWidth(label)) / 2, y + 3, textColor(index));
        String text = cps + " CPS";
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 17.0F, y + 12.5F, 0.0F);
        GlStateManager.scale(0.6F, 0.6F, 1.0F);
        f.drawString(text, -f.getStringWidth(text) / 2, 0, textColor(index));
        GlStateManager.popMatrix();
    }
}
