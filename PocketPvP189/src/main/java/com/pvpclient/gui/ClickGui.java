package com.pvpclient.gui;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ClickGui extends GuiScreen {
    private final List<String> modules = Arrays.asList("FPS", "Ping", "CPS", "Keys", "Coords");

    @Override public void initGui() {
        buttonList.clear();
        int y = 35;
        for (int i = 0; i < modules.size(); i++) {
            String n = modules.get(i);
            buttonList.add(new GuiButton(i, width / 2 - 85, y, 170, 20, label(n)));
            y += 23;
        }
        buttonList.add(new GuiButton(100, width / 2 - 85, y + 5, 170, 20, "HUD Editor"));
        buttonList.add(new GuiButton(101, width / 2 - 85, y + 28, 170, 20, "Fechar"));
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
        drawCenteredString(fontRendererObj, "POCKET PvP 1.8.9", width / 2, 12, 0xAA55FF);
        super.drawScreen(x, y, partial);
    }
    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) mc.displayGuiScreen(null); else super.keyTyped(c, key);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
