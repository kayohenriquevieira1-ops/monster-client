from pathlib import Path

ROOT = Path("proj")
def edit(path, old, new):
    p = ROOT / path
    s = p.read_text(encoding="utf-8")
    if new in s:
        return
    if old not in s:
        raise SystemExit("Trecho não encontrado: " + str(path) + " :: " + old[:90])
    p.write_text(s.replace(old, new, 1), encoding="utf-8")

# Zoom: transição gradual, sem alterar smoothCamera (que controla o movimento do mouse).
edit("src/main/java/com/monsterclient/Features.java",
'''    private static final float ZOOM_FOV = 30f;''',
'''    private static final float ZOOM_FOV = 30f;
    private static final float ZOOM_EASING = 0.35f;
    private static final float ZOOM_EPSILON = 0.35f;''')
edit("src/main/java/com/monsterclient/Features.java",
'''    private boolean savedSmooth;
    private boolean zooming;''',
'''    private boolean savedSmooth;
    private boolean zooming;''')  # manter compatibilidade binária do estado existente
edit("src/main/java/com/monsterclient/Features.java",
'''        if (!Settings.freelookEnabled) freelookActive = false;
        if (Settings.hitDelayFix) clearLocalHitDelay(mc);''',
'''        if (!Settings.freelookEnabled || mc.currentScreen != null) freelookActive = false;
        if (Settings.hitDelayFix) clearLocalHitDelay(mc);''')
edit("src/main/java/com/monsterclient/Features.java",
'''        if (want && !zooming) {
            savedFov = gs.fovSetting;
            savedSmooth = gs.smoothCamera;
            gs.fovSetting = ZOOM_FOV;
            gs.smoothCamera = true;
            zooming = true;
        } else if (!want && zooming) {
            stopZoom(gs);
        }
    }

    private void stopZoom(GameSettings gs) {
        if (savedFov > 0f) gs.fovSetting = savedFov;
        gs.smoothCamera = savedSmooth;
        zooming = false;
    }''',
'''        if (want && !zooming) {
            savedFov = gs.fovSetting;
            savedSmooth = gs.smoothCamera;
            zooming = true;
        }
        if (!zooming) return;

        float target = want ? ZOOM_FOV : (savedFov > 0f ? savedFov : gs.fovSetting);
        gs.fovSetting += (target - gs.fovSetting) * ZOOM_EASING;
        if (!want && Math.abs(target - gs.fovSetting) <= ZOOM_EPSILON) {
            gs.fovSetting = target;
            gs.smoothCamera = savedSmooth;
            zooming = false;
            savedFov = -1f;
        }
    }

    private void stopZoom(GameSettings gs) {
        if (savedFov > 0f) gs.fovSetting = savedFov;
        gs.smoothCamera = savedSmooth;
        zooming = false;
        savedFov = -1f;
    }''')
edit("src/main/java/com/monsterclient/Features.java",
'''        float sensitivity = Minecraft.getMinecraft().gameSettings.mouseSensitivity * 0.6f + 0.2f;
        sensitivity = sensitivity * sensitivity * sensitivity * 8.0f;
        freelookYaw += event.dx * sensitivity * 0.15f;
        freelookPitch -= event.dy * sensitivity * 0.15f;''',
'''        float sensitivity = Minecraft.getMinecraft().gameSettings.mouseSensitivity * 0.6f + 0.2f;
        sensitivity = sensitivity * sensitivity * sensitivity * 8.0f;
        sensitivity *= Settings.freelookSensitivity;
        freelookYaw = wrapDegrees(freelookYaw + event.dx * sensitivity * 0.15f);
        freelookPitch -= event.dy * sensitivity * 0.15f;''')
edit("src/main/java/com/monsterclient/Features.java",
'''    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {''',
'''    private float wrapDegrees(float angle) {
        angle %= 360f;
        if (angle >= 180f) angle -= 360f;
        if (angle < -180f) angle += 360f;
        return angle;
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {''')

# Sensibilidade independente do Freelook, persistida na configuração.
edit("src/main/java/com/monsterclient/Settings.java",
'''    public static boolean freelookEnabled = false;
    public static boolean hitDelayFix = false;''',
'''    public static boolean freelookEnabled = false;
    public static float freelookSensitivity = 1.0f;
    public static boolean hitDelayFix = false;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        freelookEnabled = false;
        hitDelayFix = false;''',
'''        freelookEnabled = false;
        freelookSensitivity = 1.0f;
        hitDelayFix = false;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        freelookEnabled = bool(p, "freelookEnabled", freelookEnabled);
        hitDelayFix = bool(p, "hitDelayFix", hitDelayFix);''',
'''        freelookEnabled = bool(p, "freelookEnabled", freelookEnabled);
        freelookSensitivity = flt(p, "freelookSensitivity", freelookSensitivity, 0.25f, 2.5f);
        hitDelayFix = bool(p, "hitDelayFix", hitDelayFix);''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        p.setProperty("freelookEnabled", String.valueOf(freelookEnabled));
        p.setProperty("hitDelayFix", String.valueOf(hitDelayFix));''',
'''        p.setProperty("freelookEnabled", String.valueOf(freelookEnabled));
        p.setProperty("freelookSensitivity", String.valueOf(freelookSensitivity));
        p.setProperty("hitDelayFix", String.valueOf(hitDelayFix));''')

print("Melhorias aplicadas: Zoom com easing e restauração do FOV; Freelook com sensibilidade independente e limpeza ao abrir telas.")
