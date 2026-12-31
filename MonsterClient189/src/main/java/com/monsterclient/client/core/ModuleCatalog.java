package com.monsterclient.client.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Central registry for Monster Client module ordering and ClickGUI categories. */
public final class ModuleCatalog {
    public static final String ALL = "TODOS";
    public static final String HUD = "HUD";
    public static final String PVP = "PVP";
    public static final String VISUAL = "VISUAL";
    public static final String MOVEMENT = "MOVIMENTO";
    public static final String PLAYER = "PLAYER";
    public static final String OPTIMIZATION = "OTIMIZAÇÃO";

    private static final String[] HUD_MODULES = {
            "FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
            "Armor", "Potions", "Scoreboard", "Session Info", "Stopwatch", "Clean Chat"
    };
    private static final String[] PVP_MODULES = {
            "1.7 Animations", "Combo Counter", "Hit Counter", "Reach Display", "Hit Delay",
            "Damage Indicator", "Target Info", "Attack Stats"
    };
    private static final String[] MOVEMENT_MODULES = {
            "ToggleSprint", "ToggleSneak", "Freelook", "Speed", "Motion", "Jump Counter"
    };
    private static final String[] PLAYER_MODULES = {
            "Zoom", "Fullbright", "AutoGG", "AutoRespawn", "Item Lock", "Camera"
    };
    private static final String[] VISUAL_MODULES = {
            "Custom Crosshair", "Time Changer", "WeatherChanger", "Hit Color", "Hit Particles",
            "No Camera Shake", "Client Badge", "No Pumpkin"
    };
    private static final String[] OPTIMIZATION_MODULES = {
            "FPS Boost", "Render Boost", "Entity Culling", "Reduzir Partículas",
            "Otimizar Nuvens", "Otimizar Sombras"
    };

    private ModuleCatalog() {}

    public static String categoryOf(String module) {
        if (contains(HUD_MODULES, module)) return HUD;
        if (contains(PVP_MODULES, module)) return PVP;
        if (contains(VISUAL_MODULES, module)) return VISUAL;
        if (contains(MOVEMENT_MODULES, module)) return MOVEMENT;
        if (contains(PLAYER_MODULES, module)) return PLAYER;
        if (contains(OPTIMIZATION_MODULES, module)) return OPTIMIZATION;
        return PVP;
    }

    /** Returns known modules in intentional UI order, leaving out names of removed modules. */
    public static List<String> ordered(Iterable<String> available) {
        Set<String> present = new HashSet<String>();
        for (String name : available) if (name != null) present.add(name);
        List<String> result = new ArrayList<String>();
        appendPresent(result, present, HUD_MODULES);
        appendPresent(result, present, PVP_MODULES);
        appendPresent(result, present, MOVEMENT_MODULES);
        appendPresent(result, present, PLAYER_MODULES);
        appendPresent(result, present, VISUAL_MODULES);
        appendPresent(result, present, OPTIMIZATION_MODULES);
        return result;
    }

    private static void appendPresent(List<String> result, Set<String> present, String[] group) {
        for (String name : group) if (present.contains(name)) result.add(name);
    }

    private static boolean contains(String[] values, String target) {
        return Arrays.asList(values).contains(target);
    }
}
