package com.pvpclient.hud;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

public class HudRenderer {
    private final Deque<Long> clicks = new ArrayDeque<Long>();
    private long lastSample;

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSample >= 45) {
            if (Mouse.isButtonDown(0)) clicks.addLast(now);
            lastSample = now;
        }
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();

        FontRenderer f = mc.fontRendererObj;
        int y = 5;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        if (ClientConfig.isEnabled("FPS")) y = draw(f, "FPS", "FPS: " + Minecraft.getDebugFPS(), y);
        if (ClientConfig.isEnabled("Ping")) {
            int ping = -1;
            if (mc.getNetHandler() != null && mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null)
                ping = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).getResponseTime();
            y = draw(f, "Ping", "Ping: " + (ping < 0 ? "--" : ping + "ms"), y);
        }
        if (ClientConfig.isEnabled("CPS")) y = draw(f, "CPS", "CPS: " + clicks.size(), y);
        if (ClientConfig.isEnabled("Coords"))
            y = draw(f, "Coords", String.format(Locale.US, "XYZ: %.1f %.1f %.1f", mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), y);
        if (ClientConfig.isEnabled("Keys")) {
            String keys = (mc.gameSettings.keyBindForward.isKeyDown() ? "[W]" : " W ") +
                (mc.gameSettings.keyBindLeft.isKeyDown() ? "[A]" : " A ") +
                (mc.gameSettings.keyBindBack.isKeyDown() ? "[S]" : " S ") +
                (mc.gameSettings.keyBindRight.isKeyDown() ? "[D]" : " D ");
            draw(f, "Keys", keys, y);
        }
        GlStateManager.popMatrix();
    }

    private int draw(FontRenderer f, String key, String value, int fallbackY) {
        int x = hudX(key, 5);
        int y = hudY(key, fallbackY);
        f.drawStringWithShadow(value, x, y, 0xFFFFFF);
        return fallbackY + 12;
    }
    private int hudX(String k, int d) { return ClientConfig.hudX.containsKey(k) ? ClientConfig.hudX.get(k) : d; }
    private int hudY(String k, int d) { return ClientConfig.hudY.containsKey(k) ? ClientConfig.hudY.get(k) : d; }
}
