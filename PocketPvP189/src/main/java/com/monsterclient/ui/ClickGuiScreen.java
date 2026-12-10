package com.monsterclient.ui;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.gui.HudEditor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends GuiScreen {
    private static final String[] TABS = {"TODOS", "HUD", "PVP", "OTIMIZAÇÃO"};
    private final List<String> modules = new ArrayList<String>();
    private String selected;
    private String category = "TODOS";
    private GuiTextField search;
    private int px, py, pw, ph, scroll;
    private int contentTop, contentBottom, cardWidth, cardHeight = 27;
    private boolean draggingScroll;
    private int dragStartY, dragStartScroll;

    @Override public void initGui() {
        modules.clear();
        modules.addAll(ClientConfig.enabled.keySet());
        pw = Math.min(470, Math.max(270, width - 12));
        ph = Math.min(330, Math.max(220, height - 12));
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        contentTop = py + 82;
        contentBottom = py + ph - 43;
        cardWidth = (pw - 38) / 2;
        search = new GuiTextField(990, fontRendererObj, px + pw - 145, py + 12, 132, 18);
        search.setMaxStringLength(32);
        search.setEnableBackgroundDrawing(true);
        search.setFocused(false);
        buttonList.clear();
        buttonList.add(new NeonButton(900, px + 12, py + ph - 31, 112, 21, "Editar HUD"));
        buttonList.add(new NeonButton(901, px + pw - 92, py + ph - 31, 80, 21, "Fechar"));
        clampScroll();
    }

    private String moduleCategory(String n) {
        String s = n.toLowerCase(Locale.ROOT);
        if (s.contains("boost") || s.contains("part") || s.contains("nuvem") || s.contains("sombra") || s.contains("otim") || s.contains("culling") || s.contains("ram")) return "OTIMIZAÇÃO";
        if (s.equals("fps") || s.equals("ping") || s.equals("cps") || s.equals("keys") || s.equals("coords") ||
                s.equals("biome") || s.equals("direction") || s.equals("armor") || s.equals("potions") || s.equals("scoreboard")) return "HUD";
        return "PVP";
    }

    private List<String> visibleModules() {
        List<String> result = new ArrayList<String>();
        String q = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        for (String n : modules) {
            if (!"TODOS".equals(category) && !moduleCategory(n).equals(category)) continue;
            if (!n.toLowerCase(Locale.ROOT).contains(q)) continue;
            result.add(n);
        }
        return result;
    }

    private void clampScroll() {
        int rows = (visibleModules().size() + 1) / 2;
        int max = Math.max(0, rows * (cardHeight + 5) - Math.max(0, contentBottom - contentTop));
        scroll = Math.max(0, Math.min(scroll, max));
    }

    private void drawCard(String n, int x, int y, int mx, int my) {
        boolean active = ClientConfig.isEnabled(n);
        boolean hover = mx >= x && mx <= x + cardWidth && my >= y && my <= y + 23;
        int fill = active ? 0x339D00FF : (hover ? 0xCC1B1B25 : 0xCC111118);
        int edge = active ? 0xFF9D00FF : 0xFF2D2D3A;
        RenderUtils.roundedRect(x, y, cardWidth, 23, 4, fill);
        RenderUtils.border(x, y, cardWidth, 23, 1, edge);
        fontRendererObj.drawString(n, x + 9, y + 8, active ? 0xFFF1D9FF : 0xFFB9B5C2);
        // Status pill: always visible, with a strong ON/OFF contrast.
        int sx = x + cardWidth - 43, sy = y + 6;
        RenderUtils.roundedRect(sx, sy, 25, 11, 6, 0xFF171720);
        RenderUtils.border(sx, sy, 25, 11, 1, active ? 0xFF9D00FF : 0xFF454553);
        // Inner neon indicator is filled only while the module is enabled.
        if (active) RenderUtils.roundedRect(sx + 3, sy + 3, 19, 5, 2, 0xFF9D00FF);
        else RenderUtils.roundedRect(sx + 3, sy + 3, 19, 5, 2, 0xFF2A2A35);
        fontRendererObj.drawString("⚙", x + cardWidth - 14, y + 7, 0xFFB99ACB);
    }

    @Override public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        RenderUtils.panel(px, py, pw, ph);
        drawString(fontRendererObj, "MONSTER CLIENT", px + 13, py + 12, 0xFFB85CFF);
        drawString(fontRendererObj, "MODULOS", px + 13, py + 34, 0xFFB8A9C6);
        search.drawTextBox();
        if (search.getText().isEmpty() && !search.isFocused()) {
            fontRendererObj.drawString("Pesquisar...", px + pw - 139, py + 18, 0xFF777788);
        }

        int tabX = px + 12;
        for (String tab : TABS) {
            int w = tab.equals("OTIMIZAÇÃO") ? 88 : 58;
            boolean active = tab.equals(category);
            RenderUtils.roundedRect(tabX, py + 54, w, 20, 4, active ? 0x553F155C : 0x99161620);
            RenderUtils.border(tabX, py + 54, w, 20, 1, active ? RenderUtils.PURPLE : 0xFF2D2D3A);
            drawCenteredString(fontRendererObj, tab, tabX + w / 2, py + 60, active ? 0xFFFFFFFF : 0xFFAAA4B5);
            tabX += w + 5;
        }

        List<String> shown = visibleModules();
        int firstY = contentTop - scroll;
        for (int i = 0; i < shown.size(); i++) {
            int col = i % 2, row = i / 2;
            int x = px + 12 + col * (cardWidth + 8);
            int y = firstY + row * (cardHeight + 5);
            if (y + 23 >= contentTop && y <= contentBottom) drawCard(shown.get(i), x, y, mx, my);
        }

        if (selected != null) {
            int x = px + pw - 142, y = py + ph - 125;
            RenderUtils.roundedRect(x, y, 130, 74, 4, 0xEE17131F);
            RenderUtils.border(x, y, 130, 74, 1, RenderUtils.PURPLE);
            drawString(fontRendererObj, selected, x + 8, y + 8, 0xFFCB83FF);
            drawString(fontRendererObj, "X " + value(ClientConfig.hudX.get(selected)), x + 8, y + 27, 0xFFFFFFFF);
            drawString(fontRendererObj, "Y " + value(ClientConfig.hudY.get(selected)), x + 8, y + 46, 0xFFFFFFFF);
            drawString(fontRendererObj, "Use +/- no painel HUD", x + 8, y + 59, 0xFFB8A9C6);
        }
        super.drawScreen(mx, my, pt);
    }

    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 900) mc.displayGuiScreen(new HudEditor());
        else if (b.id == 901) mc.displayGuiScreen(null);
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        search.mouseClicked(mx, my, button);
        if (mx >= px + pw - 145 && mx <= px + pw - 13 && my >= py + 12 && my <= py + 30) return;
        if (my >= py + 54 && my <= py + 74) {
            int tx = px + 12;
            for (String tab : TABS) {
                int w = tab.equals("OTIMIZAÇÃO") ? 88 : 58;
                if (mx >= tx && mx <= tx + w) { category = tab; scroll = 0; selected = null; return; }
                tx += w + 5;
            }
        }
        if (button == 0 && my >= contentTop && my <= contentBottom) {
            List<String> shown = visibleModules();
            for (int i = 0; i < shown.size(); i++) {
                int x = px + 12 + (i % 2) * (cardWidth + 8);
                int y = contentTop - scroll + (i / 2) * (cardHeight + 5);
                if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + 23) {
                    if (mx >= x + cardWidth - 20) {
                        mc.displayGuiScreen(new com.pvpclient.gui.ModuleSettingsScreen(shown.get(i)));
                    } else {
                        ClientConfig.toggle(shown.get(i));
                    }
                    return;
                }
            }
            draggingScroll = true; dragStartY = my; dragStartScroll = scroll; return;
        }
        if (button == 1 && my >= contentTop && my <= contentBottom) {
            List<String> shown = visibleModules();
            for (int i = 0; i < shown.size(); i++) {
                int x = px + 12 + (i % 2) * (cardWidth + 8);
                int y = contentTop - scroll + (i / 2) * (cardHeight + 5);
                if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + 23) { mc.displayGuiScreen(new com.pvpclient.gui.ModuleSettingsScreen(shown.get(i))); return; }
            }
        }
        super.mouseClicked(mx, my, button);
    }

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (draggingScroll) { scroll = Math.max(0, dragStartScroll + dragStartY - my); clampScroll(); }
        else super.mouseClickMove(mx, my, button, elapsed);
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        draggingScroll = false;
        super.mouseReleased(mx, my, state);
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) { scroll += wheel > 0 ? -36 : 36; clampScroll(); }
    }

    @Override protected void keyTyped(char c, int k) throws IOException {
        if (k == 1 || k == 54) mc.displayGuiScreen(null);
        else { search.textboxKeyTyped(c, k); clampScroll(); }
    }
    private int value(Integer v) { return v == null ? 5 : v; }
    @Override public boolean doesGuiPauseGame() { return false; }
}
