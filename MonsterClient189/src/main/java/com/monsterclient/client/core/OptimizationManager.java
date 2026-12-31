package com.monsterclient.client.core;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Perfil grafico reversivel. Aplica uma vez quando um modulo ou ajuste muda (depois o
 * jogador pode mexer nas opcoes do jogo) e guarda os valores originais em disco.
 */
public final class OptimizationManager {
    private static final String BACKUP = "video";

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) tick(Minecraft.getMinecraft());
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.gameSettings == null || mc.renderGlobal == null) return;
        boolean boost = ClientConfig.isEnabled("FPS Boost");
        boolean particles = ClientConfig.isEnabled("Reduzir Partículas");
        boolean clouds = ClientConfig.isEnabled("Otimizar Nuvens");
        boolean shadows = ClientConfig.isEnabled("Otimizar Sombras");
        Map<String, Integer> original = ClientConfig.getBackup(BACKUP);

        if (!(boost || particles || clouds || shadows)) {
            if (original != null) {
                apply(mc, original);
                ClientConfig.setBackup(BACKUP, null);
            }
            return;
        }

        int[] wanted = {boost ? 1 : 0, particles ? 1 : 0, clouds ? 1 : 0, shadows ? 1 : 0,
                option("Distância de Renderização", 8), option("Partículas", 2), option("Nuvens", 0),
                option("Iluminação Suave", 0), option("Sombras de Entidades", 1), option("VBO", 0),
                option("Mipmaps", 0)};
        int signature = Arrays.hashCode(wanted);
        if (original != null && Integer.valueOf(signature).equals(original.get("signature"))) return;

        if (original == null) original = snapshot(mc.gameSettings);
        else original = new LinkedHashMap<String, Integer>(original);

        // Parte sempre dos valores originais, para desligar um modulo devolver o ajuste dele.
        Map<String, Integer> target = new LinkedHashMap<String, Integer>(original);
        if (boost) {
            target.put("distance", clamp(wanted[4], 2, 16));
            target.put("particles", clamp(wanted[5], 0, 2));
            target.put("clouds", clamp(wanted[6], 0, 2));
            target.put("ao", clamp(wanted[7], 0, 2));
            target.put("shadows", wanted[8] == 0 ? 1 : 0);
            target.put("vbo", wanted[9] == 0 ? 1 : 0);
            target.put("mipmaps", clamp(wanted[10], 0, 4));
        }
        if (particles) target.put("particles", 2);
        if (clouds) target.put("clouds", 0);
        if (shadows) target.put("shadows", 0);

        original.put("signature", signature);
        ClientConfig.setBackup(BACKUP, original);
        apply(mc, target);
    }

    private static int option(String key, int fallback) {
        return ClientConfig.getSetting("FPS Boost", key, fallback);
    }

    private static Map<String, Integer> snapshot(GameSettings s) {
        Map<String, Integer> values = new LinkedHashMap<String, Integer>();
        values.put("distance", s.renderDistanceChunks);
        values.put("particles", s.particleSetting);
        values.put("clouds", s.clouds);
        values.put("ao", s.ambientOcclusion);
        values.put("shadows", s.entityShadows ? 1 : 0);
        values.put("vbo", s.useVbo ? 1 : 0);
        values.put("mipmaps", s.mipmapLevels);
        return values;
    }

    private static void apply(Minecraft mc, Map<String, Integer> v) {
        GameSettings s = mc.gameSettings;
        Map<String, Integer> now = snapshot(s);
        s.renderDistanceChunks = get(v, "distance", now);
        s.particleSetting = get(v, "particles", now);
        s.clouds = get(v, "clouds", now);
        s.ambientOcclusion = get(v, "ao", now);
        s.entityShadows = get(v, "shadows", now) == 1;
        s.useVbo = get(v, "vbo", now) == 1;
        s.mipmapLevels = get(v, "mipmaps", now);
        s.saveOptions();
        if (s.mipmapLevels != now.get("mipmaps")) {
            mc.getTextureMapBlocks().setMipmapLevels(s.mipmapLevels);
            mc.scheduleResourcesRefresh();
        }
        if (mc.theWorld != null && (s.ambientOcclusion != now.get("ao") || (s.useVbo ? 1 : 0) != now.get("vbo"))) {
            mc.renderGlobal.loadRenderers();
        }
    }

    private static int get(Map<String, Integer> values, String key, Map<String, Integer> fallback) {
        Integer value = values.get(key);
        return value != null ? value : fallback.get(key);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
