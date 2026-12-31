package com.monsterclient.client.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Map<String, Boolean> enabled = new LinkedHashMap<String, Boolean>();
    public static final Map<String, Integer> hudX = new LinkedHashMap<String, Integer>();
    public static final Map<String, Integer> hudY = new LinkedHashMap<String, Integer>();
    public static final Map<String, Map<String, Integer>> moduleSettings = new LinkedHashMap<String, Map<String, Integer>>();
    private static File file;
    private ClientConfig() {}

    private static final String[] ORDER = {"FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
                "Armor", "Potions", "Scoreboard", "ToggleSprint", "Fullbright",
                "FPS Boost", "Entity Culling", "Reduzir Partículas",
                "Otimizar Nuvens", "Otimizar Sombras", "Custom Crosshair",
                "Combo Counter", "Reach Display", "Zoom", "Time Changer", "Freelook",
                "1.7 Animations", "Hit Color", "Clean Chat", "No Camera Shake", "Client Badge",
                "No Pumpkin", "Item Lock", "Render Boost",
                "Hit Counter", "Session Info", "Stopwatch", "Speed", "Motion", "Jump Counter", "Hit Delay",
                "Damage Indicator", "Target Info", "Attack Stats", "ToggleSneak", "AutoGG", "AutoRespawn",
                "WeatherChanger", "Camera", "Hit Particles"};

    public static void load(File configDir) {
        if (!configDir.exists()) configDir.mkdirs();
        file = new File(configDir, "monsterclient.json");
        if (file.isFile() && !read(file)) {
            File broken = new File(configDir, "monsterclient.json.broken");
            try { Files.copy(file.toPath(), broken.toPath(), StandardCopyOption.REPLACE_EXISTING); }
            catch (Exception ignored) {}
            read(new File(configDir, "monsterclient.json.bak"));
        } else if (file.isFile()) {
            try { Files.copy(file.toPath(), new File(configDir, "monsterclient.json.bak").toPath(), StandardCopyOption.REPLACE_EXISTING); }
            catch (Exception ignored) {}
        }
        enabled.remove("RAM Cleaner");
        // "No Lag Particles" fazia o mesmo que "Reduzir Partículas".
        if (Boolean.TRUE.equals(enabled.remove("No Lag Particles"))) enabled.put("Reduzir Partículas", true);
        String[] names = ORDER;
        int index = 0;
        for (String n : names) {
            // Modules added after 0.8.0 start off.
            if (!enabled.containsKey(n)) enabled.put(n, index < FIRST_NEW && !isExperimentalModule(n));
            if (!hudX.containsKey(n)) hudX.put(n, defaultX(n));
            if (!hudY.containsKey(n)) hudY.put(n, defaultY(n, index));
            index++;
        }
        // Each 1.7 animation switch is stored as an integer (0=OFF, 1=ON)
        // inside moduleSettings, preserving compatibility with existing JSON files.
        ensureSetting("Zoom", "Atalho", org.lwjgl.input.Keyboard.KEY_C);
        ensureSetting("Freelook", "Atalho", org.lwjgl.input.Keyboard.KEY_V);
        ensureSetting("1.7 Animations", "blockHit", 0);
        ensureSetting("1.7 Animations", "eatAndDrink", 0);
        ensureSetting("1.7 Animations", "bow", 0);
        ensureSetting("1.7 Animations", "redArmor", 0);
        ensureSetting("1.7 Animations", "thirdPersonBlock", 0);
        ensureSetting("1.7 Animations", "smoothSneak", 0);
        save();
    }

    private static final int FIRST_NEW = 31;

    private static int defaultX(String n) {
        if ("Scoreboard".equals(n)) return -1;
        if ("Keys".equals(n)) return 100;
        return newElementRow(n) >= 0 ? 180 : 5;
    }

    private static int defaultY(String n, int index) {
        if ("Scoreboard".equals(n)) return 5;
        if ("Keys".equals(n)) return 53;
        if (newElementRow(n) >= 0) return 5 + newElementRow(n) * 14;
        return 5 + index * 12;
    }

    /** Elements added in 0.9.0 start in their own column so they do not cover the older ones. */
    private static int newElementRow(String n) {
        String[] added = {"Hit Counter", "Stopwatch", "Speed", "Jump Counter", "Hit Delay", "Damage Indicator",
                "Session Info", "", "Motion", "", "", "Target Info", "", "Attack Stats"};
        for (int i = 0; i < added.length; i++) if (added[i].equals(n)) return i;
        return -1;
    }

    public static void resetPosition(String n) {
        hudX.put(n, defaultX(n));
        hudY.put(n, defaultY(n, java.util.Arrays.asList(ORDER).indexOf(n)));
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
        return getSetting("1.7 Animations", key, 0) == 0;
    }
    private static boolean isExperimentalModule(String n) {
        return "1.7 Animations".equals(n) || "Custom Crosshair".equals(n) || "Combo Counter".equals(n)
                || "Reach Display".equals(n) || "Zoom".equals(n) || "Time Changer".equals(n)
                || "Entity Culling".equals(n) || "RAM Cleaner".equals(n)
                || "Hit Color".equals(n) || "Clean Chat".equals(n) || "No Camera Shake".equals(n)
                || "No Pumpkin".equals(n) || "Item Lock".equals(n)
                || "Render Boost".equals(n);
    }
    public static boolean isEnabled(String n) {
        return Boolean.TRUE.equals(enabled.get(n)) && ServerProfileManager.isModuleAllowed(Minecraft.getMinecraft(), n);
    }
    public static void toggle(String n) {
        if (!ServerProfileManager.isModuleAllowed(Minecraft.getMinecraft(), n)) return;
        boolean value = !Boolean.TRUE.equals(enabled.get(n)); enabled.put(n, value); save();
        System.out.println("[MONSTERCLIENT] Modulo " + (value ? "ativado: " : "desativado: ") + n);
    }
    public static void setEnabled(String n, boolean value) {
        if (!ServerProfileManager.isModuleAllowed(Minecraft.getMinecraft(), n)) value = false;
        boolean changed = Boolean.TRUE.equals(enabled.get(n)) != value; enabled.put(n, value); save();
        if (changed) System.out.println("[MONSTERCLIENT] Modulo " + (value ? "ativado: " : "desativado: ") + n);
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
    /** Valores originais do jogador, guardados em disco para sobreviver a um fechamento. */
    public static Map<String, Integer> getBackup(String name) { return moduleSettings.get("_backup_" + name); }
    public static void setBackup(String name, Map<String, Integer> values) {
        if (values == null) moduleSettings.remove("_backup_" + name);
        else moduleSettings.put("_backup_" + name, values);
        save();
    }

    private static boolean read(File source) {
        if (!source.isFile()) return false;
        try {
            byte[] bytes = Files.readAllBytes(source.toPath());
            String json;
            try {
                json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException oldEncoding) {
                json = new String(bytes, Charset.defaultCharset()); // arquivos de versoes antigas
            }
            Data d = GSON.fromJson(json, Data.class);
            if (d == null) return false;
            if (d.enabled != null) enabled.putAll(d.enabled);
            if (d.hudX != null) hudX.putAll(d.hudX);
            if (d.hudY != null) hudY.putAll(d.hudY);
            if (d.moduleSettings != null) moduleSettings.putAll(d.moduleSettings);
            return true;
        } catch (Exception e) {
            System.err.println("[MONSTERCLIENT] Falha ao carregar config: " + e.getMessage());
            return false;
        }
    }

    /** Grava em um temporario e troca, para nao corromper o arquivo se o jogo fechar. */
    public static void save() {
        if (file == null) return;
        try {
            Data d = new Data(); d.enabled = enabled; d.hudX = hudX; d.hudY = hudY; d.moduleSettings = moduleSettings;
            File temp = new File(file.getPath() + ".tmp");
            Files.write(temp.toPath(), GSON.toJson(d).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException noAtomicMove) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) { System.err.println("[MONSTERCLIENT] Falha ao salvar config: " + e.getMessage()); }
    }
    private static class Data {
        Map<String, Boolean> enabled;
        Map<String, Integer> hudX, hudY;
        Map<String, Map<String, Integer>> moduleSettings;
    }
}