package com.monsterclient.client.gui;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.ServerProfileManager;
import com.monsterclient.client.hud.Hud;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows the real HUD elements over a canvas the size of the screen. The wheel (or the - and +
 * buttons) zooms only this view; each element has its own size, saved separately.
 */
public class HudEditor extends GuiScreen {
    private static final int TOP = 20, LIST_W = 112, PANEL_W = 126, ROW = 14;
    private static final float MIN_ZOOM = 0.5F, MAX_ZOOM = 3.0F;
    private static final String SELF = "_hudeditor";

    private static final class Button {
        final int x, y, w, h;
        final String text, action;
        Button(int x, int y, int w, int h, String text, String action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.text = text; this.action = action;
        }
        boolean over(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private String selected;
    private float zoom = 1.0F, zoomTarget = 1.0F, panX, panY, anchorX, anchorY;
    private boolean panels = true, dragging, panning;
    private float grabX, grabY;
    private int lastX, lastY, listScroll;

    // With the panels open the whole screen is shrunk to fit between them, so nothing hides under them.
    private float fit() {
        return panels ? Math.min((width - LIST_W - PANEL_W - 4) / (float) width, (height - TOP) / (float) height) : 1.0F;
    }
    private float baseX() { return panels ? LIST_W + 1 : 0; }
    private float baseY() { return panels ? TOP + (height - TOP - height * fit()) / 2 : 0; }
    private float viewScale() { return zoom * fit(); }
    private float worldX(float screenX) { return (screenX - baseX() - panX) / viewScale(); }
    private float worldY(float screenY) { return (screenY - baseY() - panY) / viewScale(); }

    /** {x, y, width, height} of an element on the unzoomed screen. */
    private float[] rect(String name) {
        int[] b = Hud.bounds(mc, name, true);
        float[] p = Hud.position(name, b, width, height);
        float s = Hud.scale(name);
        return new float[]{p[0] + b[0] * s, p[1] + b[1] * s, b[2] * s, b[3] * s};
    }

    private void zoomTo(float target, float x, float y) {
        zoomTarget = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, target));
        anchorX = x;
        anchorY = y;
    }

    private void animate() {
        float next = Math.abs(zoomTarget - zoom) < 0.005F ? zoomTarget : zoom + (zoomTarget - zoom) * 0.35F;
        if (next == zoom) return;
        // The point under the cursor stays where it is.
        float ax = anchorX - baseX(), ay = anchorY - baseY();
        panX = ax - (ax - panX) * next / zoom;
        panY = ay - (ay - panY) * next / zoom;
        zoom = next;
        if (zoom == 1.0F) panX = panY = 0;
    }

    private List<Button> buttons() {
        List<Button> result = new ArrayList<Button>();
        int x = 4;
        result.add(new Button(x, 3, 18, 14, "-", "zoom-"));
        result.add(new Button(x + 20, 3, 38, 14, Math.round(zoomTarget * 100) + "%", "zoom100"));
        result.add(new Button(x + 60, 3, 18, 14, "+", "zoom+"));
        result.add(new Button(x + 82, 3, 52, 14, panels ? "Ocultar" : "Painéis", "panels"));
        result.add(new Button(width - 56, 3, 52, 14, "Salvar", "exit"));
        if (!panels) return result;

        int y = TOP + 4 - listScroll;
        for (String name : Hud.NAMES) {
            if (y >= TOP && y + ROW <= height) {
                result.add(new Button(4, y, 14, ROW - 1, "", "toggle:" + name));
                result.add(new Button(20, y, LIST_W - 22, ROW - 1, name, "select:" + name));
            }
            y += ROW;
        }
        if (selected == null) return result;

        int px = width - PANEL_W - 2, inner = PANEL_W - 8, row = TOP + 18;
        int step = Math.min(ROW, Math.max(11, (height - row - 4) / 12));
        int h = step - 1, third = (inner - 4) / 3, half = (inner - 2) / 2;
        String[][] pairs = {{"x", "X " + Math.round(rect(selected)[0])}, {"y", "Y " + Math.round(rect(selected)[1])},
                {"size", "Tam " + Hud.scalePercent(selected) + "%"}};
        for (String[] pair : pairs) {
            result.add(new Button(px + 4, row, 20, h, "-", pair[0] + "-"));
            result.add(new Button(px + 26, row, inner - 44, h, pair[1], ""));
            result.add(new Button(px + 4 + inner - 20, row, 20, h, "+", pair[0] + "+"));
            row += step;
        }
        result.add(new Button(px + 4, row, half, h, "Centro H", "centerX"));
        result.add(new Button(px + 6 + half, row, half, h, "Centro V", "centerY"));
        row += step;
        result.add(new Button(px + 4, row, third, h, "Esq.", "left"));
        result.add(new Button(px + 6 + third, row, third, h, "Dir.", "right"));
        result.add(new Button(px + 8 + third * 2, row, third, h, "Base", "bottom"));
        row += step;
        result.add(new Button(px + 4, row, inner, h, "Posição original", "resetPos"));
        row += step;
        result.add(new Button(px + 4, row, inner, h, "Tamanho original", "resetSize"));
        row += step;
        result.add(new Button(px + 4, row, inner, h, "Cores e estilo...", "style"));
        row += step;
        result.add(new Button(px + 4, row, inner, h, "Sobrepor: " + (avoidOverlap() ? "evitar" : "permitir"), "overlap"));
        return result;
    }

    private static boolean avoidOverlap() { return ClientConfig.getSetting(SELF, "evitar", 0) == 0; }

    @Override public void drawScreen(int mx, int my, float partial) {
        animate();
        if (mc.thePlayer != null) Hud.refresh(mc);
        drawRect(0, 0, width, height, 0x99090710);

        GlStateManager.pushMatrix();
        GlStateManager.translate(baseX() + panX, baseY() + panY, 0);
        GlStateManager.scale(viewScale(), viewScale(), 1);
        RenderUtils.border(0, 0, width, height, 1, 0x66A855F7);
        RenderUtils.rect(width / 2.0F, 0, 0.5F, height, 0x33A855F7);
        RenderUtils.rect(0, height / 2.0F, width, 0.5F, 0x33A855F7);
        for (String name : Hud.NAMES) {
            boolean on = ClientConfig.isEnabled(name);
            if (!on && !name.equals(selected)) continue;
            int[] b = Hud.bounds(mc, name, true);
            float[] p = Hud.position(name, b, width, height);
            GlStateManager.pushMatrix();
            GlStateManager.translate(p[0], p[1], 0);
            GlStateManager.scale(Hud.scale(name), Hud.scale(name), 1);
            Hud.draw(mc, name, true);
            GlStateManager.popMatrix();
            float[] r = rect(name);
            RenderUtils.border(r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 1,
                    name.equals(selected) ? 0xFFD8B4FE : 0x66A855F7);
        }
        GlStateManager.popMatrix();

        boolean hidden = dragging;
        if (!hidden) {
            RenderUtils.rect(0, 0, width, TOP, 0xE60D0B13);
            if (panels) {
                RenderUtils.rect(0, TOP, LIST_W, height - TOP, 0xD90D0B13);
                if (selected != null) {
                    RenderUtils.roundedRect(width - PANEL_W - 2, TOP + 2, PANEL_W, height - TOP - 4, 6, 0xE60D0B13);
                    drawCenteredString(fontRendererObj, selected, width - PANEL_W / 2 - 2, TOP + 7, 0xFFD8B4FE);
                }
            }
            for (Button b : buttons()) {
                if (b.action.startsWith("toggle:")) {
                    boolean on = ClientConfig.isEnabled(b.action.substring(7));
                    RenderUtils.roundedRect(b.x + 3, b.y + 3, 8, 8, 4, on ? 0xFF4ADE80 : 0xFF4B4558);
                    continue;
                }
                boolean isSelected = b.action.equals("select:" + selected);
                if (!b.action.isEmpty()) {
                    RenderUtils.roundedRect(b.x, b.y, b.w, b.h, 4,
                            isSelected ? 0xFF7E22CE : b.over(mx, my) ? 0xFF4A2268 : 0xFF221A2E);
                }
                String text = fontRendererObj.trimStringToWidth(b.text, b.w - 4);
                if (b.action.startsWith("select:")) fontRendererObj.drawString(text, b.x + 4, b.y + 3, 0xFFF0E4FA);
                else drawCenteredString(fontRendererObj, text, b.x + b.w / 2, b.y + (b.h - 7) / 2, 0xFFF0E4FA);
            }
            if (width > 420) {
                drawString(fontRendererObj, "Role: zoom | Arraste o fundo para mover a visão", 146, 6, 0xFF8F869E);
            }
        }
    }

    private void set(String name, float left, float top) {
        int[] b = Hud.bounds(mc, name, true);
        float s = Hud.scale(name);
        left = Math.max(0, Math.min(width - b[2] * s, left));
        top = Math.max(0, Math.min(height - b[3] * s, top));
        ClientConfig.hudX.put(name, Math.round(left - b[0] * s));
        ClientConfig.hudY.put(name, Math.round(top - b[1] * s));
    }

    private boolean overlaps(String name, float left, float top) {
        float[] r = rect(name);
        for (String other : Hud.NAMES) {
            if (other.equals(name) || !ClientConfig.isEnabled(other)) continue;
            float[] o = rect(other);
            if (left < o[0] + o[2] - 0.5F && left + r[2] > o[0] + 0.5F
                    && top < o[1] + o[3] - 0.5F && top + r[3] > o[1] + 0.5F) return true;
        }
        return false;
    }

    /** Moves a dropped element to the closest spot that does not cover another one. */
    private void separate(String name) {
        float[] r = rect(name);
        if (!overlaps(name, r[0], r[1])) return;
        for (int distance = 2; distance < Math.max(width, height); distance += 2) {
            float[][] tries = {{0, distance}, {0, -distance}, {distance, 0}, {-distance, 0}};
            for (float[] t : tries) {
                float x = r[0] + t[0], y = r[1] + t[1];
                if (x < 0 || y < 0 || x + r[2] > width || y + r[3] > height || overlaps(name, x, y)) continue;
                set(name, x, y);
                return;
            }
        }
    }

    private void press(String action) {
        if (action.startsWith("toggle:")) {
            selected = action.substring(7);
            if (ServerProfileManager.isModuleAllowed(mc, selected)) ClientConfig.toggle(selected);
            return;
        }
        if (action.startsWith("select:")) { selected = action.substring(7); return; }
        if (action.equals("zoom-")) { zoomTo(zoomTarget / 1.25F, width / 2.0F, height / 2.0F); return; }
        if (action.equals("zoom+")) { zoomTo(zoomTarget * 1.25F, width / 2.0F, height / 2.0F); return; }
        if (action.equals("zoom100")) { zoom = zoomTarget = 1; panX = panY = 0; return; }
        if (action.equals("panels")) { panels = !panels; zoom = zoomTarget = 1; panX = panY = 0; return; }
        if (action.equals("exit")) { ClientConfig.save(); mc.displayGuiScreen(new ClickGuiScreen()); return; }
        if (action.equals("overlap")) { ClientConfig.setSetting(SELF, "evitar", avoidOverlap() ? 1 : 0); return; }
        if (selected == null || action.isEmpty()) return;
        float[] r = rect(selected);
        if (action.equals("x-")) set(selected, r[0] - 1, r[1]);
        else if (action.equals("x+")) set(selected, r[0] + 1, r[1]);
        else if (action.equals("y-")) set(selected, r[0], r[1] - 1);
        else if (action.equals("y+")) set(selected, r[0], r[1] + 1);
        else if (action.equals("size-") || action.equals("size+")) {
            int next = Hud.scalePercent(selected) + (action.endsWith("+") ? 10 : -10);
            ClientConfig.setSetting(selected, "HudScale", Math.max(50, Math.min(250, next)));
            return;
        } else if (action.equals("centerX")) set(selected, (width - r[2]) / 2, r[1]);
        else if (action.equals("centerY")) set(selected, r[0], (height - r[3]) / 2);
        else if (action.equals("left")) set(selected, 2, r[1]);
        else if (action.equals("right")) set(selected, width - r[2] - 2, r[1]);
        else if (action.equals("bottom")) set(selected, r[0], height - r[3] - 2);
        else if (action.equals("resetPos")) ClientConfig.resetPosition(selected);
        else if (action.equals("resetSize")) { ClientConfig.setSetting(selected, "HudScale", 100); return; }
        else if (action.equals("style")) {
            ClientConfig.save();
            mc.displayGuiScreen(new ModuleSettingsScreen(selected, this));
            return;
        }
        ClientConfig.save();
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button != 0) return;
        for (Button b : buttons()) {
            if (b.over(mx, my)) { press(b.action); return; }
        }
        if (my < TOP || panels && (mx < LIST_W || selected != null && mx >= width - PANEL_W - 2)) return;
        float x = worldX(mx), y = worldY(my);
        // The selected element wins when two are on top of each other.
        List<String> order = new ArrayList<String>();
        for (String name : Hud.NAMES) if (ClientConfig.isEnabled(name)) order.add(0, name);
        if (selected != null && order.remove(selected)) order.add(0, selected);
        for (String name : order) {
            float[] r = rect(name);
            if (x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]) {
                selected = name;
                grabX = x - r[0];
                grabY = y - r[1];
                lastX = mx;
                lastY = my;
                dragging = false;
                panning = false;
                pressedElement = true;
                return;
            }
        }
        panning = true;
        lastX = mx;
        lastY = my;
    }

    private boolean pressedElement;

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (panning) {
            if (zoom != 1.0F) {
                panX += mx - lastX;
                panY += my - lastY;
            }
            lastX = mx;
            lastY = my;
            return;
        }
        if (!pressedElement || !dragging && Math.abs(mx - lastX) + Math.abs(my - lastY) < 3) return;
        dragging = true;
        float[] r = rect(selected);
        float left = worldX(mx) - grabX, top = worldY(my) - grabY;
        // Snap to the screen center and edges.
        if (Math.abs(left + r[2] / 2 - width / 2.0F) < 4) left = (width - r[2]) / 2;
        if (Math.abs(top + r[3] / 2 - height / 2.0F) < 4) top = (height - r[3]) / 2;
        if (Math.abs(left - 2) < 4) left = 2;
        if (Math.abs(left + r[2] - width + 2) < 4) left = width - r[2] - 2;
        set(selected, left, top);
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        if (state != 0) return;
        if (dragging) {
            if (avoidOverlap()) separate(selected);
            ClientConfig.save();
        }
        dragging = panning = pressedElement = false;
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int mx = Mouse.getEventX() * width / mc.displayWidth;
        int my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        if (panels && mx < LIST_W && my > TOP) {
            int max = Math.max(0, Hud.NAMES.length * ROW + 8 - (height - TOP));
            listScroll = Math.max(0, Math.min(max, listScroll + (wheel > 0 ? -ROW * 2 : ROW * 2)));
        } else {
            zoomTo(zoomTarget * (wheel > 0 ? 1.15F : 1 / 1.15F), mx, my);
        }
    }

    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) { ClientConfig.save(); mc.displayGuiScreen(null); }
    }

    @Override public void onGuiClosed() { ClientConfig.save(); }

    @Override public boolean doesGuiPauseGame() { return false; }
}
