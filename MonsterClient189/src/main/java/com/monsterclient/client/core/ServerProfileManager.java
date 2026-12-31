package com.monsterclient.client.core;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Applies conservative feature allowlists on servers with known published rules.
 * This is a local convenience profile, not an anti-cheat bypass or server approval.
 */
public final class ServerProfileManager {
    private static final Set<String> MUSH_ALLOWED = new HashSet<String>(Arrays.asList(
            "FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
            "Armor", "Potions", "Scoreboard", "ToggleSprint", "FPS Boost",
            "Reduzir Partículas", "Otimizar Nuvens",
            "Otimizar Sombras", "Custom Crosshair", "Freelook",
            "Time Changer", "1.7 Animations",
            "Session Info", "Stopwatch", "Speed", "Motion", "Jump Counter"
    ));

    // isEnabled() roda varias vezes por quadro: so reprocessa quando o endereco muda.
    private static String cachedAddress;
    private static String cachedProfile = "UNKNOWN";

    private ServerProfileManager() {}

    public static String getActiveProfile(Minecraft mc) {
        if (mc == null) return "UNKNOWN";
        ServerData data = mc.getCurrentServerData();
        if (data == null || data.serverIP == null) return "UNKNOWN";
        if (!data.serverIP.equals(cachedAddress)) {
            cachedProfile = profileOf(data.serverIP);
            cachedAddress = data.serverIP;
        }
        return cachedProfile;
    }

    private static String profileOf(String address) {
        String host = address.toLowerCase(Locale.ROOT).trim();
        int portSeparator = host.indexOf(':');
        if (portSeparator >= 0) host = host.substring(0, portSeparator);
        if (isHost(host, "mush.com.br")) return "MUSH";
        if (isHost(host, "kaizenmc.gg")) return "KAIZEN";
        return "UNKNOWN";
    }

    private static boolean isHost(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    public static boolean isModuleAllowed(Minecraft mc, String module) {
        String profile = getActiveProfile(mc);
        // Not allowed on either of these servers.
        if ("ToggleSneak".equals(module) && !"UNKNOWN".equals(profile)) return false;
        if ("MUSH".equals(profile)) return MUSH_ALLOWED.contains(module);
        // Kaizen was confirmed by the user to allow the discussed modules except ToggleSneak.
        // On other servers, preserve the user's normal module configuration.
        return true;
    }
}
