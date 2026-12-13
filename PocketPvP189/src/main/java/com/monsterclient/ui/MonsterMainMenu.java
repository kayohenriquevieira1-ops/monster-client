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
        // Clean, cinematic black-to-violet backdrop: no vanilla panorama or stripe pattern.
        RenderUtils.rect(0, 0, width, height, 0xFF07050D);
        RenderUtils.rect(0, 0, width, height * 0.58F, 0xFF10091B);
        RenderUtils.roundedRect(width * 0.47F, height * 0.12F, width * 0.48F, height * 0.76F, 24, 0x251D0730);
        RenderUtils.roundedRect(width * 0.51F, height * 0.18F, width * 0.40F, height * 0.64F, 18, 0x171D0730);
        // Soft violet horizon glow, built from low-cost translucent rectangles.
        RenderUtils.rect(width / 2, height - 5, width / 2, 2, 0x669D00FF);
        RenderUtils.rect(0, height - 2, width, 2, 0xFF9D00FF);
        // Restrained Christmas garland: tiny warm lights along the top edge.
        RenderUtils.rect(18, 9, Math.max(0, width - 36), 1, 0x667A5A32);
        for (int i = 0; i < 7; i++) {
            float lx = 24 + i * Math.max(1, (width - 48) / 6.0F);
            RenderUtils.roundedRect(lx, 10 + (i % 2), 3, 3, 1.5F,
                    i % 3 == 0 ? 0xFFFFD98A : (i % 3 == 1 ? 0xFFB84B55 : 0xFF5DAB78));
        }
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
        fontRendererObj.drawStringWithShadow(com.pvpclient.Brand.TITLE, 32, 25, 0xFFF1E8FF);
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

        String subtitle = com.pvpclient.Brand.TITLE + "  •  FORGE 1.8.9";
        fontRendererObj.drawString(subtitle, centerX - fontRendererObj.getStringWidth(subtitle) / 2,
                centerY + 31, 0xFFB58ACF);
        RenderUtils.rect(centerX - 52, centerY + 45, 104, 1, 0xAA9D00FF);
        String footer = "BUILT FOR COMPETITIVE PVP";
        fontRendererObj.drawString(footer, centerX - fontRendererObj.getStringWidth(footer) / 2,
                centerY + 55, 0xFF766783);

        RenderUtils.roundedRect(width / 2 - 74, height - 29, 148, 16, 7, 0xAA17111B);
        RenderUtils.border(width / 2 - 74, height - 29, 148, 16, 1, 0x668E6B48);
        fontRendererObj.drawString("✦  CHRISTMAS EDITION  ✦", width / 2 - 63, height - 24, 0xFFE6C99A);
        super.drawScreen(mouseX, mouseY, partialTicks);
        ChristmasSnow.draw(this, ticks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) mc.displayGuiScreen(new GuiSelectWorld(this));
        if (button.id == 1) mc.displayGuiScreen(new MonsterMultiplayer(this));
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
