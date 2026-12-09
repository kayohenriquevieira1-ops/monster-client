package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

/** Botão arredondado roxo, com área de toque grande. */
public class MonsterButton extends GuiButton {

    public MonsterButton(int id, int x, int y, int w, int h, String text) {
        super(id, x, y, w, h, text);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;

        int border = !this.enabled ? 0xFF2A2238 : this.hovered ? UiUtil.PURPLE_LIGHT : 0xFF4C3A78;
        int fill = !this.enabled ? 0xFF1A1426 : this.hovered ? 0xFF7C3AED : 0xDD1C1230;
        UiUtil.roundedRect(this.xPosition, this.yPosition, this.width, this.height, 6, border);
        UiUtil.roundedRect(this.xPosition + 1, this.yPosition + 1, this.width - 2, this.height - 2, 5, fill);

        FontRenderer fr = mc.fontRendererObj;
        String text = fr.trimStringToWidth(this.displayString, this.width - 8);
        int color = this.enabled ? UiUtil.WHITE : 0xFF8A80A8;
        fr.drawStringWithShadow(text,
                this.xPosition + (this.width - fr.getStringWidth(text)) / 2f,
                this.yPosition + (this.height - 8) / 2f, color);
    }
}
