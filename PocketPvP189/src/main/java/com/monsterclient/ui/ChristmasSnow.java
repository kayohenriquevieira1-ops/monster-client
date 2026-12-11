package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/** Lightweight animated Christmas snowfall; intentionally capped for mobile renderers. */
public final class ChristmasSnow {
    private static final int COUNT = 34;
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
            SPEED[i] = 0.45F + (i % 5) * 0.19F;
            SIZE[i] = 1.0F + (i % 3) * 0.55F;
        }
        initialized = true;
        lastWidth = width;
        lastHeight = height;
    }

    public static void draw(GuiScreen screen, int tick) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || screen == null) return;
        int w = screen.width, h = screen.height;
        if (!initialized || w != lastWidth || h != lastHeight) initialize(w, h);
        for (int i = 0; i < COUNT; i++) {
            float x = X[i] + (float)Math.sin((tick + i * 13) * 0.025D) * (3.0F + i % 4);
            float y = (Y[i] + tick * SPEED[i]) % (h + 8);
            int alpha = 115 + (i % 4) * 30;
            int color = (alpha << 24) | (i % 5 == 0 ? 0xDCCBFF : 0xFFFFFF);
            RenderUtils.roundedRect(x, y, SIZE[i], SIZE[i] + 1.0F, 1.5F, color);
        }
        // A few tiny violet glints tie the snow to the client palette.
        for (int i = 0; i < 5; i++) {
            float x = (i * 173 + tick / 3) % Math.max(1, w);
            float y = (i * 97 + tick / 2) % Math.max(1, h);
            RenderUtils.rect(x, y, 1, 1, 0x779D00FF);
        }
    }
}
