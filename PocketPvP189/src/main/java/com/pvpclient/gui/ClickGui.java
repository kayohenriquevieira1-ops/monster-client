package com.pvpclient.gui;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ClickGui extends GuiScreen {
    private final List<String> modules = Arrays.asList("FPS", "Ping", "CPS", "Keys", "Coords",
            "Biome", "Direction", "Armor", "Potions", "Scoreboard", "ToggleSprint", "ToggleSneak", "Fullbright");

    @Override public void initGui() {
        buttonList.clear();
        int colWidth = 150;
        int startX = width / 2 - 155;
        int startY = 35;
        for (int i = 0; i < modules.size(); i++) {
            final String n = modules.get(i);
            int col = i / 7;
            int row = i % 7;
            buttonList.add(new GuiButton(i, startX + col * 160, startY + row * 23, colWidth, 20, label(n)));
        }
        buttonList.add(new GuiButton(100, width / 2 - 75, height - 48, 150, 20, "HUD Editor"));
        buttonList.add(new GuiButton(101, width / 2 - 75, height - 25, 150, 20, "Fechar"));
    }
    private String label(String n) { return n + ": " + (ClientConfig.isEnabled(n) ? "ON" : "OFF"); }
    @Override protected void actionPerformed(GuiButton b) {
        if (b.id >= 0 && b.id < modules.size()) {
            String n = modules.get(b.id); ClientConfig.toggle(n); b.displayString = label(n);
        } else if (b.id == 100) mc.displayGuiScreen(new HudEditor());
        else if (b.id == 101) mc.displayGuiScreen(null);
    }
    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, com.pvpclient.Brand.TITLE + " 1.8.9  |  Right Shift", width / 2, 12, 0xAA55FF);
        super.drawScreen(x, y, partial);
    }
    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) mc.displayGuiScreen(null); else super.keyTyped(c, key);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}