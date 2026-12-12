package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Camera-only Freelook for Minecraft 1.8.9.
 * Entity.setAngles is intercepted by MixinEntityFreelook; orientCamera reads
 * these camera angles through MixinEntityRendererFreelook. No CameraSetup
 * event is used, preventing a second rotation pass.
 */
public final class FreeLookController {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static int previousPerspective;

    private FreeLookController() {}

    public static boolean isActive() {
        return active;
    }

    public static void setActive(Minecraft mc, boolean shouldBeActive) {
        if (mc == null || mc.gameSettings == null || mc.thePlayer == null || mc.theWorld == null) {
            disable(mc);
            return;
        }

        if (shouldBeActive && !active) {
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
            previousPerspective = mc.gameSettings.thirdPersonView;
            active = true;
        }

        if (active && shouldBeActive) {
            mc.gameSettings.thirdPersonView = 1;
        } else if (active) {
            disable(mc);
        }
    }

    /** Called only from Entity.setAngles for the local player while active. */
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

    public static void disable(Minecraft mc) {
        if (!active) return;
        if (mc != null && mc.gameSettings != null) {
            mc.gameSettings.thirdPersonView = previousPerspective;
        }
        active = false;
    }
}
