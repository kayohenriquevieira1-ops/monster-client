package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Camera-only freelook for Minecraft 1.8.9.
 * MixinEntityFreelook captures Entity.setAngles; the renderer mixin reads
 * these independent angles for orientCamera. Do not also apply CameraSetup.
 */
public final class FreeLookController {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static int previousPerspective;
    private static boolean perspectiveCaptured;

    private FreeLookController() {}

    public static boolean isActive() {
        return active;
    }

    public static void setActive(Minecraft mc, boolean shouldBeActive) {
        if (mc == null || mc.gameSettings == null) {
            active = false;
            perspectiveCaptured = false;
            return;
        }

        if (!shouldBeActive || mc.thePlayer == null || mc.theWorld == null) {
            disable(mc);
            return;
        }

        if (!active) {
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
            previousPerspective = mc.gameSettings.thirdPersonView;
            perspectiveCaptured = true;
            active = true;
        }

        // Keep the camera in third person while freelook is held.
        mc.gameSettings.thirdPersonView = 1;
    }

    public static void toggle(Minecraft mc) {
        setActive(mc, !active);
    }

    /** Called by MixinEntityFreelook when vanilla invokes Entity.setAngles. */
    public static void applyMouseDelta(float yaw, float pitch) {
        if (!active) return;
        cameraYaw += yaw * 0.15F;
        cameraPitch -= pitch * 0.15F;
        if (cameraPitch > 90.0F) cameraPitch = 90.0F;
        if (cameraPitch < -90.0F) cameraPitch = -90.0F;
    }

    public static float cameraYaw(Entity entity, float vanillaYaw) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraYaw : vanillaYaw;
    }

    public static float cameraPitch(Entity entity, float vanillaPitch) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraPitch : vanillaPitch;
    }

    /** Called every client tick to prevent F5 from changing the freelook perspective. */
    public static void onTick(Minecraft mc) {
        if (!active) return;
        if (mc == null || mc.gameSettings == null || mc.thePlayer == null || mc.theWorld == null) {
            disable(mc);
            return;
        }
        mc.gameSettings.thirdPersonView = 1;
    }

    public static void disable(Minecraft mc) {
        if (!active && !perspectiveCaptured) return;
        if (mc != null && mc.gameSettings != null && perspectiveCaptured) {
            mc.gameSettings.thirdPersonView = previousPerspective;
        }
        active = false;
        perspectiveCaptured = false;
    }
}
