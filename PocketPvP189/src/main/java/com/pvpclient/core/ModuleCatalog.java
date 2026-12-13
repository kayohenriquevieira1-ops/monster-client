package com.pvpclient.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Central registry for PocketPvP module ordering and ClickGUI categories. */
public final class ModuleCatalog {
    public static final String ALL = "TODOS";
    public static final String HUD = "HUD";
    public static final String PVP = "PVP";
    public static final String VISUAL = "VISUAL";
    public static final String OPTIMIZATION = "OTIMIZAÇÃO";

    private static final String[] HUD_MODULES = {
            "FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
            "Armor", "Potions", "Scoreboard", "Clean Chat"
    };
    private static final String[] PVP_MODULES = {
            "ToggleSprint", "ToggleSneak", "Freelook", "Zoom",
            "1.7 Animations", "Combo Counter", "Reach Display", "Item Lock"
    };
    private static final String[] VISUAL_MODULES = {
            "Fullbright", "Custom Crosshair", "Time Changer", "Hit Color", "No Camera Shake", "Client Badge", "No Pumpkin"
    };
    private static final String[] OPTIMIZATION_MODULES = {
            "FPS Boost", "Render Boost", "Entity Culling", "No Lag Particles", "Reduzir Partículas",
            "Otimizar Nuvens", "Otimizar Sombras"
    };

    private ModuleCatalog() {}

    public static String categoryOf(String module) {
        if (contains(HUD_MODULES, module)) return HUD;
        if (contains(PVP_MODULES, module)) return PVP;
        if (contains(VISUAL_MODULES, module)) return VISUAL;
        if (contains(OPTIMIZATION_MODULES, module)) return OPTIMIZATION;
        return PVP;
    }

    /** Returns known modules in intentional UI order, then preserves unknown saved modules. */
    public static List<String> ordered(Iterable<String> available) {
        Set<String> present = new HashSet<String>();
        for (String name : available) if (name != null) present.add(name);
        List<String> result = new ArrayList<String>();
        appendPresent(result, present, HUD_MODULES);
        appendPresent(result, present, PVP_MODULES);
        appendPresent(result, present, VISUAL_MODULES);
        appendPresent(result, present, OPTIMIZATION_MODULES);
        TreeSet<String> unknown = new TreeSet<String>(present);
        unknown.removeAll(result);
        result.addAll(unknown);
        return result;
    }

    private static void appendPresent(List<String> result, Set<String> present, String[] group) {
        for (String name : group) if (present.contains(name)) result.add(name);
    }

    private static boolean contains(String[] values, String target) {
        return Arrays.asList(values).contains(target);
    }
}
