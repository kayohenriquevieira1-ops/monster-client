package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Client-side visibility/performance filtering for living non-player entities.
 * This does not cull dropped item entities because those use RenderItem,
 * not RenderLivingEvent.
 */
public final class EntityCullingHandler {
    private static final double MAX_DISTANCE = 32.0D;

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        if (!ClientConfig.isEnabled("Entity Culling")) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || event.entity == null) return;

        // Keep player models visible; this module targets mobs and armor stands.
        if (event.entity instanceof EntityPlayer) return;

        if (mc.thePlayer.getDistanceSqToEntity(event.entity) > MAX_DISTANCE * MAX_DISTANCE
                || !mc.thePlayer.canEntityBeSeen(event.entity)) {
            event.setCanceled(true);
        }
    }
}
