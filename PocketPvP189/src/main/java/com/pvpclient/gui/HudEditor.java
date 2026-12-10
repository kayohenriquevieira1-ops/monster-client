package com.pvpclient.gui;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class HudEditor extends GuiScreen {
    private final List<String> names = Arrays.asList("FPS", "Ping", "CPS", "Keys", "Coords", "Biome",
            "Direction", "Armor", "Potions", "Scoreboard");
    private String selected;
    private int offsetX, offsetY;
    private boolean dragging;

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "HUD EDITOR - arraste os itens; ESC para sair", width / 2, 8, 0xAA55FF);
        for (String n : names) {
            int x = ClientConfig.hudX.containsKey(n) ? ClientConfig.hudX.get(n) : 5;
            int y = ClientConfig.hudY.containsKey(n) ? ClientConfig.hudY.get(n) : 20;
            String s = n + (ClientConfig.isEnabled(n) ? " [ON]" : " [OFF]");
            drawRect(x - 3, y - 2, x + fontRendererObj.getStringWidth(s) + 4, y + 10,
                n.equals(selected) ? 0xAA663399 : 0x88303030);
            fontRendererObj.drawStringWithShadow(s, x, y, ClientConfig.isEnabled(n) ? 0xFFFFFF : 0x777777);
        }
        super.drawScreen(mx, my, partial);
    }
    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        for (String n : names) {
            int x = ClientConfig.hudX.containsKey(n) ? ClientConfig.hudX.get(n) : 5;
            int y = ClientConfig.hudY.containsKey(n) ? ClientConfig.hudY.get(n) : 20;
            if (mx >= x - 3 && mx <= x + 180 && my >= y - 2 && my <= y + 12) {
                selected = n; dragging = true; offsetX = mx - x; offsetY = my - y; return;
            }
        }
        super.mouseClicked(mx, my, button);
    }
    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (dragging && selected != null) {
            ClientConfig.hudX.put(selected, Math.max(0, Math.min(width - 30, mx - offsetX)));
            ClientConfig.hudY.put(selected, Math.max(0, Math.min(height - 12, my - offsetY)));
        }
    }
    @Override protected void mouseReleased(int mx, int my, int state) {
        dragging = false; ClientConfig.save(); super.mouseReleased(mx, my, state);
    }
    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) { ClientConfig.save(); mc.displayGuiScreen(null); } else super.keyTyped(c, key);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}