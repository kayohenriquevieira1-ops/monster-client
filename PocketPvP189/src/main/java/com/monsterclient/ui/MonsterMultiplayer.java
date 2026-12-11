package com.monsterclient.ui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;

/** Vanilla-compatible multiplayer screen with PocketPvP Christmas styling. */
public class MonsterMultiplayer extends GuiMultiplayer {
    private int snowTicks;
    public MonsterMultiplayer(GuiScreen parent) { super(parent); }

    @Override public void initGui() {
        super.initGui();
        for (int i = 0; i < buttonList.size(); i++) {
            GuiButton old = (GuiButton) buttonList.get(i);
            if (!(old instanceof NeonButton)) {
                buttonList.set(i, new NeonButton(old.id, old.xPosition, old.yPosition,
                        old.width, old.height, old.displayString));
                GuiButton replacement = (GuiButton) buttonList.get(i);
                replacement.enabled = old.enabled;
                replacement.visible = old.visible;
            }
        }
    }

    @Override public void updateScreen() {
        super.updateScreen();
        snowTicks++;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        // Keep the vanilla server list and hitboxes untouched; add a branded frame above it.
        RenderUtils.roundedRect(7, 7, width - 14, 34, 6, 0xA90B0812);
        RenderUtils.border(7, 7, width - 14, 34, 1, 0xAA9D00FF);
        drawCenteredString(fontRendererObj, "MONSTER CLIENT  /  CHRISTMAS", width / 2, 13, 0xFFF0D7FF);
        drawCenteredString(fontRendererObj, "MULTIPLAYER  •  SELECT YOUR SERVER", width / 2, 26, 0xFFB98BE0);
        ChristmasSnow.draw(this, snowTicks);
    }
}
