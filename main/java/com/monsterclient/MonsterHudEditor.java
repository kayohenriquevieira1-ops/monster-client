package com.monsterclient;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

/** Editor de HUD: arraste cada elemento com o dedo. Gruda no centro e nas bordas. */
public class MonsterHudEditor extends GuiScreen {

    private static final int SNAP = 6;

    private final GuiScreen parent;
    private int sel = -1;
    private boolean dragging;
    private float grabX, grabY;
    private boolean snapCx, snapCy;

    public MonsterHudEditor(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int bw = Math.max(60, Math.min(110, (this.width - 16 - 18) / 4));
        int total = 4 * bw + 3 * 6;
        int x0 = (this.width - total) / 2;
        int y = this.height - 28;
        this.buttonList.add(new MonsterButton(2, x0, y, bw, 22, "Tamanho -"));
        this.buttonList.add(new MonsterButton(3, x0 + (bw + 6), y, bw, 22, "Tamanho +"));
        this.buttonList.add(new MonsterButton(1, x0 + 2 * (bw + 6), y, bw, 22, "Resetar"));
        this.buttonList.add(new MonsterButton(0, x0 + 3 * (bw + 6), y, bw, 22, "Concluir"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0:
                Settings.save();
                this.mc.displayGuiScreen(parent);
                break;
            case 1:
                Settings.resetHudPositions();
                break;
            case 2:
                Settings.hudScale = Math.max(0.5f, Math.round((Settings.hudScale - 0.1f) * 20f) / 20f);
                Settings.save();
                break;
            case 3:
                Settings.hudScale = Math.min(2.0f, Math.round((Settings.hudScale + 0.1f) * 20f) / 20f);
                Settings.save();
                break;
            default:
                break;
        }
    }

    private static void outline(int x, int y, int w, int h, int color) {
        drawRect(x, y, x + w, y + 1, color);
        drawRect(x, y + h - 1, x + w, y + h, color);
        drawRect(x, y, x + 1, y + h, color);
        drawRect(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.mc.theWorld == null) {
            MenuBackground.draw(this.mc, this.width, this.height, false, 215);
        } else {
            drawRect(0, 0, this.width, this.height, 0x99000000);
        }
        FontRenderer fr = this.mc.fontRendererObj;
        UiUtil.drawCenteredScaled("EDITAR HUD", this.width / 2f, 8, 1.3f, UiUtil.PURPLE_LIGHT);
        UiUtil.drawCenteredScaled("Arraste os elementos para mudar de lugar", this.width / 2f, 22, 0.9f, UiUtil.GRAY);
        UiUtil.drawCenteredScaled("Tamanho: " + Math.round(Settings.hudScale * 100) + "%  |  Ligue ou desligue elementos em Configurações > HUD",
                this.width / 2f, this.height - 42, 0.8f, UiUtil.GRAY);

        if (dragging && snapCx) drawRect(this.width / 2, 0, this.width / 2 + 1, this.height, 0x88C4B5FD);
        if (dragging && snapCy) drawRect(0, this.height / 2, this.width, this.height / 2 + 1, 0x88C4B5FD);

        float s = Settings.hudScale;
        boolean any = false;
        for (int id = 0; id < HudRenderer.COUNT; id++) {
            if (!HudRenderer.enabled(id)) continue;
            int[] sz = HudRenderer.size(id, true);
            if (sz[0] <= 0) continue;
            any = true;
            HudRenderer.drawAt(id, sz, this.width, this.height, true);
            float[] o = HudRenderer.origin(id, sz, this.width, this.height);
            int bw = Math.round(sz[0] * s);
            int bh = Math.round(sz[1] * s);
            outline(Math.round(o[0]) - 1, Math.round(o[1]) - 1, bw + 2, bh + 2, id == sel ? UiUtil.WHITE : 0xFF8B5CF6);
            String label = HudRenderer.name(id);
            float ly = o[1] > 12 ? o[1] - 11 : o[1] + bh + 3;
            UiUtil.drawScaled(label, o[0], ly, 0.8f, id == sel ? UiUtil.WHITE : UiUtil.PURPLE_LIGHT);
        }
        if (!any) {
            UiUtil.drawCenteredScaled("Nenhum elemento ligado. Ligue em Configurações > HUD.", this.width / 2f, this.height / 2f, 1f, UiUtil.GRAY);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;
        float s = Settings.hudScale;
        for (int id = HudRenderer.COUNT - 1; id >= 0; id--) {
            if (!HudRenderer.enabled(id)) continue;
            int[] sz = HudRenderer.size(id, true);
            if (sz[0] <= 0) continue;
            float[] o = HudRenderer.origin(id, sz, this.width, this.height);
            if (mouseX >= o[0] - 4 && mouseX <= o[0] + sz[0] * s + 4 && mouseY >= o[1] - 4 && mouseY <= o[1] + sz[1] * s + 4) {
                sel = id;
                grabX = mouseX - o[0];
                grabY = mouseY - o[1];
                dragging = true;
                return;
            }
        }
        sel = -1;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (!dragging || sel < 0) return;
        float s = Settings.hudScale;
        int[] sz = HudRenderer.size(sel, true);
        float bw = sz[0] * s;
        float bh = sz[1] * s;
        float freeX = this.width - bw;
        float freeY = this.height - bh;
        float nx = Math.max(0f, Math.min(freeX, mouseX - grabX));
        float ny = Math.max(0f, Math.min(freeY, mouseY - grabY));

        snapCx = Math.abs(nx + bw / 2f - this.width / 2f) < SNAP;
        snapCy = Math.abs(ny + bh / 2f - this.height / 2f) < SNAP;
        if (snapCx) nx = (this.width - bw) / 2f;
        if (snapCy) ny = (this.height - bh) / 2f;
        if (nx < SNAP) nx = 0f;
        if (freeX - nx < SNAP) nx = freeX;
        if (ny < SNAP) ny = 0f;
        if (freeY - ny < SNAP) ny = freeY;

        Settings.hudX[sel] = freeX > 0f ? Math.max(0f, Math.min(1f, nx / freeX)) : 0f;
        Settings.hudY[sel] = freeY > 0f ? Math.max(0f, Math.min(1f, ny / freeY)) : 0f;
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (dragging) {
            Settings.save();
        }
        dragging = false;
        snapCx = false;
        snapCy = false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            Settings.save();
            this.mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void onGuiClosed() {
        Settings.save();
    }
}
