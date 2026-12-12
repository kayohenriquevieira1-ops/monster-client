package com.pvpclient.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Map<String, Boolean> enabled = new LinkedHashMap<String, Boolean>();
    public static final Map<String, Integer> hudX = new LinkedHashMap<String, Integer>();
    public static final Map<String, Integer> hudY = new LinkedHashMap<String, Integer>();
    public static final Map<String, Map<String, Integer>> moduleSettings = new LinkedHashMap<String, Map<String, Integer>>();
    private static File file;
    private ClientConfig() {}

    public static void load(File configDir) {
        if (!configDir.exists()) configDir.mkdirs();
        file = new File(configDir, "pocketpvp.json");
        if (file.isFile()) {
            try {
                FileReader reader = new FileReader(file);
                Data d = GSON.fromJson(reader, Data.class);
                reader.close();
                if (d != null) {
                    if (d.enabled != null) enabled.putAll(d.enabled);
                    if (d.hudX != null) hudX.putAll(d.hudX);
                    if (d.hudY != null) hudY.putAll(d.hudY);
                    if (d.moduleSettings != null) moduleSettings.putAll(d.moduleSettings);
                }
            } catch (Exception e) {
                System.err.println("[POCKETPVP] Falha ao carregar config: " + e.getMessage());
            }
        }
        enabled.remove("RAM Cleaner");
        String[] names = {"FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
                "Armor", "Potions", "Scoreboard", "ToggleSprint", "ToggleSneak", "Fullbright",
                "FPS Boost", "Entity Culling", "No Lag Particles", "Reduzir Partículas",
                "Otimizar Nuvens", "Otimizar Sombras", "Custom Crosshair",
                "Combo Counter", "Reach Display", "Zoom", "Time Changer", "Freelook",
                "1.7 Animations", "Hit Color", "Clean Chat", "No Camera Shake"};
        int index = 0;
        for (String n : names) {
            if (!enabled.containsKey(n)) enabled.put(n, !isExperimentalModule(n));
            if (!hudX.containsKey(n)) hudX.put(n, "Scoreboard".equals(n) ? -1 : 5);
            if (!hudY.containsKey(n)) hudY.put(n, 5 + index * 12);
            index++;
        }
        // Each 1.7 animation switch is stored as an integer (0=OFF, 1=ON)
        // inside moduleSettings, preserving compatibility with existing JSON files.
        ensureSetting("1.7 Animations", "Bater defendendo", 1);
        ensureSetting("1.7 Animations", "Swing ao comer/beber", 1);
        ensureSetting("1.7 Animations", "Swing com arco", 1);
        ensureSetting("1.7 Animations", "Armadura vermelha", 1);
        ensureSetting("1.7 Animations", "Bloqueio em 3ª pessoa", 1);
        ensureSetting("1.7 Animations", "Agachar suave", 1);
        if (hudX.get("Scoreboard") != null && hudX.get("Scoreboard") == 5) hudX.put("Scoreboard", -1);
        if (hudY.get("Scoreboard") != null && hudY.get("Scoreboard") == 113) hudY.put("Scoreboard", 5);
        if (hudX.get("Keys") != null && hudX.get("Keys") == 5
                && hudY.get("Keys") != null && hudY.get("Keys") <= 53) {
            hudX.put("Keys", 100);
            hudY.put("Keys", 53);
        }
        save();
    }

    private static void ensureSetting(String module, String setting, int defaultValue) {
        Map<String, Integer> values = moduleSettings.get(module);
        if (values == null) {
            values = new LinkedHashMap<String, Integer>();
            moduleSettings.put(module, values);
        }
        if (!values.containsKey(setting)) values.put(setting, defaultValue);
    }
    public static boolean isAnimationEnabled(String key) {
        return getSetting("1.7 Animations", key, 1) != 0;
    }
    private static boolean isExperimentalModule(String n) {
        return "1.7 Animations".equals(n) || "Custom Crosshair".equals(n) || "Combo Counter".equals(n)
                || "Reach Display".equals(n) || "Zoom".equals(n) || "Time Changer".equals(n)
                || "Entity Culling".equals(n) || "RAM Cleaner".equals(n)
                || "No Lag Particles".equals(n) || "Freelook".equals(n)
                || "Hit Color".equals(n) || "Clean Chat".equals(n) || "No Camera Shake".equals(n);
    }
    public static boolean isEnabled(String n) { return Boolean.TRUE.equals(enabled.get(n)); }
    public static void toggle(String n) {
        boolean value = !isEnabled(n); enabled.put(n, value); save();
        System.out.println("[POCKETPVP] Modulo " + (value ? "ativado: " : "desativado: ") + n);
    }
    public static void setEnabled(String n, boolean value) {
        boolean changed = isEnabled(n) != value; enabled.put(n, value); save();
        if (changed) System.out.println("[POCKETPVP] Modulo " + (value ? "ativado: " : "desativado: ") + n);
    }
    public static int getSetting(String module, String setting, int defaultValue) {
        Map<String, Integer> values = moduleSettings.get(module);
        if (values == null || !values.containsKey(setting)) return defaultValue;
        return values.get(setting);
    }
    public static void setSetting(String module, String setting, int value) {
        Map<String, Integer> values = moduleSettings.get(module);
        if (values == null) { values = new LinkedHashMap<String, Integer>(); moduleSettings.put(module, values); }
        values.put(setting, value); save();
    }
    public static int getModuleKey(String module) { return getSetting(module, "Atalho", 0); }
    public static void setModuleKey(String module, int keyCode) { setSetting(module, "Atalho", Math.max(0, keyCode)); }
    public static void save() {
        if (file == null) return;
        try {
            FileWriter w = new FileWriter(file);
            Data d = new Data(); d.enabled = enabled; d.hudX = hudX; d.hudY = hudY; d.moduleSettings = moduleSettings;
            GSON.toJson(d, w); w.close();
        } catch (Exception e) { System.err.println("[POCKETPVP] Falha ao salvar config: " + e.getMessage()); }
    }
    private static class Data {
        Map<String, Boolean> enabled;
        Map<String, Integer> hudX, hudY;
        Map<String, Map<String, Integer>> moduleSettings;
    }
}