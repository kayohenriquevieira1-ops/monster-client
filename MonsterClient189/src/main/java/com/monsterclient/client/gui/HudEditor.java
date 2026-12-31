package com.monsterclient.client.gui;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.hud.Keystrokes;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Drag boxes with the real size of each HUD element. Has its own exit button for phones. */
public class HudEditor extends GuiScreen {
    private static final String[] NAMES = {"FPS", "Ping", "CPS", "Keys", "Coords", "Biome",
            "Direction", "Armor", "Potions", "Scoreboard", "Combo Counter", "Reach Display"};
    private String selected;
    private int offsetX, offsetY;

    /** {x, y, width, height} of the element on screen, plus how far the box starts from its anchor. */
    private int[] box(String name) {
        int x = ClientConfig.hudX.containsKey(name) ? ClientConfig.hudX.get(name) : 5;
        int y = ClientConfig.hudY.containsKey(name) ? ClientConfig.hudY.get(name) : 20;
        int pad = 3, w, h = 12;
        if ("Keys".equals(name)) {
            w = Math.round(Keystrokes.WIDTH * Keystrokes.scale());
            h = Math.round(Keystrokes.height() * Keystrokes.scale());
            pad = 0;
        } else if ("CPS".equals(name)) {
            int mode = ClientConfig.getSetting("CPS", "Escala", 1);
            float scale = mode == 0 ? 0.85F : (mode == 2 ? 1.2F : 1.0F);
            w = Math.round((fontRendererObj.getStringWidth("CPS L: 00  R: 00") + 7) * scale);
            h = Math.round(12 * scale);
        } else if ("Armor".equals(name)) { w = 184; h = 16; pad = 0; }
        else if ("Potions".equals(name)) { w = 110; h = 24; pad = 0; }
        else if ("Scoreboard".equals(name)) {
            w = 90; h = 80; pad = 0;
            if (x < 0) x = width - w - 5;
        } else {
            String sample = "Coords".equals(name) ? "XYZ: 000.0 00.0 000.0"
                    : "Direction".equals(name) ? "Facing: NORTH" : "Biome".equals(name) ? "Biome: Plains"
                    : name + ": 000";
            w = fontRendererObj.getStringWidth(sample) + 7;
        }
        return new int[]{x - pad, y - (pad > 0 ? 2 : 0), w, h, pad};
    }

    private List<String> shown() {
        List<String> result = new ArrayList<String>();
        for (String name : NAMES) if (ClientConfig.isEnabled(name)) result.add(name);
        return result;
    }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawRect(0, 0, width, height, 0x88090710);
        for (String name : shown()) {
            int[] b = box(name);
            boolean active = name.equals(selected);
            RenderUtils.roundedRect(b[0], b[1], b[2], b[3], 3, active ? 0xCC7E22CE : 0x90101016);
            RenderUtils.border(b[0], b[1], b[2], b[3], 1, active ? 0xFFD8B4FE : 0x99A855F7);
            fontRendererObj.drawStringWithShadow(fontRendererObj.trimStringToWidth(name, b[2] - 4),
                    b[0] + 3, b[1] + (b[3] - 8) / 2, 0xFFFFFF);
        }
        String help = shown().isEmpty() ? "Ative um módulo de HUD primeiro" : "Arraste os itens do HUD";
        drawCenteredString(fontRendererObj, help, width / 2, height / 2 - 16, 0xFFE9D5FF);
        RenderUtils.roundedRect(width / 2 - 60, height / 2, 120, 24, 7, 0xFF7E22CE);
        drawCenteredString(fontRendererObj, "Salvar e voltar", width / 2, height / 2 + 8, 0xFFFFFFFF);
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        List<String> names = shown();
        for (int i = names.size() - 1; i >= 0; i--) {
            int[] b = box(names.get(i));
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                selected = names.get(i);
                offsetX = mx - b[0];
                offsetY = my - b[1];
                return;
            }
        }
        selected = null;
        if (mx >= width / 2 - 60 && mx < width / 2 + 60 && my >= height / 2 && my < height / 2 + 24) {
            ClientConfig.save();
            mc.displayGuiScreen(new ClickGuiScreen());
        }
    }

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (selected == null) return;
        int[] b = box(selected);
        int x = Math.max(0, Math.min(width - b[2], mx - offsetX));
        int y = Math.max(0, Math.min(height - b[3], my - offsetY));
        ClientConfig.hudX.put(selected, x + b[4]);
        ClientConfig.hudY.put(selected, y + (b[4] > 0 ? 2 : 0));
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        selected = null;
        ClientConfig.save();
    }

    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) { ClientConfig.save(); mc.displayGuiScreen(null); }
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
