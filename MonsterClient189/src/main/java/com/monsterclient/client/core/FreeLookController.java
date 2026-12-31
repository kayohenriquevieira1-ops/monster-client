package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Camera-only freelook state for Forge 1.8.9. */
public final class FreeLookController {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static int previousPerspective;
    private static boolean perspectiveCaptured;
    private static Entity trackedPlayer;

    private FreeLookController() {}

    public static boolean isActive() { return active; }

    public static void setActive(Minecraft mc, boolean shouldBeActive) {
        if (mc == null || mc.gameSettings == null) {
            active = false;
            perspectiveCaptured = false;
            trackedPlayer = null;
            return;
        }
        if (!shouldBeActive || mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            disable(mc);
            return;
        }

        // Re-capture cleanly after respawn/world changes, preventing a stuck camera.
        if (active && trackedPlayer != mc.thePlayer) disable(mc);
        if (!active) {
            trackedPlayer = mc.thePlayer;
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
            previousPerspective = mc.gameSettings.thirdPersonView;
            perspectiveCaptured = true;
            active = true;
        }
        mc.gameSettings.thirdPersonView = 1;
    }

    /** Receives raw mouse deltas from Entity.setAngles; vanilla's 0.15 sensitivity is applied once. */
    public static void applyMouseDelta(float yaw, float pitch) {
        if (!active) return;
        cameraYaw += yaw * 0.15F;
        cameraPitch -= pitch * 0.15F;
        cameraPitch = Math.max(-90.0F, Math.min(90.0F, cameraPitch));
    }

    public static float cameraYaw(Entity entity, float vanillaYaw) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraYaw : vanillaYaw;
    }

    public static float cameraPitch(Entity entity, float vanillaPitch) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraPitch : vanillaPitch;
    }

    public static void onTick(Minecraft mc) {
        if (!active) return;
        if (mc == null || mc.gameSettings == null || mc.thePlayer == null || mc.theWorld == null
                || mc.currentScreen != null || mc.thePlayer != trackedPlayer) {
            disable(mc);
            return;
        }
        mc.gameSettings.thirdPersonView = 1;
    }

    public static void disable(Minecraft mc) {
        if (mc != null && mc.gameSettings != null && perspectiveCaptured) {
            mc.gameSettings.thirdPersonView = previousPerspective;
        }
        active = false;
        perspectiveCaptured = false;
        trackedPlayer = null;
    }
}