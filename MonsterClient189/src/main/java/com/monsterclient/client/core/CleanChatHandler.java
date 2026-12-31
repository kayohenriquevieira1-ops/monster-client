package com.monsterclient.client.core;

import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Removes only immediate duplicate chat lines; normal chat and action-bar messages remain untouched. */
public final class CleanChatHandler {
    private String lastMessage = "";
    private long lastMessageAt;

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!ClientConfig.isEnabled("Clean Chat")) {
            lastMessage = "";
            lastMessageAt = 0L;
            return;
        }
        if (event == null || event.message == null || event.type == 2) return;
        String current = event.message.getUnformattedText();
        if (current == null || current.trim().isEmpty()) return;
        long now = System.currentTimeMillis();
        if (current.equals(lastMessage) && now - lastMessageAt <= 1500L) {
            event.setCanceled(true);
            return;
        }
        lastMessage = current;
        lastMessageAt = now;
    }
}
