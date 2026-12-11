package com.monsterclient.video;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Persistent video options that are connected to active rendering hooks. */
public final class MonsterVideoConfig {
    public enum ParticleMode { ALL, DECREASED, MINIMAL, OFF }
    private static final Properties VALUES = new Properties();
    private static File file;
    public static ParticleMode renderParticles = ParticleMode.DECREASED;
    public static boolean weather = true;
    public static boolean fog = true;
    public static boolean sky = true;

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
        weather = getBoolean("weather", weather);
        fog = getBoolean("fog", fog);
        sky = getBoolean("sky", sky);
        try { renderParticles = ParticleMode.valueOf(VALUES.getProperty("renderParticles", renderParticles.name())); }
        catch (IllegalArgumentException ignored) { renderParticles = ParticleMode.DECREASED; }
        save();
    }

    private static boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, String.valueOf(fallback)));
    }

    public static synchronized void save() {
        if (file == null) return;
        VALUES.setProperty("weather", String.valueOf(weather));
        VALUES.setProperty("fog", String.valueOf(fog));
        VALUES.setProperty("sky", String.valueOf(sky));
        VALUES.setProperty("renderParticles", renderParticles.name());
        FileOutputStream out = null;
        try { out = new FileOutputStream(file); VALUES.store(out, "PocketPvP video settings"); }
        catch (Exception e) { System.err.println("[MONSTER VIDEO] Save: " + e.getMessage()); }
        finally { if (out != null) try { out.close(); } catch (Exception ignored) {} }
    }
}
