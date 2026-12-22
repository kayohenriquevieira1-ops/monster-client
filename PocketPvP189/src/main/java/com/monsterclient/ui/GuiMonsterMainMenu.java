package com.monsterclient.ui;

import com.pvpclient.Brand;
import net.minecraft.client.gui.*;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;

import java.io.IOException;

/**
 * PocketPvP main menu: cinematic background, functional navigation, player avatar
 * and compact panels. Existing Forge screens are reused wherever available.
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
    private int sideX, sideY, sideW, sideH;

    private int s(float value) { return Math.max(1, Math.round(value * scale)); }

    @Override
    public void initGui() {
        buttonList.clear();
        scale = Math.max(0.72F, Math.min(width / 585.0F, height / 270.0F));
        MenuAvatar.load();

        sideX = s(8);
        sideY = Math.max(s(38), height / 2 - s(105));
        sideW = s(126);
        sideH = Math.min(height - sideY - s(8), s(210));

        String[] names = {"Configuracoes", "Cosmeticos", "Replays", "Loja Pocket", "Skins",
                "Texture Studio", "Passe de Batalha", "Missoes", "Novidades", "Redes Sociais"};
        for (int i = 0; i < names.length; i++) {
            int rowH = Math.max(s(18), sideH / names.length);
            buttonList.add(new SideButton(10 + i, sideX + s(4), sideY + s(4) + i * rowH,
                    sideW - s(8), rowH - s(2), names[i], scale));
        }

        int centerX = Math.round(width * 0.54F);
        int buttonW = Math.min(s(150), Math.max(s(104), width / 4));
        int buttonH = s(23);
        int startY = height / 2 - s(35);
        buttonList.add(new MenuButton(0, centerX - buttonW / 2, startY, buttonW, buttonH, "singleplayer", scale, false));
        buttonList.add(new MenuButton(1, centerX - buttonW / 2, startY + s(28), buttonW, buttonH, "multiplayer", scale, true));
        buttonList.add(new MenuButton(2, centerX - buttonW / 2, startY + s(56), buttonW, buttonH, "options", scale, false));

        String name = mc.getSession().getUsername();
        chipH = s(21);
        chipW = s(31) + fontRendererObj.getStringWidth(name);
        chipX = width - chipW - s(10);
        chipY = s(7);
        buttonList.add(new SideButton(30, chipX, chipY, chipW, chipH, name, scale));
        buttonList.add(new SideButton(31, chipX - s(32), chipY, s(28), chipH, "Natal", scale));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackground();
        MenuSnow.draw(width, height);

        // Subtle dark veil improves contrast without hiding the Minecraft scenery.
        RenderUtils.rect(0, 0, width, height, 0x2605000D);
        RenderUtils.roundedRect(sideX, sideY, sideW, sideH, s(7), 0xC9100B19);
        RenderUtils.border(sideX, sideY, sideW, sideH, 1, 0x665E2690);

        MenuRender.texture(LOGO, s(18), s(8), s(116), s(29), 0, 0, 1, 1, 0xFFFFFFFF);
        fontRendererObj.drawString("POCKETPVP  /  1.8.9", sideX + s(5), sideY - s(12), 0xFFE0C5FF);

        // Player preview remains the real logged-in Minecraft skin.
        MenuAvatar.drawBody(Math.round(width * 0.84F), height - s(24), 68.0F * scale, yaw);

        RenderUtils.roundedRect(width - s(158), height - s(22), s(148), s(14), s(5), 0xA9100B19);
        fontRendererObj.drawString(Brand.NAME + "  0.3.7", s(10), height - s(10), 0xFFD6B8F2);
        super.drawScreen(mouseX, mouseY, partialTicks);

        float head = 13.0F * scale;
        MenuAvatar.drawHead(chipX + 5.0F * scale, chipY + (chipH - head) / 2.0F, head);
        fontRendererObj.drawStringWithShadow(mc.getSession().getUsername(),
                chipX + s(23), chipY + (chipH - 8) / 2 + 1, 0xFFFFFFFF);
    }

    private void drawBackground() {
        float screen = width / (float) Math.max(1, height);
        float u = screen < 2.0F ? (1.0F - screen / 2.0F) / 2.0F : 0.0F;
        MenuRender.texture(BACKGROUND, 0, 0, width, height, u, 0, 1.0F - u, 1, 0xFFFFFFFF);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 1: mc.displayGuiScreen(new MonsterMultiplayer(this)); break;
            case 2: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 30:
                try { Sys.openURL(SKIN_PAGE); } catch (Throwable ignored) { mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); }
                break;
            case 31: showInfo("PocketPvP", "Edicao especial de Natal"); break;
            case 10: mc.displayGuiScreen(new ClickGuiScreen()); break;
            case 11: mc.displayGuiScreen(new CosmeticsScreen()); break;
            case 12: showInfo("Replays", "O sistema de replays ainda nao esta disponivel nesta versao."); break;
            case 13: showInfo("Loja Pocket", "A loja sera conectada quando o servico estiver disponivel."); break;
            case 14:
                try { Sys.openURL(SKIN_PAGE); } catch (Throwable ignored) { showInfo("Skins", "Abra o perfil Minecraft para alterar sua skin."); }
                break;
            case 15: showInfo("Texture Studio", "O editor de texturas ainda nao esta disponivel nesta versao."); break;
            case 16: showInfo("Passe de Batalha", "O passe de batalha ainda nao esta disponivel nesta versao."); break;
            case 17: showInfo("Missoes", "As missoes ainda nao estao disponiveis nesta versao."); break;
            case 18: showInfo("Novidades", "Acompanhe as atualizacoes do PocketPvP no Discord."); break;
            case 19:
                try { Sys.openURL(DISCORD); } catch (Throwable ignored) { showInfo("Discord", DISCORD); }
                break;
            default: break;
        }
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

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && mouseX >= width * 0.76F && mouseX <= width * 0.93F
                && mouseY >= height * 0.30F && mouseY <= height - s(8)) {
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

    @Override protected void mouseReleased(int x, int y, int state) { dragging = false; super.mouseReleased(x, y, state); }
    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException { if (keyCode != 1) super.keyTyped(typedChar, keyCode); }
    @Override public boolean doesGuiPauseGame() { return false; }

    private static final class SideButton extends GuiButton {
        private final float uiScale;
        private float hover;
        SideButton(int id, int x, int y, int w, int h, String label, float scale) {
            super(id, x, y, w, h, label);
            this.uiScale = scale;
        }
        @Override public void drawButton(net.minecraft.client.Minecraft mc, int mx, int my) {
            if (!visible) return;
            hovered = mx >= xPosition && my >= yPosition && mx < xPosition + width && my < yPosition + height;
            hover += ((hovered ? 1.0F : 0.0F) - hover) * 0.35F;
            int bg = hovered ? 0xB34A176B : 0x35251A32;
            RenderUtils.roundedRect(xPosition, yPosition, width, height, Math.max(2, 4 * uiScale), bg);
            if (hover > 0.02F) RenderUtils.roundedRect(xPosition, yPosition, width, height,
                    Math.max(2, 4 * uiScale), ((int)(0x55 * hover) << 24) | 0xA855F7);
            mc.fontRendererObj.drawString(displayString, xPosition + Math.round(7 * uiScale),
                    yPosition + (height - 8) / 2, 0xFFF5EDFF);
        }
    }
}
