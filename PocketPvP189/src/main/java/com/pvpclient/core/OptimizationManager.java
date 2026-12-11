package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/**
 * Conservative Forge 1.8.9 performance controls.
 * Each setting group captures its value immediately before activation and
 * restores it when the last option in that group is disabled.
 */
public final class OptimizationManager {
    private static boolean particlesCaptured;
    private static int oldParticles;
    private static boolean cloudsCaptured;
    private static int oldClouds;
    private static boolean shadowsCaptured;
    private static boolean oldEntityShadows;
    private static boolean boostCaptured;
    private static boolean oldFancyGraphics;
    private static int oldAmbientOcclusion;
    private static boolean oldUseVbo;

    private OptimizationManager() {}

    public static void tick(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;

        boolean boost = ClientConfig.isEnabled("FPS Boost");
        boolean particles = boost || ClientConfig.isEnabled("Reduzir Partículas")
                || ClientConfig.isEnabled("No Lag Particles");
        boolean clouds = boost || ClientConfig.isEnabled("Otimizar Nuvens");
        boolean shadows = boost || ClientConfig.isEnabled("Otimizar Sombras");

        if (particles) {
            if (!particlesCaptured) {
                oldParticles = s.particleSetting;
                particlesCaptured = true;
            }
            s.particleSetting = 2;
        } else if (particlesCaptured) {
            s.particleSetting = oldParticles;
            particlesCaptured = false;
        }

        if (clouds) {
            if (!cloudsCaptured) {
                oldClouds = s.clouds;
                cloudsCaptured = true;
            }
            s.clouds = 0;
        } else if (cloudsCaptured) {
            s.clouds = oldClouds;
            cloudsCaptured = false;
        }

        if (shadows) {
            if (!shadowsCaptured) {
                oldEntityShadows = s.entityShadows;
                shadowsCaptured = true;
            }
            s.entityShadows = false;
        } else if (shadowsCaptured) {
            s.entityShadows = oldEntityShadows;
            shadowsCaptured = false;
        }

        if (boost) {
            if (!boostCaptured) {
                oldUseVbo = s.useVbo;
                oldFancyGraphics = s.fancyGraphics;
                oldAmbientOcclusion = s.ambientOcclusion;
                boostCaptured = true;
            }
            s.useVbo = true;
            s.fancyGraphics = false;
            s.ambientOcclusion = 0;
        } else if (boostCaptured) {
            s.useVbo = oldUseVbo;
            s.fancyGraphics = oldFancyGraphics;
            s.ambientOcclusion = oldAmbientOcclusion;
            boostCaptured = false;
        }

        // Deliberately do not call System.gc(): forced garbage collection can
        // cause frame-time spikes on Android/ART and does not free live objects.
        // RAM Cleaner remains an experimental placeholder until a safe strategy exists.
    }

    public static void restore(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;
        if (particlesCaptured) s.particleSetting = oldParticles;
        if (cloudsCaptured) s.clouds = oldClouds;
        if (shadowsCaptured) s.entityShadows = oldEntityShadows;
        if (boostCaptured) {
            s.useVbo = oldUseVbo;
            s.fancyGraphics = oldFancyGraphics;
            s.ambientOcclusion = oldAmbientOcclusion;
        }
        particlesCaptured = false;
        cloudsCaptured = false;
        shadowsCaptured = false;
        boostCaptured = false;
    }
}