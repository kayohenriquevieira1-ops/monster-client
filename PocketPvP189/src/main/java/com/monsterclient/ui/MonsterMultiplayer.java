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
        // Frame the vanilla server list without changing its buttons, rows, or hitboxes.
        RenderUtils.roundedRect(5, 5, width - 10, height - 10, 9, 0x55100A18);
        RenderUtils.border(5, 5, width - 10, height - 10, 1, 0x557E5A8F);
        super.drawScreen(mouseX, mouseY, partialTicks);

        // Compact Christmas header; keep the original server-list controls fully clickable.
        RenderUtils.roundedRect(7, 7, width - 14, 34, 6, 0xE50B0812);
        RenderUtils.border(7, 7, width - 14, 34, 1, 0xAA9D7650);
        RenderUtils.rect(14, 14, 2, 18, 0xFFB84B55);
        drawCenteredString(fontRendererObj, com.pvpclient.Brand.TITLE + "  /  CHRISTMAS", width / 2, 12, 0xFFF2E5D0);
        drawCenteredString(fontRendererObj, "ESCOLHA SEU SERVIDOR", width / 2, 25, 0xFFB9A9C5);

        // Snow stays inside the list viewport, never over the outer margins or side edges.
        ChristmasSnow.drawClipped(this, snowTicks, 12, 45, width - 24, height - 82);
    }
}
