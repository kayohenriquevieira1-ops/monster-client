package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/** Who gets the client badge: only the local player, as there is no user server. */
public final class ClientUserManager {
    private ClientUserManager() {}

    public static boolean isActive(EntityPlayer player) {
        return player != null && player == Minecraft.getMinecraft().thePlayer;
    }

    public static boolean isActive(String username) {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer != null && mc.thePlayer.getName().equalsIgnoreCase(username);
    }
}
