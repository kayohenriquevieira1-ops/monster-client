package com.monsterclient.ui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;

/**
 * Multiplayer screen keeps the vanilla server-list layout and hitboxes intact.
 * Only button rendering is restyled; no decorative header or particles overlap
 * the server rows, refresh controls, direct-connect controls, or bottom buttons.
 */
public class MonsterMultiplayer extends GuiMultiplayer {
    public MonsterMultiplayer(GuiScreen parent) { super(parent); }

    @Override public void initGui() {
        super.initGui();
        for (int i = 0; i < buttonList.size(); i++) {
            GuiButton old = (GuiButton) buttonList.get(i);
            if (!(old instanceof NeonButton)) {
                NeonButton replacement = new NeonButton(old.id, old.xPosition, old.yPosition,
                        old.width, old.height, old.displayString);
                replacement.enabled = old.enabled;
                replacement.visible = old.visible;
                buttonList.set(i, replacement);
            }
        }
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Vanilla owns all server-list geometry and rendering. Do not paint over it.
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
