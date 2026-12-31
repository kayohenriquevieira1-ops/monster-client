package com.monsterclient.ui;

import com.pvpclient.Brand;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;

import java.io.IOException;

/** PocketPvP main menu with a compact left rail and separate account/player areas. */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private static final String SKIN_PAGE = "https://www.minecraft.net/msaprofile/mygames/editskin";
    private static final ResourceLocation BACKGROUND = new ResourceLocation("monsterclient", "textures/menu/background.png");
    private static final ResourceLocation LOGO = new ResourceLocation("monsterclient", "textures/menu/logo.png");
    private static ServerData lastServer;
    private int panelX, panelY, panelW, panelH, avatarX, avatarFeetY;
    private float ui;
    private long openedAt;

    private int s(float value) { return Math.max(1, Math.round(value * ui)); }

    @Override public void initGui() {
        buttonList.clear();
        ui = Math.max(0.82F, Math.min(1.18F, Math.min(width / 1280.0F, height / 700.0F)));
        openedAt = System.currentTimeMillis();
        if (mc.getCurrentServerData() != null) lastServer = mc.getCurrentServerData();

        panelX = s(18);
        panelY = s(16);
        panelW = s(244);
        panelH = height - s(32);

        int x = panelX + s(14);
        int w = panelW - s(28);
        int h = s(34);
        int gap = s(8);
        int y = panelY + s(62);

        // Primary game navigation.
        buttonList.add(new RailButton(0, x, y, w, h, "Singleplayer", ui, false));
        y += h + gap;
        buttonList.add(new RailButton(1, x, y, w, h, "Multiplayer", ui, true));
        y += h + gap;
        buttonList.add(new RailButton(4, x, y, w, h, "Continuar jogando", ui, false));
        y += h + gap;
        buttonList.add(new RailButton(2, x, y, w, h, "Opções", ui, false));

        // Utility links stay in a separate, compact group below the game actions.
        y += h + s(22);
        int smallH = s(30);
        buttonList.add(new RailButton(10, x, y, w, smallH, "Configurações", ui, false));
        y += smallH + s(6);
        buttonList.add(new RailButton(11, x, y, w, smallH, "OptiFine", ui, false));
        y += smallH + s(6);
        buttonList.add(new RailButton(12, x, y, w, smallH, "Discord", ui, false));
        y += smallH + s(6);
        buttonList.add(new RailButton(13, x, y, w, smallH, "Novidades", ui, false));

        avatarX = width - s(150);
        avatarFeetY = height - s(48);
        MenuAvatar.load();
    }

    @Override public void updateScreen() {
        super.updateScreen();
        if (mc.getCurrentServerData() != null) lastServer = mc.getCurrentServerData();
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawAnimatedBackground();

        // Left rail: no controls are placed over the centre of the panorama.
        RenderUtils.roundedRect(panelX, panelY, panelW, panelH, s(12), 0xC90A0712);
        RenderUtils.border(panelX, panelY, panelW, panelH, 1, 0x776F35A2);
        MenuRender.texture(LOGO, panelX + s(18), panelY + s(15), panelW - s(36), s(34),
                0, 0, 1, 1, 0xFFFFFFFF);
        fontRendererObj.drawString("POCKETPVP  /  1.8.9", panelX + s(18), panelY + s(52), 0xFFCDA9F0);
        String serverLabel = lastServer == null ? "Nenhum servidor recente" : trim(lastServer.serverName, 25);
        fontRendererObj.drawString(serverLabel, panelX + s(16), panelY + panelH - s(18), 0xFFBDA8D0);

        // Account identity is intentionally isolated in the upper-right corner.
        int profileW = s(176), profileH = s(42);
        int profileX = width - profileW - s(18), profileY = s(16);
        RenderUtils.roundedRect(profileX, profileY, profileW, profileH, s(9), 0xA90B0814);
        MenuAvatar.drawHead(profileX + s(8), profileY + s(7), s(28));
        fontRendererObj.drawString(trim(mc.getSession().getUsername(), 16),
                profileX + s(44), profileY + s(17), 0xFFF4EAFE);

        // Player preview is inset from both edges, raised slightly from the bottom.
        MenuAvatar.drawBody(avatarX, avatarFeetY, s(76), -12.0F);

        super.drawScreen(mouseX, mouseY, partialTicks);
        fontRendererObj.drawString(Brand.NAME + "  0.3.8", s(8), height - s(10), 0xBFFFFFFF);
    }

    private String trim(String value, int max) {
        if (value == null) return "Último servidor";
        return value.length() <= max ? value : value.substring(0, Math.max(1, max - 3)) + "...";
    }

    /**
     * Slow camera-like horizontal/vertical drift with a gentle breathing zoom.
     * This animates the supplied panorama artwork; it does not claim to render
     * the live world of a multiplayer server.
     */
    private void drawAnimatedBackground() {
        float t = (System.currentTimeMillis() - openedAt) / 1000.0F;
        float driftX = (float) (Math.sin(t * 0.10F) * 0.055F);
        float driftY = (float) (Math.cos(t * 0.075F) * 0.018F);
        float zoom = 0.018F + (float) (Math.sin(t * 0.08F) * 0.008F);
        MenuRender.texture(BACKGROUND, 0, 0, width, height,
                0.02F + driftX, 0.02F + driftY, 0.98F + driftX, 0.98F + driftY, 0xFFFFFFFF);
        RenderUtils.rect(0, 0, width, height, 0x2605000D);
        // Moving light haze adds depth without covering the server scene.
        float hazeX = width * (0.50F + (float)Math.sin(t * 0.055F) * 0.12F);
        RenderUtils.roundedRect(hazeX - width * 0.18F, height * 0.18F,
                width * 0.36F, height * 0.54F, width * 0.12F, 0x100F48A0);
    }

    @Override protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 1: mc.displayGuiScreen(new MonsterMultiplayer(this)); break;
            case 2: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 4:
                if (lastServer != null) mc.displayGuiScreen(new GuiConnecting(this, mc, lastServer));
                else mc.displayGuiScreen(new MonsterMultiplayer(this));
                break;
            case 10: mc.displayGuiScreen(new ClickGuiScreen()); break;
            case 11: openOptiFine(); break;
            case 12:
                try { Sys.openURL(DISCORD); } catch (Throwable ignored) { showInfo("Discord", DISCORD); }
                break;
            case 13: showInfo("Novidades", "Acompanhe as atualizações do PocketPvP no Discord."); break;
            default: break;
        }
    }

    private void openOptiFine() {
        try { Sys.openURL("https://optifine.net/downloads"); }
        catch (Throwable ignored) { showInfo("OptiFine 1.8.9", "Acesse https://optifine.net/downloads."); }
    }

    private void showInfo(final String title, final String message) {
        mc.displayGuiScreen(new GuiScreen() {
            @Override public void drawScreen(int x, int y, float partialTicks) {
                drawDefaultBackground();
                RenderUtils.panel(width / 2 - s(135), height / 2 - s(48), s(270), s(96));
                drawCenteredString(fontRendererObj, title, width / 2, height / 2 - s(30), 0xFFE4C7FF);
                drawCenteredString(fontRendererObj, message, width / 2, height / 2 - s(5), 0xFFFFFFFF);
                drawCenteredString(fontRendererObj, "Clique para voltar", width / 2, height / 2 + s(27), 0xFFB58ACF);
                super.drawScreen(x, y, partialTicks);
            }
            @Override protected void mouseClicked(int x, int y, int button) throws IOException { mc.displayGuiScreen(GuiMonsterMainMenu.this); }
            @Override protected void keyTyped(char c, int key) throws IOException { mc.displayGuiScreen(GuiMonsterMainMenu.this); }
            @Override public boolean doesGuiPauseGame() { return false; }
        });
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode != 1) super.keyTyped(typedChar, keyCode);
    }
    @Override public boolean doesGuiPauseGame() { return false; }

    private static final class RailButton extends GuiButton {
        private final float uiScale;
        private final boolean primary;
        private float hover;
        RailButton(int id, int x, int y, int w, int h, String label, float scale, boolean primary) {
            super(id, x, y, w, h, label);
            this.uiScale = scale;
            this.primary = primary;
        }
        @Override public void drawButton(net.minecraft.client.Minecraft mc, int mx, int my) {
            if (!visible) return;
            hovered = mx >= xPosition && my >= yPosition && mx < xPosition + width && my < yPosition + height;
            hover += ((hovered ? 1.0F : 0.0F) - hover) * 0.28F;
            int base = primary ? 0xE38D32D5 : 0x54251A32;
            RenderUtils.roundedRect(xPosition, yPosition, width, height, Math.max(2, 5 * uiScale), base);
            if (hover > 0.01F) RenderUtils.roundedRect(xPosition, yPosition, width, height,
                    Math.max(2, 5 * uiScale), ((int)(0x50 * hover) << 24) | 0xA855F7);
            mc.fontRendererObj.drawString(displayString, xPosition + Math.round(10 * uiScale),
                    yPosition + (height - 8) / 2, 0xFFF7F0FF);
        }
    }
}
