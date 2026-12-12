package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Reversible graphics profile for Forge 1.8.9 / FCL / Pojav.
 * A single baseline snapshot prevents optimization modules from overwriting
 * one another's restore values when users enable or disable them in any order.
 */
public final class OptimizationManager {
    private static boolean captured;
    private static int oldParticles, oldClouds, oldRenderDistance, oldAmbientOcclusion, oldMipmaps;
    private static boolean oldEntityShadows, oldUseVbo;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) tick(Minecraft.getMinecraft());
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;

        boolean boost = ClientConfig.isEnabled("FPS Boost");
        boolean particles = ClientConfig.isEnabled("Reduzir Partículas")
                || ClientConfig.isEnabled("No Lag Particles");
        boolean clouds = ClientConfig.isEnabled("Otimizar Nuvens");
        boolean shadows = ClientConfig.isEnabled("Otimizar Sombras");
        boolean any = boost || particles || clouds || shadows;

        if (!any) {
            restore(mc);
            return;
        }

        // Capture the user's real settings only once, before any module changes them.
        if (!captured) {
            oldParticles = s.particleSetting;
            oldClouds = s.clouds;
            oldRenderDistance = s.renderDistanceChunks;
            oldAmbientOcclusion = s.ambientOcclusion;
            oldMipmaps = s.mipmapLevels;
            oldEntityShadows = s.entityShadows;
            oldUseVbo = s.useVbo;
            captured = true;
        }

        if (boost) {
            s.renderDistanceChunks = clamp(ClientConfig.getSetting("FPS Boost",
                    "Distância de Renderização", 8), 2, 16);
            s.particleSetting = clamp(ClientConfig.getSetting("FPS Boost", "Partículas", 2), 0, 2);
            s.clouds = clamp(ClientConfig.getSetting("FPS Boost", "Nuvens", 0), 0, 2);
            s.ambientOcclusion = clamp(ClientConfig.getSetting("FPS Boost",
                    "Iluminação Suave", 0), 0, 2);
            s.entityShadows = ClientConfig.getSetting("FPS Boost", "Sombras de Entidades", 1) == 0;
            s.useVbo = ClientConfig.getSetting("FPS Boost", "VBO", 0) == 0;
            s.mipmapLevels = clamp(ClientConfig.getSetting("FPS Boost", "Mipmaps", 0), 0, 4);
        }

        // Standalone optimizers layer on top of FPS Boost without losing the baseline.
        if (particles) s.particleSetting = 2;
        if (clouds) s.clouds = 0;
        if (shadows) s.entityShadows = false;
    }

    public static void restore(Minecraft mc) {
        if (!captured || mc == null || mc.gameSettings == null) return;
        GameSettings s = mc.gameSettings;
        s.particleSetting = oldParticles;
        s.clouds = oldClouds;
        s.renderDistanceChunks = oldRenderDistance;
        s.ambientOcclusion = oldAmbientOcclusion;
        s.mipmapLevels = oldMipmaps;
        s.entityShadows = oldEntityShadows;
        s.useVbo = oldUseVbo;
        captured = false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}