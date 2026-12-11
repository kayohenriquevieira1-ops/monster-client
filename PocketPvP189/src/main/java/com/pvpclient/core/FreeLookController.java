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

    public static void toggle(Minecraft mc) {
        if (mc == null || mc.thePlayer == null) return;
        if (active) {
            disable(mc);
            return;
        }
        cameraYaw = mc.thePlayer.rotationYaw;
        cameraPitch = mc.thePlayer.rotationPitch;
        previousPerspective = mc.gameSettings.thirdPersonView;
        mc.gameSettings.thirdPersonView = 1;
        active = true;
    }

    public static void applyMouseDelta(float yaw, float pitch) {
        if (!active) return;
        cameraYaw += yaw * 0.15F;
        cameraPitch -= pitch * 0.15F;
        if (cameraPitch > 90.0F) cameraPitch = 90.0F;
        if (cameraPitch < -90.0F) cameraPitch = -90.0F;
    }

    public static void applyCamera(EntityViewRenderEvent.CameraSetup event) {
        if (!active) return;
        event.yaw = cameraYaw;
        event.pitch = cameraPitch;
    }

    public static void disable(Minecraft mc) {
        if (!active) return;
        if (mc != null && mc.gameSettings != null) mc.gameSettings.thirdPersonView = previousPerspective;
        active = false;
    }
}
