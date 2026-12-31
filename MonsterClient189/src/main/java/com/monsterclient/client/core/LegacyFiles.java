package com.monsterclient.client.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Copies settings saved under the client's former name. Runs before the configs are loaded,
 * never overwrites a current file and keeps the old ones, so going back a version still works.
 * The old file names below must stay as they are.
 */
public final class LegacyFiles {
    private LegacyFiles() {}

    public static void migrate(File configDir) {
        // Main file and backup move together: the loader falls back to the backup.
        if (!new File(configDir, "monsterclient.json").exists()) {
            copy(configDir, "pocketpvp.json.bak", "monsterclient.json.bak");
            copy(configDir, "pocketpvp.json", "monsterclient.json");
        }
        copy(configDir, "pocketpvp-menu.txt", "monsterclient-menu.txt");
    }

    private static void copy(File dir, String from, String to) {
        File source = new File(dir, from), target = new File(dir, to);
        if (!source.isFile() || target.exists()) return;
        try {
            Files.copy(source.toPath(), target.toPath());
            System.out.println("[MONSTERCLIENT] Configuracao migrada: " + from + " -> " + to);
        } catch (IOException e) {
            System.err.println("[MONSTERCLIENT] Falha ao migrar " + from + ": " + e);
        }
    }
}
