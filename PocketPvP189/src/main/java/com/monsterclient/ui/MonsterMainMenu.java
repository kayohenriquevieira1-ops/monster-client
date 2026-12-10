package com.monsterclient.ui;

import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import java.io.IOException;

/** Lightweight custom Monster Client main menu for Forge 1.8.9 / Pojav. */
public class MonsterMainMenu extends GuiScreen {
    private int ticks;
    private static final int PURPLE = 0xFF9D00FF;

    @Override
    public void initGui() {
        buttonList.clear();
        int left = 22;
        int buttonWidth = Math.min(184, Math.max(132, width / 2 - 34));
        int buttonHeight = 25;
        int gap = 8;
        int startY = Math.max(42, height / 2 - 47);
        buttonList.add(new NeonButton(0, left, startY, buttonWidth, buttonHeight, "SINGLEPLAYER"));
        buttonList.add(new NeonButton(1, left, startY + buttonHeight + gap, buttonWidth, buttonHeight, "MULTIPLAYER"));
        buttonList.add(new NeonButton(2, left, startY + (buttonHeight + gap) * 2, buttonWidth, buttonHeight, "SETTINGS"));
        buttonList.add(new NeonButton(3, left, startY + (buttonHeight + gap) * 3, buttonWidth, buttonHeight, "QUIT GAME"));
    }

    @Override
    public void updateScreen() {
        ticks++;
    }

    private void drawBackgroundArt() {
        // Deliberately avoid drawDefaultBackground(): that is the vanilla dirt panorama.
        RenderUtils.rect(0, 0, width, height, 0xFF08070D);
        RenderUtils.rect(0, 0, width, height / 2.0F, 0x441B0B2B);
        RenderUtils.rect(0, height * 0.70F, width, height * 0.30F, 0x33100620);

        // Subtle technical grid and diagonal-looking segmented bands.
        for (int x = 0; x < width; x += 32) {
            RenderUtils.rect(x, 0, 1, height, 0x147F45A0);
        }
        for (int y = 0; y < height; y += 32) {
            RenderUtils.rect(0, y, width, 1, 0x127F45A0);
        }
        for (int i = 0; i < 9; i++) {
            int x = (i * 113 + width / 3) % Math.max(1, width);
            int y = (i * 71 + ticks / (2 + i % 4)) % Math.max(1, height);
            RenderUtils.roundedRect(x, y, 2 + (i % 3), 2 + (i % 3), 1,
                    i % 2 == 0 ? 0x779D00FF : 0x557D45A0);
        }

        // Large, restrained violet light columns on the right.
        int rightStart = width / 2;
        RenderUtils.rect(rightStart, 0, 2, height, 0x559D00FF);
        RenderUtils.rect(rightStart + 3, 0, 1, height, 0x227D45A0);
        RenderUtils.rect(width - 7, 0, 7, height, 0x221B0B2B);
        RenderUtils.rect(0, height - 3, width, 3, 0xFF9D00FF);
    }

    private void drawMonsterMark(int centerX, int centerY) {
        int s = Math.max(5, Math.min(9, width / 90));
        int x = centerX - s * 4;
        int y = centerY - s * 3;
        // Pixel-style M emblem built from lightweight quads.
        RenderUtils.rect(x, y, s, s * 6, PURPLE);
        RenderUtils.rect(x + s, y + s, s, s, 0xFFB94DFF);
        RenderUtils.rect(x + s * 2, y + s * 2, s, s, 0xFFD9A6FF);
        RenderUtils.rect(x + s * 3, y + s, s, s, 0xFFB94DFF);
        RenderUtils.rect(x + s * 4, y, s, s * 6, PURPLE);
        RenderUtils.rect(x + s * 5, y + s, s, s, 0xFFB94DFF);
        RenderUtils.rect(x + s * 6, y + s * 2, s, s, 0xFFD9A6FF);
        RenderUtils.rect(x + s * 7, y + s, s, s, 0xFFB94DFF);
        RenderUtils.rect(x + s * 8, y, s, s * 6, PURPLE);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackgroundArt();

        // Left navigation panel.
        RenderUtils.roundedRect(13, 13, Math.min(205, width / 2.0F - 4), height - 26, 7, 0xB90D0B14);
        RenderUtils.border(13, 13, Math.min(205, width / 2.0F - 4), height - 26, 1, 0x887D35A5);
        RenderUtils.rect(22, 25, 3, 25, PURPLE);
        fontRendererObj.drawStringWithShadow("MONSTER CLIENT", 32, 25, 0xFFF1E8FF);
        fontRendererObj.drawString("MAIN MENU  /  1.8.9", 32, 39, 0xFF9D83B5);
        fontRendererObj.drawString("SELECT A GAME MODE", 22, Math.max(20, height / 2 - 62), 0xFFBDA8D2);

        // Brand area on the right, with no vanilla panorama.
        int areaLeft = width / 2 + 12;
        int areaWidth = Math.max(90, width - areaLeft - 18);
        int centerX = areaLeft + areaWidth / 2;
        int centerY = height / 2 - 24;
        drawMonsterMark(centerX, centerY - 38);

        String title = "MONSTER";
        GlStateManager.pushMatrix();
        float scale = Math.min(2.35F, Math.max(1.15F, width / 330.0F));
        int titleWidth = fontRendererObj.getStringWidth(title);
        GlStateManager.translate(centerX - (titleWidth * scale) / 2.0F, centerY + 5, 0);
        GlStateManager.scale(scale, scale, 1.0F);
        fontRendererObj.drawStringWithShadow(title, 0, 0, 0xFFF3E8FF);
        GlStateManager.popMatrix();

        String subtitle = "POCKET PVP  •  FORGE 1.8.9";
        fontRendererObj.drawString(subtitle, centerX - fontRendererObj.getStringWidth(subtitle) / 2,
                centerY + 31, 0xFFB58ACF);
        RenderUtils.rect(centerX - 52, centerY + 45, 104, 1, 0xAA9D00FF);
        String footer = "BUILT FOR COMPETITIVE PVP";
        fontRendererObj.drawString(footer, centerX - fontRendererObj.getStringWidth(footer) / 2,
                centerY + 55, 0xFF766783);

        fontRendererObj.drawString("MONSTER CLIENT  |  0.2", 18, height - 18, 0xFF766783);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) mc.displayGuiScreen(new GuiSelectWorld(this));
        if (button.id == 1) mc.displayGuiScreen(new GuiMultiplayer(this));
        if (button.id == 2) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        if (button.id == 3) mc.shutdown();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode != 1) super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
