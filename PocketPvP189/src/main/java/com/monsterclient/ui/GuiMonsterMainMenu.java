package com.monsterclient.ui;

import com.pvpclient.Brand;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;

import java.io.IOException;

/**
 * PocketPvP main menu. Navigation is kept in one left rail; the world artwork
 * receives a slow parallax drift to avoid the former static, cluttered layout.
 */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private static final String SKIN_PAGE = "https://www.minecraft.net/msaprofile/mygames/editskin";
    private static final ResourceLocation BACKGROUND = new ResourceLocation("monsterclient", "textures/menu/background.png");
    private static final ResourceLocation LOGO = new ResourceLocation("monsterclient", "textures/menu/logo.png");
    private static ServerData lastServer;
    private float scale;
    private long openedAt;
    private int panelX, panelY, panelW, panelH;

    private int s(float value) { return Math.max(1, Math.round(value * scale)); }

    @Override
    public void initGui() {
        buttonList.clear();
        scale = Math.max(0.78F, Math.min(width / 600.0F, height / 300.0F));
        openedAt = System.currentTimeMillis();
        if (mc.getCurrentServerData() != null) lastServer = mc.getCurrentServerData();

        panelX = s(12);
        panelY = s(10);
        panelW = Math.min(s(190), width - s(24));
        panelH = Math.min(height - s(20), s(250));

        int x = panelX + s(10);
        int w = panelW - s(20);
        int y = panelY + s(49);
        int h = s(27);
        int gap = s(5);

        buttonList.add(new RailButton(0, x, y, w, h, "Singleplayer", scale, false));
        buttonList.add(new RailButton(1, x, y += h + gap, w, h, "Multiplayer", scale, true));
        buttonList.add(new RailButton(4, x, y += h + gap, w, h, "Continuar jogando", scale, false));
        buttonList.add(new RailButton(2, x, y += h + gap, w, h, "Opções", scale, false));

        y += h + s(12);
        buttonList.add(new RailButton(10, x, y, w, h, "Configurações", scale, false));
        buttonList.add(new RailButton(11, x, y += h + gap, w, h, "OptiFine", scale, false));
        buttonList.add(new RailButton(12, x, y += h + gap, w, h, "Discord", scale, false));
        buttonList.add(new RailButton(13, x, y += h + gap, w, h, "Novidades", scale, false));

        buttonList.add(new RailButton(30, x, panelY + panelH - s(29), w, s(20),
                mc.getSession().getUsername(), scale, false));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (mc.getCurrentServerData() != null) lastServer = mc.getCurrentServerData();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawAnimatedBackground();
        // Keep the artwork visible; only the left navigation receives a dark surface.
        RenderUtils.roundedRect(panelX, panelY, panelW, panelH, s(9), 0xC90B0814);
        RenderUtils.border(panelX, panelY, panelW, panelH, 1, 0x776F35A2);
        MenuRender.texture(LOGO, panelX + s(12), panelY + s(8), panelW - s(24), s(30),
                0, 0, 1, 1, 0xFFFFFFFF);
        fontRendererObj.drawString("POCKETPVP  /  1.8.9", panelX + s(12), panelY + s(39), 0xFFCDA9F0);

        String serverLabel = lastServer == null ? "Nenhum servidor recente"
                : trim(lastServer.serverName, 25);
        fontRendererObj.drawString(serverLabel, panelX + s(12), panelY + panelH - s(42), 0xFFBDA8D0);

        super.drawScreen(mouseX, mouseY, partialTicks);
        fontRendererObj.drawString(Brand.NAME + "  0.3.8", s(8), height - s(10), 0xBFFFFFFF);
    }

    private String trim(String value, int max) {
        if (value == null) return "Último servidor";
        return value.length() <= max ? value : value.substring(0, Math.max(1, max - 3)) + "...";
    }

    private void drawAnimatedBackground() {
        // Slow UV drift creates a restrained moving panorama from the existing artwork.
        float elapsed = (System.currentTimeMillis() - openedAt) / 1000.0F;
        float drift = (float) (Math.sin(elapsed * 0.12F) * 0.012F);
        MenuRender.texture(BACKGROUND, 0, 0, width, height,
                0.015F + drift, 0, 0.985F + drift, 1, 0xFFFFFFFF);
        RenderUtils.rect(0, 0, width, height, 0x2605000D);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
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
            case 30:
                try { Sys.openURL(SKIN_PAGE); } catch (Throwable ignored) { mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); }
                break;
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
