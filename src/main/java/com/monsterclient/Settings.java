package com.monsterclient;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/** Configurações do client, salvas em config/monsterclient.properties */
public class Settings {

    public static final float[] DEF_X = {0f, 0f, 0f, 1f, 1f};
    public static final float[] DEF_Y = {0f, 0.12f, 0.40f, 0.45f, 0f};

    // Interface
    public static boolean customMenu = true;
    public static boolean customServerList = true;
    public static boolean menuParticles = true;
    public static boolean menuAnim = true;

    // HUD
    public static boolean showFps = true;
    public static boolean showCps = true;
    public static boolean showKeys = true;
    public static boolean showCpsInKeys = false;
    public static boolean showArmor = true;
    public static boolean showPotions = true;
    public static boolean showMonitor = false;
    public static float hudScale = 1.0f;
    public static float[] hudX = DEF_X.clone();
    public static float[] hudY = DEF_Y.clone();

    // Jogabilidade
    public static boolean toggleSprint = true;
    public static boolean zoomEnabled = true;
    public static boolean zoomToggle = false;
    public static boolean hurtCamOff = true;
    public static boolean viewModelEnabled = true;
    public static float viewModelScale = 0.8f;

    // Monster Performance Engine
    public static int profile = 1;            // 0 padrão, 1 desempenho, 2 baixo consumo
    public static boolean performanceMode = true;
    public static int particleLevel = 2;      // 0 todas, 1 reduzidas, 2 mínimas
    public static boolean fastGraphics = true;
    public static boolean noShadows = true;
    public static boolean noBobbing = true;
    public static boolean fullbright = false;
    public static boolean entityCulling = true;
    public static int cullDist = 48;
    public static int maxFps = 0;             // 0 = não mexer, 260 = ilimitado
    public static int renderDist = 0;         // 0 = não mexer
    public static int menuFps = 30;

    /** Quando true, os ajustes de desempenho são aplicados de novo (ao entrar num mundo). */
    public static boolean applyPerf = true;

    private static File file;

    private static File file() {
        if (file == null) {
            File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
            dir.mkdirs();
            file = new File(dir, "monsterclient.properties");
        }
        return file;
    }

    public static void resetHudPositions() {
        hudX = DEF_X.clone();
        hudY = DEF_Y.clone();
        save();
    }

    /** Perfis prontos de consumo. */
    public static void applyProfile(int p) {
        profile = p;
        if (p == 0) {
            performanceMode = false;
            entityCulling = false;
            maxFps = 0;
            renderDist = 0;
            particleLevel = 0;
            menuFps = 30;
            menuParticles = true;
            menuAnim = true;
        } else if (p == 1) {
            performanceMode = true;
            entityCulling = true;
            cullDist = 48;
            maxFps = 0;
            renderDist = 0;
            particleLevel = 2;
            menuFps = 30;
            menuParticles = true;
            menuAnim = true;
        } else {
            performanceMode = true;
            entityCulling = true;
            cullDist = 32;
            maxFps = 60;
            renderDist = 4;
            particleLevel = 2;
            menuFps = 15;
            menuParticles = false;
            menuAnim = false;
        }
        applyPerf = true;
        save();
    }

    public static void reset() {
        customMenu = true;
        customServerList = true;
        showFps = true;
        showCps = true;
        showKeys = true;
        showCpsInKeys = false;
        showArmor = true;
        showPotions = true;
        showMonitor = false;
        hudScale = 1.0f;
        hudX = DEF_X.clone();
        hudY = DEF_Y.clone();
        toggleSprint = true;
        zoomEnabled = true;
        zoomToggle = false;
        hurtCamOff = true;
        viewModelEnabled = true;
        viewModelScale = 0.8f;
        fastGraphics = true;
        noShadows = true;
        noBobbing = true;
        fullbright = false;
        cullDist = 48;
        applyProfile(1);
    }

    public static void load() {
        File f = file();
        if (!f.exists()) {
            save();
            return;
        }
        Properties p = new Properties();
        InputStream in = null;
        try {
            in = new FileInputStream(f);
            p.load(in);
        } catch (IOException e) {
            return;
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) { }
            }
        }
        customMenu = bool(p, "customMenu", customMenu);
        customServerList = bool(p, "customServerList", customServerList);
        menuParticles = bool(p, "menuParticles", menuParticles);
        menuAnim = bool(p, "menuAnim", menuAnim);
        showFps = bool(p, "showFps", showFps);
        showCps = bool(p, "showCps", showCps);
        showKeys = bool(p, "showKeys", showKeys);
        showCpsInKeys = bool(p, "showCpsInKeys", showCpsInKeys);
        showArmor = bool(p, "showArmor", showArmor);
        showPotions = bool(p, "showPotions", showPotions);
        showMonitor = bool(p, "showMonitor", showMonitor);
        hudScale = flt(p, "hudScale", hudScale, 0.5f, 2.0f);
        for (int i = 0; i < DEF_X.length; i++) {
            hudX[i] = flt(p, "hudX" + i, DEF_X[i], 0f, 1f);
            hudY[i] = flt(p, "hudY" + i, DEF_Y[i], 0f, 1f);
        }
        toggleSprint = bool(p, "toggleSprint", toggleSprint);
        zoomEnabled = bool(p, "zoomEnabled", zoomEnabled);
        zoomToggle = bool(p, "zoomToggle", zoomToggle);
        hurtCamOff = bool(p, "hurtCamOff", hurtCamOff);
        viewModelEnabled = bool(p, "viewModelEnabled", viewModelEnabled);
        viewModelScale = flt(p, "viewModelScale", viewModelScale, 0.3f, 1.0f);
        profile = (int) flt(p, "profile", profile, 0f, 2f);
        performanceMode = bool(p, "performanceMode", performanceMode);
        particleLevel = (int) flt(p, "particleLevel", particleLevel, 0f, 2f);
        fastGraphics = bool(p, "fastGraphics", fastGraphics);
        noShadows = bool(p, "noShadows", noShadows);
        noBobbing = bool(p, "noBobbing", noBobbing);
        fullbright = bool(p, "fullbright", fullbright);
        entityCulling = bool(p, "entityCulling", entityCulling);
        cullDist = (int) flt(p, "cullDist", cullDist, 16f, 128f);
        maxFps = (int) flt(p, "maxFps", maxFps, 0f, 260f);
        renderDist = (int) flt(p, "renderDist", renderDist, 0f, 32f);
        menuFps = (int) flt(p, "menuFps", menuFps, 10f, 60f);
        applyPerf = true;
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("customMenu", String.valueOf(customMenu));
        p.setProperty("customServerList", String.valueOf(customServerList));
        p.setProperty("menuParticles", String.valueOf(menuParticles));
        p.setProperty("menuAnim", String.valueOf(menuAnim));
        p.setProperty("showFps", String.valueOf(showFps));
        p.setProperty("showCps", String.valueOf(showCps));
        p.setProperty("showKeys", String.valueOf(showKeys));
        p.setProperty("showCpsInKeys", String.valueOf(showCpsInKeys));
        p.setProperty("showArmor", String.valueOf(showArmor));
        p.setProperty("showPotions", String.valueOf(showPotions));
        p.setProperty("showMonitor", String.valueOf(showMonitor));
        p.setProperty("hudScale", String.valueOf(hudScale));
        for (int i = 0; i < DEF_X.length; i++) {
            p.setProperty("hudX" + i, String.valueOf(hudX[i]));
            p.setProperty("hudY" + i, String.valueOf(hudY[i]));
        }
        p.setProperty("toggleSprint", String.valueOf(toggleSprint));
        p.setProperty("zoomEnabled", String.valueOf(zoomEnabled));
        p.setProperty("zoomToggle", String.valueOf(zoomToggle));
        p.setProperty("hurtCamOff", String.valueOf(hurtCamOff));
        p.setProperty("viewModelEnabled", String.valueOf(viewModelEnabled));
        p.setProperty("viewModelScale", String.valueOf(viewModelScale));
        p.setProperty("profile", String.valueOf(profile));
        p.setProperty("performanceMode", String.valueOf(performanceMode));
        p.setProperty("particleLevel", String.valueOf(particleLevel));
        p.setProperty("fastGraphics", String.valueOf(fastGraphics));
        p.setProperty("noShadows", String.valueOf(noShadows));
        p.setProperty("noBobbing", String.valueOf(noBobbing));
        p.setProperty("fullbright", String.valueOf(fullbright));
        p.setProperty("entityCulling", String.valueOf(entityCulling));
        p.setProperty("cullDist", String.valueOf(cullDist));
        p.setProperty("maxFps", String.valueOf(maxFps));
        p.setProperty("renderDist", String.valueOf(renderDist));
        p.setProperty("menuFps", String.valueOf(menuFps));
        OutputStream out = null;
        try {
            out = new FileOutputStream(file());
            p.store(out, "MONSTER CLIENT");
        } catch (IOException ignored) {
        } finally {
            if (out != null) {
                try { out.close(); } catch (IOException ignored) { }
            }
        }
    }

    private static boolean bool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }

    private static float flt(Properties p, String key, float def, float min, float max) {
        float v = def;
        try {
            v = Float.parseFloat(p.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException ignored) { }
        if (v < min || v > max) return def;
        return v;
    }
}
