from pathlib import Path

ROOT = Path("proj")
def edit(path, old, new):
    p = ROOT / path
    s = p.read_text(encoding="utf-8")
    if new in s:
        return
    if old not in s:
        raise SystemExit("Trecho não encontrado: " + str(path) + " :: " + old[:70])
    p.write_text(s.replace(old, new), encoding="utf-8")

edit("src/main/java/com/monsterclient/Settings.java",
'''    public static boolean oldAnimations = true;''',
'''    public static boolean oldAnimations = true;
    public static boolean freelookEnabled = false;
    public static boolean hitDelayFix = false;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        oldAnimations = true;''',
'''        oldAnimations = true;
        freelookEnabled = false;
        hitDelayFix = false;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        oldAnimations = bool(p, "oldAnimations", oldAnimations);''',
'''        oldAnimations = bool(p, "oldAnimations", oldAnimations);
        freelookEnabled = bool(p, "freelookEnabled", freelookEnabled);
        hitDelayFix = bool(p, "hitDelayFix", hitDelayFix);''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        p.setProperty("oldAnimations", String.valueOf(oldAnimations));''',
'''        p.setProperty("oldAnimations", String.valueOf(oldAnimations));
        p.setProperty("freelookEnabled", String.valueOf(freelookEnabled));
        p.setProperty("hitDelayFix", String.valueOf(hitDelayFix));''')
edit("src/main/java/com/monsterclient/Features.java",
'''import net.minecraftforge.client.event.RenderLivingEvent;''',
'''import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;''')
edit("src/main/java/com/monsterclient/Features.java",
'''    public static final KeyBinding KEY_MENU''',
'''    public static final KeyBinding KEY_FREELOOK = new KeyBinding("Freelook", Keyboard.KEY_V, "MONSTER CLIENT");
    public static final KeyBinding KEY_MENU''')
edit("src/main/java/com/monsterclient/Features.java",
'''    private boolean fullbrightApplied;''',
'''    private boolean fullbrightApplied;
    private boolean freelookActive;
    private float freelookYaw, freelookPitch;
    private java.lang.reflect.Field clickDelayField;''')
edit("src/main/java/com/monsterclient/Features.java",
'''        updateFullbright(gs);''',
'''        if (KEY_FREELOOK.isPressed() && Settings.freelookEnabled && player != null) {
            freelookActive = !freelookActive;
            if (freelookActive) { freelookYaw = player.rotationYaw; freelookPitch = player.rotationPitch; }
        }
        if (!Settings.freelookEnabled) freelookActive = false;
        if (Settings.hitDelayFix) clearLocalHitDelay(mc);

        updateFullbright(gs);''')
edit("src/main/java/com/monsterclient/Features.java",
'''    // ---------------------------------------------------------------- fullbright''',
'''    // ---------------------------------------------------------------- Freelook / Hit Delay Fix

    @SubscribeEvent
    public void onFreelookMouse(MouseEvent event) {
        if (!freelookActive || Minecraft.getMinecraft().currentScreen != null || event.button >= 0) return;
        freelookYaw += event.dx * 0.15f;
        freelookPitch -= event.dy * 0.15f;
        if (freelookPitch > 90f) freelookPitch = 90f;
        if (freelookPitch < -90f) freelookPitch = -90f;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (freelookActive && Settings.freelookEnabled) {
            event.yaw = freelookYaw;
            event.pitch = freelookPitch;
        }
    }

    // Ajusta apenas o contador local; o servidor continua controlando seu cooldown.
    private void clearLocalHitDelay(Minecraft mc) {
        try {
            if (clickDelayField == null) {
                try { clickDelayField = Minecraft.class.getDeclaredField("leftClickCounter"); }
                catch (NoSuchFieldException ignored) { clickDelayField = Minecraft.class.getDeclaredField("field_71429_W"); }
                clickDelayField.setAccessible(true);
            }
            clickDelayField.setInt(mc, 0);
        } catch (Throwable ignored) { }
    }

    // ---------------------------------------------------------------- fullbright''')
edit("src/main/java/com/monsterclient/MonsterClient.java",
'''        ClientRegistry.registerKeyBinding(Features.KEY_ZOOM);''',
'''        ClientRegistry.registerKeyBinding(Features.KEY_ZOOM);
        ClientRegistry.registerKeyBinding(Features.KEY_FREELOOK);''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''    private static Row tHurt() {''',
'''    private static Row tFreelook() { return toggle("Freelook (tecla V)", "crosshair", () -> Settings.freelookEnabled, () -> Settings.freelookEnabled = !Settings.freelookEnabled); }
    private static Row tHitDelay() { return toggle("Hit Delay Fix (local)", "swords", () -> Settings.hitDelayFix, () -> Settings.hitDelayFix = !Settings.hitDelayFix); }
    private static Row tHurt() {''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tHurt());''',
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tFreelook()); rows.add(tHitDelay()); rows.add(tHurt());''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tHurt());''',
'''rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tFreelook()); rows.add(tHitDelay()); rows.add(tHurt());''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt());''',
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tFreelook()); rows.add(tHitDelay()); rows.add(tHurt());''')

# A versão base já não contém ViewModel; confirmar que nenhum controle antigo é reintroduzido.
for p in (ROOT / "src/main/java/com/monsterclient").glob("*.java"):
    text = p.read_text(encoding="utf-8")
    if "tViewModel" in text or "viewModelScale" in text or "viewModelEnabled" in text:
        raise SystemExit("Item View ainda presente em " + str(p))

# Freelook mobile: separar a orientação da câmera da orientação do corpo.
edit("src/main/java/com/monsterclient/Features.java",
'''    private boolean freelookActive;
    private float freelookYaw, freelookPitch;
    private java.lang.reflect.Field clickDelayField;''',
'''    private boolean freelookActive;
    private float freelookYaw, freelookPitch;
    private float freelookBodyYaw, freelookBodyPitch, freelookHeadYaw, freelookRenderYaw;
    private java.lang.reflect.Field clickDelayField;''')
edit("src/main/java/com/monsterclient/Features.java",
'''            if (freelookActive) { freelookYaw = player.rotationYaw; freelookPitch = player.rotationPitch; }''',
'''            if (freelookActive) {
                freelookYaw = player.rotationYaw;
                freelookPitch = player.rotationPitch;
                freelookBodyYaw = player.rotationYaw;
                freelookBodyPitch = player.rotationPitch;
                freelookHeadYaw = player.rotationYawHead;
                freelookRenderYaw = player.renderYawOffset;
            }''')
edit("src/main/java/com/monsterclient/Features.java",
'''        if (!Settings.freelookEnabled) freelookActive = false;
        if (Settings.hitDelayFix) clearLocalHitDelay(mc);''',
'''        if (!Settings.freelookEnabled) freelookActive = false;
        // A câmera livre gira separadamente; o corpo mantém a direção inicial.
        if (freelookActive && player != null) {
            player.rotationYaw = freelookBodyYaw;
            player.rotationPitch = freelookBodyPitch;
            player.rotationYawHead = freelookHeadYaw;
            player.renderYawOffset = freelookRenderYaw;
        }
        if (Settings.hitDelayFix) clearLocalHitDelay(mc);''')

print("Módulos PvP aplicados: Freelook e Hit Delay Fix local.")

# Freelook: respeitar a sensibilidade configurada no Minecraft 1.8.9.
edit("src/main/java/com/monsterclient/Features.java",
'''        freelookYaw += event.dx * 0.15f;
        freelookPitch -= event.dy * 0.15f;''',
'''        float sensitivity = Minecraft.getMinecraft().gameSettings.mouseSensitivity * 0.6f + 0.2f;
        sensitivity = sensitivity * sensitivity * sensitivity * 8.0f;
        freelookYaw += event.dx * sensitivity * 0.15f;
        freelookPitch -= event.dy * sensitivity * 0.15f;''')
# Ao sair do mundo, encerrar a câmera livre para não carregar estado antigo.
edit("src/main/java/com/monsterclient/Features.java",
'''        if (player == null) {
            if (zooming) stopZoom(gs);''',
'''        if (player == null) {
            freelookActive = false;
            if (zooming) stopZoom(gs);''')

# Identidade da atualização multiplataforma 0.1.6.
edit("build.gradle.kts", 'version = "0.1.5"', 'version = "0.1.6"')
edit("src/main/java/com/monsterclient/MonsterClient.java", 'version = "0.1.5"', 'version = "0.1.6"')
edit("src/main/java/com/monsterclient/MonsterClient.java", 'VERSION = "0.1.5"', 'VERSION = "0.1.6"')
