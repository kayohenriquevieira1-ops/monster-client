package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;

/** Camera-only freelook. Player rotation is left untouched while the camera is moved. */
public final class FreeLookController {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static int previousPerspective = 0;

    private FreeLookController() {}

    public static boolean isActive() { return active; }

    public static void setActive(Minecraft mc, boolean shouldBeActive) {
        if (mc == null || mc.thePlayer == null || mc.gameSettings == null) {
            if (!shouldBeActive) disable(mc);
            return;
        }
        if (shouldBeActive && !active) {
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
            previousPerspective = mc.gameSettings.thirdPersonView;
            mc.gameSettings.thirdPersonView = 1;
            active = true;
        } else if (!shouldBeActive && active) {
            disable(mc);
        }
    }

    /** Legacy API retained for any existing callers. */
    public static void toggle(Minecraft mc) { setActive(mc, !active); }

    public static void applyMouseDelta(float yaw, float pitch) {
        if (!active) return;
        cameraYaw += yaw * 0.15F;
        cameraPitch -= pitch * 0.15F;
        if (cameraPitch > 90.0F) cameraPitch = 90.0F;
        if (cameraPitch < -90.0F) cameraPitch = -90.0F;
    }

    public static float cameraYaw(net.minecraft.entity.Entity entity, float vanillaYaw) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraYaw : vanillaYaw;
    }

    public static float cameraPitch(net.minecraft.entity.Entity entity, float vanillaPitch) {
        Minecraft mc = Minecraft.getMinecraft();
        return active && mc != null && entity == mc.thePlayer ? cameraPitch : vanillaPitch;
    }

    public static void applyCamera(EntityViewRenderEvent.CameraSetup event) {
        if (!active) return;
        event.yaw = cameraYaw + 180.0F;
        event.pitch = cameraPitch;
    }

    public static void disable(Minecraft mc) {
        if (!active) return;
        if (mc != null && mc.gameSettings != null) mc.gameSettings.thirdPersonView = previousPerspective;
        active = false;
    }
}
