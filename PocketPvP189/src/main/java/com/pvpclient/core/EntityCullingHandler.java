package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Optional experimental distance culling.
 * It is intentionally independent from FPS Boost so normal optimization
 * never makes distant living entities disappear from view.
 */
public final class EntityCullingHandler {
    private static final double MAX_DISTANCE_SQ = 32.0D * 32.0D;

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        if (!ClientConfig.isEnabled("Entity Culling")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entity == null || event.entity instanceof EntityPlayer) return;
        if (mc.thePlayer.getDistanceSqToEntity(event.entity) > MAX_DISTANCE_SQ) {
            event.setCanceled(true);
        }
    }
}