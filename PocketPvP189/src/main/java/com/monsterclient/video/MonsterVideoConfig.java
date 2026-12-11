package com.monsterclient.video;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Persistent client-side video options. Stored beside options.txt. */
// Settings are loaded from the active Minecraft game directory by the video GUI.
public final class MonsterVideoConfig {
    public enum ParticleMode { ALL, DECREASED, MINIMAL, OFF }
    private static final Properties VALUES = new Properties();
    private static File file;
    public static boolean fastMath = true;
    public static boolean smartAnimations = true;
    public static ParticleMode renderParticles = ParticleMode.DECREASED;
    public static boolean weather = true;
    public static boolean fog = true;
    public static boolean sky = true;
    public static boolean smoothFps = true;
    public static int chunkUpdates = 2;

    private MonsterVideoConfig() {}

    public static synchronized void load(File minecraftDir) {
        if (minecraftDir == null) return;
        if (!minecraftDir.exists()) minecraftDir.mkdirs();
        file = new File(minecraftDir, "options_monster.txt");
        if (file.isFile()) {
            FileInputStream in = null;
            try { in = new FileInputStream(file); VALUES.load(in); }
            catch (Exception e) { System.err.println("[MONSTER VIDEO] Load: " + e.getMessage()); }
            finally { if (in != null) try { in.close(); } catch (Exception ignored) {} }
        }
        fastMath = getBoolean("fastMath", fastMath);
        smartAnimations = getBoolean("smartAnimations", smartAnimations);
        weather = getBoolean("weather", weather);
        fog = getBoolean("fog", fog);
        sky = getBoolean("sky", sky);
        smoothFps = getBoolean("smoothFps", smoothFps);
        try { renderParticles = ParticleMode.valueOf(VALUES.getProperty("renderParticles", renderParticles.name())); }
        catch (IllegalArgumentException ignored) { renderParticles = ParticleMode.DECREASED; }
        try { chunkUpdates = Math.max(1, Math.min(5, Integer.parseInt(VALUES.getProperty("chunkUpdates", "2")))); }
        catch (NumberFormatException ignored) { chunkUpdates = 2; }
        save();
    }

    private static boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, String.valueOf(fallback)));
    }

    public static synchronized void save() {
        if (file == null) return;
        VALUES.setProperty("fastMath", String.valueOf(fastMath));
        VALUES.setProperty("smartAnimations", String.valueOf(smartAnimations));
        VALUES.setProperty("renderParticles", renderParticles.name());
        VALUES.setProperty("weather", String.valueOf(weather));
        VALUES.setProperty("fog", String.valueOf(fog));
        VALUES.setProperty("sky", String.valueOf(sky));
        VALUES.setProperty("smoothFps", String.valueOf(smoothFps));
        VALUES.setProperty("chunkUpdates", String.valueOf(Math.max(1, Math.min(5, chunkUpdates))));
        FileOutputStream out = null;
        try { out = new FileOutputStream(file); VALUES.store(out, "Monster Client video settings"); }
        catch (Exception e) { System.err.println("[MONSTER VIDEO] Save: " + e.getMessage()); }
        finally { if (out != null) try { out.close(); } catch (Exception ignored) {} }
    }
}
