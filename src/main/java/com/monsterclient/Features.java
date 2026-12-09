package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.HashSet;
import java.util.Set;

/**
 * Funções que rodam a cada tick: sprint automático, zoom, fullbright, Hurt Camera OFF,
 * Entity Culling e os ajustes do Monster Performance Engine.
 */
public class Features {

    public static final KeyBinding KEY_ZOOM = new KeyBinding("Zoom", Keyboard.KEY_C, "MONSTER CLIENT");
    public static final KeyBinding KEY_MENU = new KeyBinding("Abrir configurações", Keyboard.KEY_RSHIFT, "MONSTER CLIENT");

    private static final float ZOOM_FOV = 30f;
    private static final Set<Integer> HIDDEN = new HashSet<Integer>();
    private static int minFps = 0;

    private long lastTick;
    private int tickCount;
    private final int[] fpsRing = new int[100];
    private int fpsIdx;

    private boolean sprintForced;

    private float savedFov = -1f;
    private boolean savedSmooth;
    private boolean zooming;
    private boolean zoomHeld;

    private float savedGamma = -1f;
    private boolean fullbrightApplied;

    public static boolean isHidden(int entityId) { return HIDDEN.contains(entityId); }

    public static int hiddenCount() { return HIDDEN.size(); }

    public static int minFps() { return minFps; }

    /**
     * No Forge 1.8.9 os eventos de tick ficam no barramento do FML. Este objeto é registrado nos dois
     * barramentos; a trava abaixo evita rodar duas vezes caso o mesmo tick chegue pelos dois.
     */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long now = System.nanoTime();
        if (now - lastTick < 5000000L) return;
        lastTick = now;
        try {
            tick();
        } catch (Throwable t) {
            Diag.tick(t);
        }
    }

    private void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;
        EntityPlayerSP player = mc.thePlayer;

        trackFps();

        boolean menuKey = KEY_MENU.isPressed();
        if (menuKey && player != null && mc.currentScreen == null) {
            mc.displayGuiScreen(new MonsterSettingsScreen(null));
        }

        updateFullbright(gs);
        updateEngine(gs, mc.theWorld != null);

        if (player == null) {
            if (zooming) stopZoom(gs);
            HIDDEN.clear();
            sprintForced = false;
            return;
        }

        if (Settings.hurtCamOff) {
            player.hurtTime = 0; // sem a tremida da câmera ao levar dano
        }

        updateSprint(mc, gs, player);
        updateZoom(mc, gs);

        if (++tickCount % 3 == 0) {
            updateCulling(mc, player);
        }
    }

    private void trackFps() {
        fpsRing[fpsIdx++ % fpsRing.length] = Minecraft.getDebugFPS();
        if (fpsIdx % 20 == 0) {
            int min = Integer.MAX_VALUE;
            for (int v : fpsRing) {
                if (v > 0 && v < min) min = v;
            }
            minFps = min == Integer.MAX_VALUE ? 0 : min;
        }
    }

    // ---------------------------------------------------------------- sprint

    private void updateSprint(Minecraft mc, GameSettings gs, EntityPlayerSP player) {
        boolean want = Settings.toggleSprint && mc.currentScreen == null
                && gs.keyBindForward.isKeyDown() && !player.isSneaking();
        int code = gs.keyBindSprint.getKeyCode();
        if (want) {
            KeyBinding.setKeyBindState(code, true);
            sprintForced = true;
        } else if (sprintForced) {
            KeyBinding.setKeyBindState(code, false);
            sprintForced = false;
        }
    }

    // ---------------------------------------------------------------- zoom

    private void updateZoom(Minecraft mc, GameSettings gs) {
        boolean want;
        if (Settings.zoomToggle) {
            if (KEY_ZOOM.isPressed()) zoomHeld = !zoomHeld;
            want = Settings.zoomEnabled && zoomHeld && mc.currentScreen == null;
        } else {
            zoomHeld = false;
            want = Settings.zoomEnabled && mc.currentScreen == null && KEY_ZOOM.isKeyDown();
        }
        if (want && !zooming) {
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
    }

    // ---------------------------------------------------------------- fullbright

    private void updateFullbright(GameSettings gs) {
        if (Settings.fullbright) {
            if (!fullbrightApplied) {
                savedGamma = gs.gammaSetting;
                fullbrightApplied = true;
            }
            if (gs.gammaSetting != 100f) gs.gammaSetting = 100f;
        } else if (fullbrightApplied) {
            gs.gammaSetting = savedGamma >= 0f ? savedGamma : 1f;
            fullbrightApplied = false;
        }
    }

    // ---------------------------------------------------------------- Monster Performance Engine

    /** Aplica os ajustes ao entrar num mundo (e de novo quando você muda algo nas configurações). */
    private void updateEngine(GameSettings gs, boolean inWorld) {
        if (!inWorld || !Settings.applyPerf) return;
        if (Settings.performanceMode) {
            gs.particleSetting = Settings.particleLevel;
            if (Settings.fastGraphics) {
                gs.fancyGraphics = false;
                gs.ambientOcclusion = 0;
            }
            if (Settings.noShadows) gs.entityShadows = false;
            if (Settings.noBobbing) gs.viewBobbing = false;
        }
        if (Settings.maxFps > 0) gs.limitFramerate = Settings.maxFps;
        if (Settings.renderDist > 0) gs.renderDistanceChunks = Settings.renderDist;
        Settings.applyPerf = false;
    }

    // ---------------------------------------------------------------- Entity Culling

    /** Marca como ocultas as entidades muito longe ou atrás de blocos (a 12+ blocos de você). */
    private void updateCulling(Minecraft mc, EntityPlayerSP player) {
        HIDDEN.clear();
        if (!Settings.entityCulling || mc.theWorld == null) return;
        double maxSq = (double) Settings.cullDist * Settings.cullDist;
        for (Object o : mc.theWorld.loadedEntityList) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase e = (EntityLivingBase) o;
            if (e == player || e == mc.getRenderViewEntity() || e == player.ridingEntity) continue;
            double d = player.getDistanceSqToEntity(e);
            if (d > maxSq) {
                HIDDEN.add(e.getEntityId());
            } else if (d > 144.0 && !player.canEntityBeSeen(e)) {
                HIDDEN.add(e.getEntityId());
            }
        }
    }

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        if (Settings.entityCulling && !HIDDEN.isEmpty() && HIDDEN.contains(event.entity.getEntityId())) {
            event.setCanceled(true);
        }
    }
}
