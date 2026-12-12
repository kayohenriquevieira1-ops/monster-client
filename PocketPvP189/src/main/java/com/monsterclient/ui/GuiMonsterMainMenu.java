package com.monsterclient.ui;

import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.Sys;

import java.io.IOException;

/**
 * Responsive PocketPvP / Monster Client main menu.
 * All menu actions remain native GuiButtons so mouse and touch input work.
 */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private float yaw = -18.0F;
    private boolean dragging;
    private int lastX;

    private int leftX;
    private int leftY;
    private int leftW;
    private int leftH;
    private int heroX;
    private int heroY;
    private int heroW;
    private int heroH;

    @Override
    public void initGui() {
        buttonList.clear();

        int margin = Math.max(12, Math.min(24, width / 40));
        leftX = margin;
        leftY = margin + 12;
        leftW = Math.max(190, Math.min(270, (int) (width * 0.34F)));
        leftW = Math.min(leftW, Math.max(180, width - 2 * margin - 100));
        leftH = Math.max(180, height - leftY - margin - 18);

        heroX = leftX + leftW + margin;
        heroY = margin + 34;
        heroW = Math.max(100, width - heroX - margin);
        heroH = Math.max(130, height - heroY - margin - 18);

        int buttonX = leftX + 14;
        int buttonW = leftW - 28;
        int buttonH = Math.max(22, Math.min(29, height / 12));
        int gap = Math.max(5, Math.min(9, height / 45));
        int total = buttonH * 5 + gap * 4;
        int startY = leftY + Math.max(82, (leftH - total) / 2 + 22);
        if (startY + total > leftY + leftH - 10) {
            startY = leftY + leftH - total - 12;
        }

        buttonList.add(new NeonButton(0, buttonX, startY, buttonW, buttonH, "SINGLEPLAYER"));
        buttonList.add(new NeonButton(1, buttonX, startY + buttonH + gap, buttonW, buttonH, "MULTIPLAYER"));
        buttonList.add(new NeonButton(2, buttonX, startY + 2 * (buttonH + gap), buttonW, buttonH, "CLIENT MODULES"));
        buttonList.add(new NeonButton(3, buttonX, startY + 3 * (buttonH + gap), buttonW, buttonH, "OPTIONS"));
        buttonList.add(new NeonButton(4, buttonX, startY + 4 * (buttonH + gap), buttonW, buttonH, "QUIT GAME"));

        int smallW = 30;
        int smallY = margin + 4;
        buttonList.add(new NeonButton(5, width - margin - 2 * smallW - 7, smallY, smallW, 21, "EN"));
        NeonButton discord = new NeonButton(6, width - margin - smallW, smallY, smallW, 21, "DC");
        discord.enabled = !DISCORD.contains("SEU_CONVITE");
        buttonList.add(discord);
    }

    private void drawBackground() {
        drawGradientRect(0, 0, width, height, 0xFF100A19, 0xFF05040A);
        RenderUtils.rect(0, 0, width, 2, 0xFF9D35E8);
        RenderUtils.rect(0, height - 3, width, 3, 0xFF9D35E8);
        // Subtle diagonal ambient panels; kept inside the screen bounds.
        RenderUtils.rect(width / 2, 0, width / 2, height, 0x08000000);
        RenderUtils.rect(width / 2 + 10, height / 3, width / 3, 1, 0x227B35A0);
        RenderUtils.rect(width / 2 + 34, height * 2 / 3, width / 4, 1, 0x227B35A0);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackground();
        drawLeftPanel();
        drawHeroPanel();
        drawAccountCard();
        drawFooter();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawLeftPanel() {
        RenderUtils.roundedRect(leftX, leftY, leftW, leftH, 7, 0xE90A0812);
        RenderUtils.border(leftX, leftY, leftW, leftH, 1, 0xAA8F39B8);
        RenderUtils.rect(leftX + 1, leftY + 17, 3, 36, 0xFFB65BFF);

        fontRendererObj.drawStringWithShadow("MONSTER", leftX + 14, leftY + 15, 0xFFF7ECFF);
        fontRendererObj.drawStringWithShadow("CLIENT", leftX + 14, leftY + 27, 0xFFBE78F2);
        fontRendererObj.drawString("PVP CLIENT  /  1.8.9", leftX + 14, leftY + 43, 0xFFAA91C0);

        int lineY = leftY + 65;
        RenderUtils.rect(leftX + 14, lineY, leftW - 28, 1, 0x665F3B70);
        fontRendererObj.drawString("PLAY", leftX + 14, lineY + 10, 0xFFBFA8D5);
        fontRendererObj.drawString("Choose where to go", leftX + 14, lineY + 22, 0xFF766783);

        int footerY = leftY + leftH - 35;
        RenderUtils.rect(leftX + 14, footerY - 8, leftW - 28, 1, 0x665F3B70);
        fontRendererObj.drawString("POCKETPVP  •  FORGE", leftX + 14, footerY, 0xFF9C83B0);
        fontRendererObj.drawString("Built for smooth PvP", leftX + 14, footerY + 11, 0xFF6F637C);
    }

    private void drawHeroPanel() {
        RenderUtils.roundedRect(heroX, heroY, heroW, heroH, 8, 0x55140D20);
        RenderUtils.border(heroX, heroY, heroW, heroH, 1, 0x668E43B0);

        fontRendererObj.drawStringWithShadow("PLAYER PROFILE", heroX + 14, heroY + 13, 0xFFF0E5FA);
        fontRendererObj.drawString("YOUR CHARACTER", heroX + 14, heroY + 26, 0xFF9D83B2);

        int previewTop = heroY + 42;
        int previewBottom = heroY + heroH - 39;
        int previewHeight = Math.max(50, previewBottom - previewTop);
        int centerX = heroX + heroW / 2;
        int floorY = previewBottom - 4;

        // A restrained floor/shadow makes the model feel grounded without clipping it.
        RenderUtils.roundedRect(centerX - Math.min(76, heroW / 3), floorY - 1,
                Math.min(152, heroW - 30), 13, 5, 0x99211430);
        RenderUtils.border(centerX - Math.min(76, heroW / 3), floorY - 1,
                Math.min(152, heroW - 30), 13, 1, 0xFF8E35C8);

        float scale = Math.min(43.0F, Math.max(23.0F, previewHeight / 4.25F));
        float modelCenterY = previewTop + previewHeight * 0.58F;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_TRANSFORM_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glPushMatrix();
        GL11.glTranslatef(centerX, modelCenterY, 0.0F);
        GL11.glScalef(scale, scale, scale);
        DummyPlayer.render(yaw, true, true, true);
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glPopAttrib();

        String username = mc.getSession() == null ? "Player" : mc.getSession().getUsername();
        drawCenteredString(fontRendererObj, username, centerX, heroY + heroH - 22, 0xFFEADCF5);
        drawCenteredString(fontRendererObj, "DRAG TO ROTATE", centerX, heroY + heroH - 11, 0xFF8E78A2);
    }

    private void drawAccountCard() {
        int margin = Math.max(12, Math.min(24, width / 40));
        int cardW = Math.min(176, Math.max(110, width / 4));
        int cardX = width - margin - cardW;
        int cardY = margin + 4;
        RenderUtils.roundedRect(cardX, cardY, cardW, 25, 5, 0xCC0D0A15);
        RenderUtils.border(cardX, cardY, cardW, 25, 1, 0x887D43A0);
        String name = mc.getSession() == null ? "Player" : mc.getSession().getUsername();
        fontRendererObj.drawString(name, cardX + 8, cardY + 4, 0xFFF0E5FA);
        fontRendererObj.drawString("\u25CF Online", cardX + 8, cardY + 14, 0xFF71D99A);
    }

    private void drawFooter() {
        String status = "MONSTER CLIENT  •  READY";
        fontRendererObj.drawString(status, 12, height - 13, 0xFF95869F);
        String version = "1.8.9  |  POCKETPVP";
        fontRendererObj.drawString(version, width - fontRendererObj.getStringWidth(version) - 12,
                height - 13, 0xFF756782);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0:
                mc.displayGuiScreen(new GuiSelectWorld(this));
                break;
            case 1:
                mc.displayGuiScreen(new GuiMultiplayer(this));
                break;
            case 2:
                mc.displayGuiScreen(new ClickGuiScreen());
                break;
            case 3:
                mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
                break;
            case 4:
                mc.shutdown();
                break;
            case 5:
                mc.displayGuiScreen(new GuiLanguage(this, mc.gameSettings, mc.getLanguageManager()));
                break;
            case 6:
                if (!DISCORD.contains("SEU_CONVITE")) {
                    try {
                        Sys.openURL(DISCORD);
                    } catch (Throwable ignored) {
                        mc.displayGuiScreen(new GuiScreen() {
                            @Override
                            public void drawScreen(int x, int y, float partialTicks) {
                                drawDefaultBackground();
                                drawCenteredString(fontRendererObj, "Discord: " + DISCORD,
                                        width / 2, height / 2, 0xFFFFFFFF);
                                super.drawScreen(x, y, partialTicks);
                            }
                        });
                    }
                }
                break;
            default:
                break;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && heroW > 0
                && mouseX >= heroX && mouseX <= heroX + heroW
                && mouseY >= heroY + 35 && mouseY <= heroY + heroH - 8) {
            dragging = true;
            lastX = mouseX;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long elapsed) {
        if (dragging) {
            yaw += (mouseX - lastX) * 0.75F;
            lastX = mouseX;
        }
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

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
