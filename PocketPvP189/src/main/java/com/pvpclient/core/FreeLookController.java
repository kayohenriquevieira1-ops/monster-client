package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.EntityViewRenderEvent;

/** Camera-only freelook. Player rotation is left untouched while the camera is moved. */
public final class FreeLookController {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static int previousPerspective = 0;

    private FreeLookController() {}

    public static boolean isActive() {
        return active;
    }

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

    public static void toggle(Minecraft mc) {
        setActive(mc, !active);
    }

    /**
     * Deve ser chamado a partir de Entity.setAngles(yaw, pitch) via Mixin.
     * Mantém a mesma matemática vanilla do Minecraft 1.8.9.
     */
    public static void applyMouseDelta(float yaw, float pitch) {
        if (!active) return;
        cameraYaw = (float) ((double) cameraYaw + (double) yaw * 0.15D);
        cameraPitch = (float) ((double) cameraPitch - (double) pitch * 0.15D);
        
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

    /**
     * Use apenas se NÃO estiver usando Mixin em EntityRenderer.orientCamera.
     * Se usar Mixin no orientCamera, remova este método para evitar rotação dupla.
     */
    public static void applyCamera(EntityViewRenderEvent.CameraSetup event) {
        if (!active) return;
        event.yaw = cameraYaw + 180.0F;
        event.pitch = cameraPitch;
    }

    /** Chamar no ClientTickEvent para garantir segurança de estado */
    public static void onTick(Minecraft mc) {
        if (!active) return;
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) {
            disable(mc);
            return;
        }
        // Impede que o F5 quebre a perspectiva durante o Freelook
        if (mc.gameSettings.thirdPersonView != 1) {
            mc.gameSettings.thirdPersonView = 1;
        }
    }

    public static void disable(Minecraft mc) {
        if (!active) return;
        if (mc != null && mc.gameSettings != null) {
            mc.gameSettings.thirdPersonView = previousPerspective;
        }
        active = false;
    }
}
