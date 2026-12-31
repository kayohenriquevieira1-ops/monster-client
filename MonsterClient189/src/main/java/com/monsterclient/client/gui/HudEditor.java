package com.monsterclient.client.gui;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class HudEditor extends GuiScreen {
    private final List<String> names = Arrays.asList("FPS", "Ping", "CPS", "Keys", "Coords", "Biome",
            "Direction", "Armor", "Potions", "Scoreboard", "Combo Counter", "Reach Display");
    private String selected;
    private int offsetX, offsetY;
    private boolean dragging;

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        com.monsterclient.ui.RenderUtils.rect(0, 0, width, height, 0x88090710);
        com.monsterclient.ui.RenderUtils.panel(Math.max(4, width / 2 - 170), 4, Math.min(340, width - 8), 24);
        drawCenteredString(fontRendererObj, com.monsterclient.client.Brand.TITLE + "  |  HUD EDITOR - arraste os itens; ESC para sair", width / 2, 12, 0xFFB85CFF);
        for (String n : names) {
            int x = editorX(n);
            int y = ClientConfig.hudY.containsKey(n) ? ClientConfig.hudY.get(n) : 20;
            String s = n + (ClientConfig.isEnabled(n) ? " [ON]" : " [OFF]");
            com.monsterclient.ui.RenderUtils.roundedRect(x - 3, y - 2, fontRendererObj.getStringWidth(s) + 7, 13, 3,
                n.equals(selected) ? 0xDD29143A : 0xAA101016);
            com.monsterclient.ui.RenderUtils.border(x - 3, y - 2, fontRendererObj.getStringWidth(s) + 7, 13, 1,
                n.equals(selected) ? com.monsterclient.ui.RenderUtils.PURPLE : 0x885D376F);
            fontRendererObj.drawStringWithShadow(s, x, y, ClientConfig.isEnabled(n) ? 0xFFFFFF : 0x777777);
        }
        super.drawScreen(mx, my, partial);
    }
    private int editorX(String module) {
        int x = ClientConfig.hudX.containsKey(module) ? ClientConfig.hudX.get(module) : 5;
        if ("Scoreboard".equals(module) && x < 0) {
            String label = module + (ClientConfig.isEnabled(module) ? " [ON]" : " [OFF]");
            return Math.max(0, width - fontRendererObj.getStringWidth(label) - 5);
        }
        return x;
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        for (String n : names) {
            int x = editorX(n);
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