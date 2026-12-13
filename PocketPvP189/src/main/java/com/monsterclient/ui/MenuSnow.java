package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import java.util.Random;

/** Christmas snowfall in three depth layers. Time based, so the speed does not depend on FPS. */
final class MenuSnow {
    private static final ResourceLocation FLAKE = new ResourceLocation("monsterclient", "textures/menu/snowflake.png");
    private static final int COUNT = 130;
    private static final float[] X = new float[COUNT];
    private static final float[] Y = new float[COUNT];
    private static final float[] PHASE = new float[COUNT];

    static {
        Random random = new Random(25L);
        for (int i = 0; i < COUNT; i++) {
            X[i] = random.nextFloat();
            Y[i] = random.nextFloat();
            PHASE[i] = random.nextFloat() * 6.28F;
        }
    }

    private MenuSnow() {}

    static void draw(int width, int height) {
        float time = (Minecraft.getSystemTime() % 3600000L) / 1000.0F;
        for (int i = 0; i < COUNT; i++) {
            int layer = i % 10 < 6 ? 0 : (i % 10 < 9 ? 1 : 2);
            float size = layer == 0 ? 2.0F : (layer == 1 ? 3.5F : 6.0F);
            float speed = layer == 0 ? 0.045F : (layer == 1 ? 0.075F : 0.12F);
            int alpha = layer == 0 ? 0x90 : (layer == 1 ? 0xC8 : 0x9C);
            float y = ((Y[i] + time * speed) % 1.0F) * (height + 12) - 6;
            float x = X[i] * width + (float) Math.sin(time * 0.8F + PHASE[i]) * (3.0F + layer * 3.0F);
            MenuRender.texture(FLAKE, x, y, size, size, 0, 0, 1, 1, (alpha << 24) | 0xF4F6FF);
        }
    }
}
