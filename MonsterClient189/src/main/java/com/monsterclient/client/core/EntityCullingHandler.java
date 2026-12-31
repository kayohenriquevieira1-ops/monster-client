package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Optional experimental distance culling.
 * It is intentionally independent from FPS Boost so normal optimization
 * never makes distant living entities disappear from view.
 */
public final class EntityCullingHandler {
    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        if (!ClientConfig.isEnabled("Entity Culling")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entity == null || event.entity instanceof EntityPlayer
                // armor stands e nomes sao hologramas de servidor; chefes precisam aparecer
                || event.entity instanceof EntityArmorStand || event.entity instanceof IBossDisplayData
                || event.entity.hasCustomName()) return;
        int mode = ClientConfig.getSetting("Entity Culling", "Distancia", 1);
        double max = mode == 0 ? 32.0D : (mode == 2 ? 64.0D : 48.0D);
        if (mc.thePlayer.getDistanceSqToEntity(event.entity) > max * max) {
            event.setCanceled(true);
        }
    }
}