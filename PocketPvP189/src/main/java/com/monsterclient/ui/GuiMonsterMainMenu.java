package com.monsterclient.ui;

import com.pvpclient.Brand;
import net.minecraft.client.gui.*;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;

import java.io.IOException;

/**
 * Christmas main menu. Native GuiButtons preserve mouse/touch navigation.
 * Positions are written for a 585x270 screen and scaled to fit any other size.
 */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private static final String SKIN_PAGE = "https://www.minecraft.net/msaprofile/mygames/editskin";
    private static final ResourceLocation BACKGROUND = new ResourceLocation("monsterclient", "textures/menu/background.png");
    private static final ResourceLocation LOGO = new ResourceLocation("monsterclient", "textures/menu/logo.png");

    private float scale;
    private float yaw = -18.0F;
    private boolean dragging;
    private int lastX;
    private int chipX, chipY, chipW, chipH;

    /** Horizontal design position, measured from the center of the screen. */
    private int cx(float designX) { return Math.round(width / 2.0F + (designX - 292.5F) * scale); }
    private int cy(float designY) { return Math.round(height / 2.0F + (designY - 135.0F) * scale); }
    private int s(float value) { return Math.round(value * scale); }

    @Override
    public void initGui() {
        buttonList.clear();
        scale = Math.min(width / 585.0F, height / 270.0F);
        MenuAvatar.load();

        buttonList.add(new MenuButton(0, cx(217.5F), cy(111), s(150), s(22), "singleplayer", scale, false));
        buttonList.add(new MenuButton(1, cx(217.5F), cy(137), s(150), s(22), "multiplayer", scale, true));
        buttonList.add(new MenuButton(2, cx(217.5F), cy(163), s(150), s(22), "modules", scale, false));
        buttonList.add(new MenuButton(3, cx(217.5F), cy(190), s(48), s(17), "options", scale, false));
        buttonList.add(new MenuButton(6, cx(268.5F), cy(190), s(48), s(17), "discord", scale, false));
        buttonList.add(new MenuButton(5, cx(319.5F), cy(190), s(48), s(17), "language", scale, false));
        buttonList.add(new MenuButton(4, width - s(49), height - s(23), s(39), s(15), "quit", scale, false));

        // Account chip in the top-right corner; tapping it opens the skin page.
        String name = mc.getSession().getUsername();
        chipH = s(20);
        chipW = s(31) + fontRendererObj.getStringWidth(name);
        chipX = width - chipW - s(10);
        chipY = s(9);
        buttonList.add(new MenuButton(7, chipX, chipY, chipW, chipH, null, scale, false));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackground();
        MenuSnow.draw(width, height);
        MenuRender.texture(LOGO, cx(164.5F), cy(34), s(256), s(64), 0, 0, 1, 1, 0xFFFFFFFF);

        MenuAvatar.drawBody(cx(485), cy(238), 64.0F * scale, yaw);
        super.drawScreen(mouseX, mouseY, partialTicks);

        float head = 13.0F * scale;
        MenuAvatar.drawHead(chipX + 5.0F * scale, chipY + (chipH - head) / 2.0F, head);
        fontRendererObj.drawStringWithShadow(mc.getSession().getUsername(), chipX + s(23), chipY + (chipH - 8) / 2 + 1, 0xFFFFFFFF);
        fontRendererObj.drawString(Brand.NAME + " 0.3.5", 10, height - 14, 0xFF2E2560);
    }

    /** Fills the screen with the 2:1 artwork, cropping the excess. */
    private void drawBackground() {
        float screen = width / (float) height;
        float u = screen < 2.0F ? (1.0F - screen / 2.0F) / 2.0F : 0.0F;
        float v = screen > 2.0F ? 1.0F - 2.0F / screen : 0.0F;
        // Crop only the sky on wide screens, so the snow ground stays visible.
        MenuRender.texture(BACKGROUND, 0, 0, width, height, u, v, 1.0F - u, 1.0F, 0xFFFFFFFF);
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
                try { Sys.openURL(SKIN_PAGE); }
                catch (Throwable ignored) { mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); }
                break;
            default: break;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && mouseX >= cx(440) && mouseX <= cx(530) && mouseY >= cy(100) && mouseY <= cy(245)) {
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