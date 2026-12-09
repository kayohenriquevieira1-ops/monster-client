package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

/** Botão minimalista: sem borda, só um destaque lateral ao tocar. Texto vazio = botão só com ícone. */
public class MinimalButton extends GuiButton {

    private final String icon;

    public MinimalButton(int id, int x, int y, int w, int h, String icon, String text) {
        super(id, x, y, w, h, text);
        this.icon = icon;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
        boolean iconOnly = this.displayString == null || this.displayString.isEmpty();

        int bg = this.hovered ? 0x663B1D7A : 0x33000000;
        Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, bg);
        if (this.hovered) {
            Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + 2, this.yPosition + this.height, UiUtil.PURPLE_LIGHT);
        }
        int tint = this.hovered ? UiUtil.WHITE : UiUtil.PURPLE_LIGHT;
        if (iconOnly) {
            UiUtil.icon(icon, this.xPosition + (this.width - 12) / 2, this.yPosition + (this.height - 12) / 2, 12, tint);
        } else {
            UiUtil.icon(icon, this.xPosition + 8, this.yPosition + (this.height - 12) / 2, 12, tint);
            String t = mc.fontRendererObj.trimStringToWidth(this.displayString, this.width - 30);
            mc.fontRendererObj.drawStringWithShadow(t, this.xPosition + 26, this.yPosition + (this.height - 8) / 2f,
                    this.hovered ? UiUtil.WHITE : 0xFFE5DEFF);
        }
    }
}
