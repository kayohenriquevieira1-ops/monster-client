package com.monsterclient.client.gui;

import com.monsterclient.client.hud.Crosshair;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

/** The crosshair settings with a live preview beside them. */
public class CrosshairEditor extends ModuleSettingsScreen {
    public CrosshairEditor(GuiScreen parent) { super(Crosshair.NAME, parent); }

    @Override protected int previewWidth() { return Math.max(96, Math.min(150, width / 4)); }

    @Override protected void drawPreview(int x, int y, int w, int h) {
        RenderUtils.roundedRect(x, y, w, h, 8, 0xF20D0B13);
        drawCenteredString(fontRendererObj, "Prévia 3x", x + w / 2, y + 6, 0xFFB96CFF);
        RenderUtils.roundedRect(x + 6, y + 18, w - 12, h - 24, 6, 0xFF4A6B3F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + w / 2.0F, y + 18 + (h - 24) / 2.0F, 0);
        GlStateManager.scale(3, 3, 1);
        Crosshair.draw(mc, 0, 0);
        GlStateManager.popMatrix();
    }
}
