package smoke;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.gui.CrosshairEditor;
import com.monsterclient.client.gui.HudEditor;
import com.monsterclient.client.hud.Hud;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.GuiMonsterServers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Drives a real client for the in-game test (only built with -Psmoke). Mouse actions are sent
 * to the X server by the CI script, so they go through the same path as a player's.
 */
@Mod(modid = "monstersmoke", name = "Monster Smoke", version = "1")
public class SmokeMod {
    private final List<Runnable> steps = new ArrayList<Runnable>();
    private final List<Integer> waits = new ArrayList<Integer>();
    private int index, wait = 100, failures;
    private final File out = new File("smoke-out");

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        out.mkdirs();
        script();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || index >= steps.size()) return;
        if (--wait > 0) return;
        try {
            steps.get(index).run();
        } catch (Throwable t) {
            check("step " + index + " threw " + t, false);
            t.printStackTrace();
        }
        wait = waits.get(index);
        index++;
    }

    private void step(int ticksAfter, Runnable action) {
        steps.add(action);
        waits.add(ticksAfter);
    }

    private static Minecraft mc() { return Minecraft.getMinecraft(); }

    private void check(String what, boolean ok) {
        if (!ok) failures++;
        System.out.println("SMOKE " + (ok ? "PASS " : "FAIL ") + what);
    }

    private void shot(final String name) {
        step(5, new Runnable() { public void run() {
            ScreenShotHelper.saveScreenshot(out, name + ".png", mc().displayWidth, mc().displayHeight, mc().getFramebuffer());
        }});
    }

    private void command(String line) {
        try { Files.write(new File(out, "cmd").toPath(), (line + "\n").getBytes("UTF-8")); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    private static Object field(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static void only(String... modules) {
        for (String name : Hud.NAMES) ClientConfig.enabled.put(name, false);
        for (String name : modules) ClientConfig.enabled.put(name, true);
    }

    /** Window pixel of a point in GUI units. */
    private static String pixel(float x, float y) {
        net.minecraft.client.gui.ScaledResolution r = new net.minecraft.client.gui.ScaledResolution(mc());
        return Math.round(x * r.getScaleFactor()) + " " + Math.round(y * r.getScaleFactor());
    }

    /** Window pixel of a point of the game screen as the HUD editor currently shows it. */
    private static String editorPixel(float x, float y) {
        Object editor = mc().currentScreen;
        float scale = (Float) call(editor, "viewScale");
        return pixel((Float) call(editor, "baseX") + (Float) field(editor, "panX") + x * scale,
                (Float) call(editor, "baseY") + (Float) field(editor, "panY") + y * scale);
    }

    private static Object call(Object target, String name) {
        try {
            java.lang.reflect.Method m = target.getClass().getDeclaredMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private float[] place(String name) {
        net.minecraft.client.gui.ScaledResolution r = new net.minecraft.client.gui.ScaledResolution(mc());
        return Hud.position(name, Hud.bounds(mc(), name, true), r.getScaledWidth(), r.getScaledHeight());
    }

    private void script() {
        step(60, new Runnable() { public void run() {
            mc().gameSettings.guiScale = 2;
            mc().gameSettings.pauseOnLostFocus = false;
            check("main menu is ours: " + mc().currentScreen,
                    mc().currentScreen != null && mc().currentScreen.getClass().getSimpleName().equals("GuiMonsterMainMenu"));
        }});
        shot("01-menu");
        step(100, new Runnable() { public void run() {
            net.minecraft.client.multiplayer.ServerList list = new net.minecraft.client.multiplayer.ServerList(mc());
            list.loadServerList();
            list.addServerData(new net.minecraft.client.multiplayer.ServerData("Servidor de teste", "127.0.0.1:1", false));
            list.addServerData(new net.minecraft.client.multiplayer.ServerData("Mush", "mush.com.br", false));
            list.saveServerList();
            mc().displayGuiScreen(new GuiMultiplayer(mc().currentScreen));
        }});
        step(1, new Runnable() { public void run() {
            check("server list replaced", mc().currentScreen instanceof GuiMonsterServers);
        }});
        shot("02-servers");
        step(400, new Runnable() { public void run() {
            mc().launchIntegratedServer("smoke", "smoke", new WorldSettings(1L, WorldSettings.GameType.CREATIVE,
                    false, false, WorldType.FLAT));
        }});

        // CPS alone, fed by real clicks.
        step(40, new Runnable() { public void run() {
            check("joined a world", mc().thePlayer != null);
            mc().displayGuiScreen(null);
            only("CPS");
            command("CLICKS");
        }});
        step(5, new Runnable() { public void run() {
            check("CPS counts left clicks: " + Hud.leftCps(), Hud.leftCps() > 0);
            check("CPS counts right clicks: " + Hud.rightCps(), Hud.rightCps() > 0);
            check("Keystrokes is off", !ClientConfig.isEnabled("Keys"));
        }});
        shot("03-cps-alone");
        step(20, new Runnable() { public void run() {
            ClientConfig.hudX.put("CPS", 5000);
            ClientConfig.hudY.put("CPS", 3000);
            float[] p = place("CPS");
            net.minecraft.client.gui.ScaledResolution r = new net.minecraft.client.gui.ScaledResolution(mc());
            check("off-screen CPS is pulled back inside", p[0] < r.getScaledWidth() && p[1] < r.getScaledHeight());
        }});
        shot("04-cps-was-offscreen");

        // Every HUD element and module together.
        step(60, new Runnable() { public void run() {
            ClientConfig.hudX.put("CPS", 5);
            ClientConfig.hudY.put("CPS", 29);
            for (String name : ClientConfig.enabled.keySet()) ClientConfig.enabled.put(name, true);
            for (String name : new String[]{"FPS Boost", "Render Boost", "Entity Culling", "Time Changer",
                    "AutoRespawn", "Scoreboard"}) ClientConfig.enabled.put(name, false);
        }});
        shot("05-all-hud");

        // Own nametag badge, standing and sneaking.
        step(40, new Runnable() { public void run() {
            only();
            ClientConfig.enabled.put("Client Badge", true);
            ClientConfig.enabled.put("ToggleSneak", false);
            mc().gameSettings.thirdPersonView = 2;
        }});
        shot("06-name-standing");
        step(30, new Runnable() { public void run() {
            KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), true);
        }});
        shot("07-name-sneaking");
        step(5, new Runnable() { public void run() {
            KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), false);
            mc().gameSettings.thirdPersonView = 0;
        }});

        // HUD editor: zoom with the wheel, then drag with the mouse.
        final int[] saved = new int[4];
        step(30, new Runnable() { public void run() {
            only("FPS", "CPS", "Keys");
            ClientConfig.hudX.put("CPS", 200);
            ClientConfig.hudY.put("CPS", 120);
            mc().displayGuiScreen(new HudEditor());
        }});
        shot("08-editor");
        step(60, new Runnable() { public void run() {
            saved[0] = ClientConfig.hudX.get("CPS");
            saved[1] = ClientConfig.hudY.get("CPS");
            command("WHEELUP " + editorPixel(200, 120));
        }});
        step(5, new Runnable() { public void run() {
            float zoom = (Float) field(mc().currentScreen, "zoom");
            check("wheel zooms the editor: " + zoom, zoom > 1.1F);
            check("zoom moves nothing", ClientConfig.hudX.get("CPS") == saved[0] && ClientConfig.hudY.get("CPS") == saved[1]);
            check("zoom keeps element size", Hud.scalePercent("CPS") == 100);
        }});
        shot("09-editor-zoom");
        step(40, new Runnable() { public void run() { mc().displayGuiScreen(new HudEditor()); } });
        step(60, new Runnable() { public void run() {
            saved[0] = ClientConfig.hudX.get("CPS");
            saved[1] = ClientConfig.hudY.get("CPS");
            saved[2] = ClientConfig.hudX.get("Keys");
            saved[3] = ClientConfig.hudY.get("Keys");
            command("DRAG " + editorPixel(saved[0] + 10, saved[1] + 3) + " " + editorPixel(saved[0] + 90, saved[1] + 53));
        }});
        step(5, new Runnable() { public void run() {
            int x = ClientConfig.hudX.get("CPS"), y = ClientConfig.hudY.get("CPS");
            check("dragging moves CPS: " + saved[0] + "," + saved[1] + " -> " + x + "," + y,
                    Math.abs(x - saved[0] - 80) <= 3 && Math.abs(y - saved[1] - 50) <= 3);
            check("Keystrokes did not move",
                    ClientConfig.hudX.get("Keys") == saved[2] && ClientConfig.hudY.get("Keys") == saved[3]);
        }});
        shot("10-editor-dragged");

        step(30, new Runnable() { public void run() { mc().displayGuiScreen(new ClickGuiScreen()); } });
        shot("11-clickgui");
        step(30, new Runnable() { public void run() {
            ClientConfig.enabled.put("Custom Crosshair", true);
            mc().displayGuiScreen(new CrosshairEditor(new ClickGuiScreen()));
        }});
        shot("12-crosshair-editor");
        for (int i = 0; i < 8; i++) {
            final int style = i;
            step(10, new Runnable() { public void run() {
                mc().displayGuiScreen(null);
                only();
                ClientConfig.setSetting("Custom Crosshair", "Estilo", style);
                ClientConfig.setSetting("Custom Crosshair", "Contorno", style == 7 ? 0 : 1);
                ClientConfig.setSetting("Custom Crosshair", "Ponto", style == 7 ? 0 : 1);
            }});
            shot("20-crosshair-" + style);
        }
        step(20, new Runnable() { public void run() {
            System.out.println("SMOKE DONE failures=" + failures);
            mc().shutdown();
        }});
    }
}
