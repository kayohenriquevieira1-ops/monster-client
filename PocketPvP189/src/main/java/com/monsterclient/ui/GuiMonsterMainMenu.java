package com.monsterclient.ui;

import net.minecraft.client.gui.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.Sys;

import java.io.IOException;

/**
 * PocketPvP neon main menu. Native GuiButtons preserve mouse/touch navigation.
 */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private float yaw = -18.0F;
    private boolean dragging;
    private int lastX;
    private int leftX, leftY, leftW, leftH;
    private int heroX, heroY, heroW, heroH;

    @Override
    public void initGui() {
        buttonList.clear();
        int margin = Math.max(12, Math.min(24, width / 40));
        leftX = margin + 52; // Reserve the upper-left for FCL's floating control.
        leftY = margin + 22;
        leftW = Math.max(190, Math.min(270, (int)(width * 0.32F)));
        leftW = Math.min(leftW, Math.max(180, width - 2 * margin - 100));
        leftH = Math.max(190, height - leftY - margin - 18);
        heroX = leftX + leftW + margin;
        heroY = leftY;
        heroW = Math.max(100, width - heroX - margin);
        heroH = leftH;

        int buttonX = leftX + 16;
        int buttonW = leftW - 32;
        int buttonH = Math.max(22, Math.min(29, height / 12));
        int gap = Math.max(7, Math.min(11, height / 42));
        int quitH = Math.max(17, buttonH - 7);
        int total = buttonH * 4 + quitH + gap * 4 + 9;
        int startY = Math.max(leftY + 118, leftY + (leftH - total) / 2 + 24);
        if (startY + total > leftY + leftH - 48) startY = leftY + leftH - total - 48;

        buttonList.add(new NeonButton(0, buttonX, startY, buttonW, buttonH, "[>] SINGLEPLAYER"));
        buttonList.add(new NeonButton(1, buttonX - 3, startY + buttonH + gap, buttonW + 6, buttonH + 9, "* MULTIPLAYER"));
        buttonList.add(new NeonButton(2, buttonX, startY + 2 * buttonH + gap * 2 + 9, buttonW, buttonH, "[+] CLIENT MODULES"));
        buttonList.add(new NeonButton(3, buttonX, startY + 3 * buttonH + gap * 3 + 9, buttonW, buttonH, "[=] OPTIONS"));
        buttonList.add(new NeonButton(4, buttonX + buttonW / 4, startY + 4 * buttonH + gap * 4 + 9, buttonW / 2, quitH, "QUIT"));

        int smallW = 34;
        int smallY = Math.max(7, margin / 2);
        buttonList.add(new NeonButton(5, width - margin - 2 * smallW - 8, smallY, smallW, 23, "EN"));
        buttonList.add(new NeonButton(6, width - margin - smallW, smallY, smallW, 23, "D"));

        int centerX = heroX + heroW / 2;
        int actionY = heroY + heroH - 31;
        int actionW = Math.max(76, Math.min(112, (heroW - 42) / 2));
        buttonList.add(new NeonButton(7, centerX - actionW - 4, actionY, actionW, 22, "CHANGE SKIN"));
        buttonList.add(new NeonButton(8, centerX + 4, actionY, actionW, 22, "FAVORITES"));
    }

    private void drawBackground() {
        drawGradientRect(0, 0, width, height, 0xFF10091B, 0xFF05040A);
        // Soft violet ambient light, with no long decorative divider lines.
        RenderUtils.roundedRect(width / 2 - 150, -90, 390, 220, 100, 0x147E28C8);
        RenderUtils.roundedRect(width - 330, height - 180, 420, 230, 110, 0x126D20B8);
        RenderUtils.rect(0, 0, width, 2, 0xFFB34DFF);
        RenderUtils.rect(0, height - 2, width, 2, 0xFF7625C9);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackground();
        drawBrand();
        drawLeftPanel();
        drawHeroPanel();
        drawAccountCard();
        drawFooter();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawBrand() {
        RenderUtils.roundedRect(leftX, 7, 27, 27, 8, 0xFF28113B);
        RenderUtils.roundedRect(leftX + 2, 9, 23, 23, 7, 0xFF8D35D8);
        fontRendererObj.drawStringWithShadow("M", leftX + 9, 15, 0xFFFFFFFF);
        fontRendererObj.drawStringWithShadow("POCKET", leftX + 36, 10, 0xFFF8F0FF);
        fontRendererObj.drawString("P V P   /   1.8.9", leftX + 36, 22, 0xFFB68BD2);
    }

    private void drawLeftPanel() {
        // Layered card with a violet ambient edge instead of a hard rectangular frame.
        RenderUtils.roundedRect(leftX - 2, leftY - 2, leftW + 4, leftH + 4, 10, 0x287D2DAD);
        RenderUtils.roundedRect(leftX, leftY, leftW, leftH, 9, 0xF20B0812);
        RenderUtils.roundedRect(leftX + 1, leftY + 1, 3, 58, 2, 0xFFB34DFF);

        fontRendererObj.drawStringWithShadow("WELCOME BACK", leftX + 17, leftY + 17, 0xFFF4E9FF);
        fontRendererObj.drawString("Choose your destination", leftX + 17, leftY + 31, 0xFFC6B5D5);

        int footerY = leftY + leftH - 35;
        RenderUtils.roundedRect(leftX + 14, footerY - 8, leftW - 28, 25, 5, 0x661D1128);
        fontRendererObj.drawString("POCKETPVP  /  FORGE", leftX + 23, footerY, 0xFFD8C2E9);
        fontRendererObj.drawString("Built for competitive PvP", leftX + 23, footerY + 11, 0xFFB7A6C7);
    }

    private void drawHeroPanel() {
        RenderUtils.roundedRect(heroX - 2, heroY - 2, heroW + 4, heroH + 4, 12, 0x287D2DAD);
        RenderUtils.roundedRect(heroX, heroY, heroW, heroH, 10, 0xE9090711);
        RenderUtils.roundedRect(heroX + 12, heroY + 12, 4, 40, 2, 0xFF9B43E8);

        fontRendererObj.drawStringWithShadow("PLAYER PROFILE", heroX + 26, heroY + 16, 0xFFF6EDFF);
        fontRendererObj.drawString("YOUR CHARACTER", heroX + 26, heroY + 30, 0xFFAA91BE);

        int centerX = heroX + heroW / 2;
        int previewTop = heroY + 50;
        int previewBottom = heroY + heroH - 76;
        int previewHeight = Math.max(55, previewBottom - previewTop);
        int floorW = Math.min(180, heroW - 34);
        int floorY = previewBottom - 2;

        // Soft pedestal and glow behind the avatar.
        RenderUtils.roundedRect(centerX - floorW / 2 - 18, previewTop + 4,
                floorW + 36, Math.max(55, previewHeight - 5), 18, 0x181A0C27);
        RenderUtils.roundedRect(centerX - floorW / 2, floorY,
                floorW, 15, 7, 0xAA211332);
        RenderUtils.roundedRect(centerX - floorW / 2, floorY,
                floorW, 2, 1, 0xFF9C3BE8);

        float scale = Math.min(66.0F, Math.max(34.0F, previewHeight / 2.85F));
        float modelCenterY = previewTop + previewHeight * 0.56F;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_TRANSFORM_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glPushMatrix();
        GL11.glTranslatef(centerX, modelCenterY, 0.0F);
        GL11.glScalef(scale, -scale, scale); // Flip the GUI Y axis so the avatar stands upright.
        DummyPlayer.render(yaw, true, true, true);
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glPopAttrib();

        String username = mc.getSession() == null ? "Player" : mc.getSession().getUsername();
        drawCenteredString(fontRendererObj, username, centerX, heroY + heroH - 61, 0xFFF1E4FC);
        drawCenteredString(fontRendererObj, "DRAG TO ROTATE", centerX, heroY + heroH - 49, 0xFFC1ADD4);
        // These controls are registered in initGui() so they are not duplicated every frame.
    }

    private void drawAccountCard() {
        int margin = Math.max(12, Math.min(24, width / 40));
        int cardW = Math.min(190, Math.max(120, width / 4));
        int cardX = width - margin - cardW;
        int cardY = Math.max(7, margin / 2);
        RenderUtils.roundedRect(cardX - 1, cardY - 1, cardW + 2, 29, 7, 0x337D2DAD);
        RenderUtils.roundedRect(cardX, cardY, cardW, 27, 6, 0xE90D0916);
        String name = mc.getSession() == null ? "Player" : mc.getSession().getUsername();
        fontRendererObj.drawString(name, cardX + 10, cardY + 5, 0xFFF0E5FA);
        fontRendererObj.drawString("\u25CF ONLINE", cardX + 10, cardY + 16, 0xFF78E3A5);
    }

    private void drawFooter() {
        String status = "POCKETPVP  /  READY";
        fontRendererObj.drawString(status, 12, height - 13, 0xFF9E8BAE);
        String version = "MINECRAFT 1.8.9";
        fontRendererObj.drawString(version, width - fontRendererObj.getStringWidth(version) - 12,
                height - 13, 0xFF897895);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 1: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case 2: mc.displayGuiScreen(new ClickGuiScreen()); break;
            case 3: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 4: mc.shutdown(); break;
            case 5: mc.displayGuiScreen(new GuiLanguage(this, mc.gameSettings, mc.getLanguageManager())); break;
            case 6:
                try { Sys.openURL(DISCORD); }
                catch (Throwable ignored) {
                    mc.displayGuiScreen(new GuiScreen() {
                        @Override public void drawScreen(int x, int y, float partialTicks) {
                            drawDefaultBackground();
                            drawCenteredString(fontRendererObj, "Discord: " + DISCORD,
                                    width / 2, height / 2, 0xFFFFFFFF);
                            super.drawScreen(x, y, partialTicks);
                        }
                    });
                }
                break;
            case 7:
                try { Sys.openURL("https://www.minecraft.net/msaprofile/mygames/editskin"); }
                catch (Throwable ignored) { mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); }
                break;
            case 8:
                // Opens the saved multiplayer server list, including favorites.
                mc.displayGuiScreen(new GuiMultiplayer(this));
                break;
            default: break;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && mouseX >= heroX && mouseX <= heroX + heroW
                && mouseY >= heroY + 45 && mouseY <= heroY + heroH - 8) {
            dragging = true;
            lastX = mouseX;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long elapsed) {
        if (dragging) { yaw += (mouseX - lastX) * 0.75F; lastX = mouseX; }
        super.mouseClickMove(mouseX, mouseY, button, elapsed);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = false;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode != 1) super.keyTyped(typedChar, keyCode);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}