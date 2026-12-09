package com.monsterclient;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import org.lwjgl.opengl.Display;

import java.io.IOException;
import java.util.Random;

/**
 * Menu inicial exclusivo: fundo (padrão ou personalizado) com movimento leve, botões minimalistas
 * na esquerda, cartão do jogador, versão e atalhos.
 */
public class MonsterMainMenu extends GuiScreen {

    private static final int PARTICLES = 28;
    private final float[] px = new float[PARTICLES];
    private final float[] py = new float[PARTICLES];
    private final float[] ps = new float[PARTICLES];
    private final float[] pv = new float[PARTICLES];
    private boolean seeded;

    private int left, titleY, cardX, cardW;
    private boolean showCard;

    @Override
    public void initGui() {
        if (!seeded) {
            Random r = new Random();
            for (int i = 0; i < PARTICLES; i++) {
                px[i] = r.nextFloat();
                py[i] = r.nextFloat();
                ps[i] = 1f + r.nextInt(2);
                pv[i] = 0.0005f + r.nextFloat() * 0.0011f;
            }
            seeded = true;
        }
        this.buttonList.clear();

        left = Math.max(14, (int) (this.width * 0.06f));
        titleY = Math.max(10, (int) (this.height * 0.10f));
        int bw = Math.min(190, this.width - left * 2);
        int bh = 22;
        int y0 = titleY + 58;
        int step = 25;
        if (y0 + 5 * step > this.height - 24) {
            step = Math.max(bh, (this.height - 24 - y0) / 5);
        }

        this.buttonList.add(new MinimalButton(1, left, y0, bw, bh, "home", "Um jogador"));
        this.buttonList.add(new MinimalButton(2, left, y0 + step, bw, bh, "list", "Servidores"));
        this.buttonList.add(new MinimalButton(3, left, y0 + 2 * step, bw, bh, "gear", "Configurações"));
        this.buttonList.add(new MinimalButton(4, left, y0 + 3 * step, bw, bh, "wrench", "Opções do jogo"));
        this.buttonList.add(new MinimalButton(5, left, y0 + 4 * step, bw, bh, "close", "Sair"));

        // atalhos no canto inferior direito
        int sq = 24;
        int sx = this.width - 14 - 3 * sq - 2 * 4;
        int sy = this.height - 14 - sq;
        this.buttonList.add(new MinimalButton(11, sx, sy, sq, sq, "bolt", ""));
        this.buttonList.add(new MinimalButton(12, sx + sq + 4, sy, sq, sq, "monitor", ""));
        this.buttonList.add(new MinimalButton(13, sx + 2 * (sq + 4), sy, sq, sq, "gear", ""));

        cardW = 160;
        cardX = this.width - 14 - cardW;
        showCard = cardX > left + bw + 30;
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1:
                this.mc.displayGuiScreen(new GuiSelectWorld(this));
                break;
            case 2:
                this.mc.displayGuiScreen(new MonsterServerScreen(this));
                break;
            case 3:
            case 13:
                this.mc.displayGuiScreen(new MonsterSettingsScreen(this));
                break;
            case 4:
                this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
                break;
            case 5:
                this.mc.shutdown();
                break;
            case 11:
                this.mc.displayGuiScreen(new MonsterSettingsScreen(this, 4));
                break;
            case 12:
                this.mc.displayGuiScreen(new MonsterHudEditor(this));
                break;
            default:
                break;
        }
    }

    private static int lerp(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return 0xFF000000 | ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        MenuBackground.draw(this.mc, this.width, this.height, Settings.menuAnim, 120);

        if (Settings.menuParticles) {
            for (int i = 0; i < PARTICLES; i++) {
                if (Settings.menuAnim) {
                    py[i] -= pv[i];
                    if (py[i] < -0.02f) py[i] = 1.02f;
                }
                int sz = (int) ps[i];
                int ax = (int) (px[i] * this.width);
                int ay = (int) (py[i] * this.height);
                drawRect(ax, ay, ax + sz, ay + sz, 0x558B5CF6);
            }
        }

        // logo
        float pulse = Settings.menuAnim ? 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 700.0) : 0.5f;
        UiUtil.image("crown", left, titleY, 26, 26, 0xFFFFFFFF);
        UiUtil.drawScaled("MONSTER ", left + 32, titleY + 3, 2.2f, UiUtil.WHITE);
        float w1 = this.mc.fontRendererObj.getStringWidth("MONSTER ") * 2.2f;
        UiUtil.drawScaled("CLIENT", left + 32 + w1, titleY + 3, 2.2f, lerp(0x8B5CF6, 0xC4B5FD, pulse));
        UiUtil.drawScaled("PvP  |  Performance  |  Dominação", left + 2, titleY + 33, 0.85f, UiUtil.GRAY);

        super.drawScreen(mouseX, mouseY, partialTicks);

        // cartão do jogador
        if (showCard) {
            String name = this.mc.getSession().getUsername();
            UiUtil.panel(cardX, 14, cardW, 50, 6, 0xFF4C3A78, 0xCC0F0820);
            UiUtil.roundedRect(cardX + 8, 22, 34, 34, 6, 0xFF6D28D9);
            String letter = name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            UiUtil.drawCenteredScaled(letter, cardX + 25, 31, 2f, UiUtil.WHITE);
            this.mc.fontRendererObj.drawStringWithShadow(this.mc.fontRendererObj.trimStringToWidth(name == null ? "Jogador" : name, cardW - 58),
                    cardX + 50, 24, UiUtil.WHITE);
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
            long max = rt.maxMemory() / 1048576L;
            UiUtil.drawScaled(net.minecraft.client.Minecraft.getDebugFPS() + " FPS", cardX + 50, 36, 0.85f, UiUtil.PURPLE_LIGHT);
            UiUtil.drawScaled("RAM " + used + "/" + max + " MB", cardX + 50, 46, 0.85f, UiUtil.GRAY);
        }

        // versão
        UiUtil.drawScaled("Monster Client v" + MonsterClient.VERSION + "  -  Minecraft 1.8.9", left, this.height - 14, 0.85f, UiUtil.GRAY);

        // limite de FPS do menu (só vale abaixo do limite de 30 que o próprio jogo já usa nos menus)
        if (Settings.menuFps < 30) {
            Display.sync(Settings.menuFps);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        // sem fechar com ESC no menu inicial
    }
}
