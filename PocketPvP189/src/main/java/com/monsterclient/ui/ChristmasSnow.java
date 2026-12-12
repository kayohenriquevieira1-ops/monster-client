package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;
import org.lwjgl.BufferUtils;
import java.nio.IntBuffer;

/** Lightweight Christmas snowfall with optional GUI-area clipping for mobile renderers. */
public final class ChristmasSnow {
    private static final int COUNT = 42;
    private static final float[] X = new float[COUNT];
    private static final float[] Y = new float[COUNT];
    private static final float[] SPEED = new float[COUNT];
    private static final float[] SIZE = new float[COUNT];
    private static boolean initialized;
    private static int lastWidth, lastHeight;
    private ChristmasSnow() {}

    private static void initialize(int width, int height) {
        for (int i = 0; i < COUNT; i++) {
            X[i] = ((i * 7919) % 1000) / 1000.0F * width;
            Y[i] = ((i * 3571) % 1000) / 1000.0F * height;
            SPEED[i] = 0.30F + (i % 7) * 0.115F;
            SIZE[i] = 0.8F + (i % 5) * 0.34F;
        }
        initialized = true;
        lastWidth = width;
        lastHeight = height;
    }

    /** Draws snow only inside the supplied rectangle, in scaled GUI coordinates. */
    public static void drawClipped(GuiScreen screen, int tick, int left, int top, int areaWidth, int areaHeight) {
        drawRegion(screen, tick, left, top, areaWidth, areaHeight, true);
    }

    /** Full-screen snowfall, intended for the main menu background only. */
    public static void draw(GuiScreen screen, int tick) {
        if (screen == null) return;
        drawRegion(screen, tick, 0, 0, screen.width, screen.height, false);
    }

    private static void drawRegion(GuiScreen screen, int tick, int left, int top,
                                   int areaWidth, int areaHeight, boolean clip) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || screen == null || areaWidth <= 0 || areaHeight <= 0) return;
        if (!initialized || areaWidth != lastWidth || areaHeight != lastHeight)
            initialize(areaWidth, areaHeight);

        boolean oldScissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        IntBuffer oldBox = BufferUtils.createIntBuffer(4);
        if (clip) {
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, oldBox);
            ScaledResolution sr = new ScaledResolution(mc);
            int scale = sr.getScaleFactor();
            int displayHeight = mc.displayHeight;
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(left * scale, displayHeight - (top + areaHeight) * scale,
                    areaWidth * scale, areaHeight * scale);
        }

        for (int i = 0; i < COUNT; i++) {
            float drift = (float)Math.sin((tick * 0.018D) + i * 1.7D) * (3.0F + (i % 5));
            float x = left + X[i] + drift;
            float y = top + (Y[i] + tick * SPEED[i]) % (areaHeight + 10);
            float size = SIZE[i];
            int alpha = 82 + (i % 5) * 29;
            int color = (alpha << 24) | (i % 7 == 0 ? 0xD9C5FF : 0xF4F0FF);
            if (size > 1.7F) RenderUtils.roundedRect(x - 1.0F, y - 1.0F, size + 2.0F, size + 2.0F, 2.0F, 0x229D00FF);
            RenderUtils.roundedRect(x, y, size, size + 1.0F, 2.0F, color);
        }
        for (int i = 0; i < 4; i++) {
            float x = left + (i * 173 + tick / 4) % Math.max(1, areaWidth);
            float y = top + (i * 97 + tick / 3) % Math.max(1, areaHeight);
            RenderUtils.roundedRect(x, y, 1.4F, 1.4F, 1.0F, 0x779D00FF);
        }

        if (clip) {
            GL11.glScissor(oldBox.get(0), oldBox.get(1), oldBox.get(2), oldBox.get(3));
            if (!oldScissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }
}
