package com.monsterclient;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

/**
 * Tela com lista rolável. Funciona com toque: arrastar rola a lista,
 * um toque rápido (sem arrastar) clica no item.
 */
public abstract class MonsterScrollScreen extends GuiScreen {

    protected int listTop = 42;
    protected int listBottom = 200;
    protected float scroll = 0f;

    private boolean pressed;
    private boolean dragged;
    private int pressY;
    private float scrollAtPress;

    protected abstract int contentHeight();

    /** Desenha o conteúdo. "top" é o Y onde o conteúdo começa (já com a rolagem). */
    protected abstract void drawContent(int mouseX, int mouseY, int top);

    protected abstract void contentClicked(int mouseX, int mouseY, int top);

    protected void drawHeader(int mouseX, int mouseY) { }

    protected void clampScroll() {
        float max = Math.max(0, contentHeight() - (listBottom - listTop));
        if (scroll > max) scroll = max;
        if (scroll < 0) scroll = 0;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        MenuBackground.draw(this.mc, this.width, this.height, false, 200);
        drawHeader(mouseX, mouseY);
        clampScroll();

        ScaledResolution sr = new ScaledResolution(this.mc);
        int f = sr.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(0, (this.height - listBottom) * f, this.width * f, (listBottom - listTop) * f);
        drawContent(mouseX, mouseY, listTop - (int) scroll);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int view = listBottom - listTop;
        int total = contentHeight();
        if (total > view) {
            int bar = Math.max(16, view * view / total);
            float max = total - view;
            int by = listTop + (int) ((view - bar) * (scroll / max));
            UiUtil.roundedRect(this.width - 5, by, 3, bar, 1, UiUtil.PURPLE);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 0 && mouseY >= listTop && mouseY < listBottom) {
            pressed = true;
            dragged = false;
            pressY = mouseY;
            scrollAtPress = scroll;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (pressed) {
            int d = pressY - mouseY;
            if (Math.abs(d) > 4) dragged = true;
            if (dragged) {
                scroll = scrollAtPress + d;
                clampScroll();
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (pressed && state == 0) {
            if (!dragged && mouseY >= listTop && mouseY < listBottom) {
                contentClicked(mouseX, mouseY, listTop - (int) scroll);
            }
            pressed = false;
            dragged = false;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll -= Math.signum(wheel) * 20f;
            clampScroll();
        }
    }
}
