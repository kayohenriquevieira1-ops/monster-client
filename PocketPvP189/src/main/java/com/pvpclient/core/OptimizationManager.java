package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/**
 * Conservative Forge 1.8.9 performance controls. Original values are restored
 * when the related modules are disabled.
 */
public final class OptimizationManager {
    private static boolean captured;
    private static int oldParticles;
    private static int oldClouds;
    private static boolean oldEntityShadows;
    private static boolean oldFancyGraphics;
    private static int oldAmbientOcclusion;
    private static boolean oldUseVbo;
    private static int ramCleanerTicks;

    private OptimizationManager() {}

    public static void tick(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;
        if (!captured) {
            oldParticles = s.particleSetting;
            oldClouds = s.clouds;
            oldEntityShadows = s.entityShadows;
            oldFancyGraphics = s.fancyGraphics;
            oldAmbientOcclusion = s.ambientOcclusion;
            oldUseVbo = s.useVbo;
            captured = true;
        }

        boolean boost = ClientConfig.isEnabled("FPS Boost");
        boolean particles = ClientConfig.isEnabled("Reduzir Partículas")
                || ClientConfig.isEnabled("No Lag Particles") || boost;
        boolean clouds = ClientConfig.isEnabled("Otimizar Nuvens") || boost;
        boolean shadows = ClientConfig.isEnabled("Otimizar Sombras") || boost;

        s.particleSetting = particles ? 2 : oldParticles;
        s.clouds = clouds ? 0 : oldClouds;
        s.entityShadows = shadows ? false : oldEntityShadows;
        if (boost) {
            s.useVbo = true;
            s.fancyGraphics = false;
            s.ambientOcclusion = 0;
        } else {
            s.useVbo = oldUseVbo;
            s.fancyGraphics = oldFancyGraphics;
            s.ambientOcclusion = oldAmbientOcclusion;
        }

        if (ClientConfig.isEnabled("RAM Cleaner")) {
            ramCleanerTicks++;
            if (ramCleanerTicks >= 1200) {
                ramCleanerTicks = 0;
                System.gc();
            }
        } else {
            ramCleanerTicks = 0;
        }
    }

    public static void restore(Minecraft mc) {
        if (!captured || mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;
        s.particleSetting = oldParticles;
        s.clouds = oldClouds;
        s.entityShadows = oldEntityShadows;
        s.fancyGraphics = oldFancyGraphics;
        s.ambientOcclusion = oldAmbientOcclusion;
        s.useVbo = oldUseVbo;
        captured = false;
        ramCleanerTicks = 0;
    }
}