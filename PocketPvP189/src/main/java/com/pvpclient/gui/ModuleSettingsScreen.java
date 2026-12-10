package com.pvpclient.gui;

import com.monsterclient.ui.RenderUtils;
import com.monsterclient.ui.ClickGuiScreen;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Lightweight per-module appearance settings; no shaders or external rendering APIs. */
public class ModuleSettingsScreen extends GuiScreen {
    private static final Map<String, Integer> COLORS = new HashMap<String, Integer>();
    private static final Map<String, Boolean> CHROMA = new HashMap<String, Boolean>();
    private static final Map<String, Boolean> BACKGROUND = new HashMap<String, Boolean>();
    private static final Map<String, Float> SCALE = new HashMap<String, Float>();
    private final String module;

    public ModuleSettingsScreen(String module) { this.module = module; }
    private int color() { Integer v = COLORS.get(module); return v == null ? 0xFF9D00FF : v; }
    private boolean chroma() { return Boolean.TRUE.equals(CHROMA.get(module)); }
    private boolean background() { return !Boolean.FALSE.equals(BACKGROUND.get(module)); }
    private float scale() { Float v = SCALE.get(module); return v == null ? 1.0F : v; }

    @Override public void initGui() {
        buttonList.clear();
        int cx = width / 2, y = height / 2 - 48;
        buttonList.add(new GuiButton(1, cx - 105, y, 210, 20, "Cor do texto: " + colorName()));
        buttonList.add(new GuiButton(2, cx - 105, y + 24, 210, 20, "Modo Chroma/RGB: " + (chroma() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(3, cx - 105, y + 48, 210, 20, "Fundo: " + (background() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(4, cx - 105, y + 72, 102, 20, "Escala -"));
        buttonList.add(new GuiButton(5, cx + 3, y + 72, 102, 20, "Escala +"));
        buttonList.add(new GuiButton(6, cx - 105, y + 100, 210, 20, "Voltar"));
    }
    private String colorName() { return color() == 0xFFFFFFFF ? "Branco" : color() == 0xFF9D00FF ? "Roxo" : "Ciano"; }

    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 1) COLORS.put(module, color() == 0xFF9D00FF ? 0xFFFFFFFF : color() == 0xFFFFFFFF ? 0xFF55FFFF : 0xFF9D00FF);
        if (b.id == 2) CHROMA.put(module, !chroma());
        if (b.id == 3) BACKGROUND.put(module, !background());
        if (b.id == 4) SCALE.put(module, Math.max(0.5F, scale() - 0.1F));
        if (b.id == 5) SCALE.put(module, Math.min(2.0F, scale() + 0.1F));
        if (b.id == 6) { mc.displayGuiScreen(new ClickGuiScreen()); return; }
        initGui();
    }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        int x = width / 2 - 120, y = height / 2 - 82;
        RenderUtils.panel(x, y, 240, 178);
        drawCenteredString(fontRendererObj, "CONFIGURAR MODULO", width / 2, y + 10, 0xFFB85CFF);
        drawCenteredString(fontRendererObj, module, width / 2, y + 25, 0xFFFFFFFF);
        drawCenteredString(fontRendererObj, "Escala: " + String.format(java.util.Locale.US, "%.1fx", scale()), width / 2, y + 155, 0xFFB8A9C6);
        super.drawScreen(mx, my, partial);
    }
    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) mc.displayGuiScreen(new ClickGuiScreen()); else super.keyTyped(c, key);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
