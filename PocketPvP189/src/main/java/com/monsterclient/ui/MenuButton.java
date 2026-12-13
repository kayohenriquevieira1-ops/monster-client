package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

/** Translucent main menu button whose label is a texture (smooth font). */
public class MenuButton extends GuiButton {
    private final ResourceLocation label;
    private final float scale;
    private final boolean primary;
    private float hover;

    public MenuButton(int id, int x, int y, int w, int h, String labelName, float scale, boolean primary) {
        super(id, x, y, w, h, "");
        this.label = labelName == null ? null
                : new ResourceLocation("monsterclient", "textures/menu/label_" + labelName + ".png");
        this.scale = scale;
        this.primary = primary;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        hovered = mouseX >= xPosition && mouseY >= yPosition
                && mouseX < xPosition + width && mouseY < yPosition + height;
        hover += ((hovered ? 1.0F : 0.0F) - hover) * 0.3F;
        float radius = 4.0F * scale;
        RenderUtils.roundedRect(xPosition, yPosition, width, height, radius, primary ? 0x99D9A0FF : 0x33FFFFFF);
        RenderUtils.roundedRect(xPosition + 0.5F, yPosition + 0.5F, width - 1, height - 1, radius - 0.5F,
                primary ? 0xF29238DC : 0xB0100A1C);
        if (hover > 0.02F) {
            RenderUtils.roundedRect(xPosition, yPosition, width, height, radius, ((int) (0x40 * hover) << 24) | 0xC27BFF);
        }
        if (label != null) {
            // Label textures are 512x64 and represent 128x16 design units.
            float w = 128.0F * scale, h = 16.0F * scale;
            MenuRender.texture(label, xPosition + (width - w) / 2.0F, yPosition + (height - h) / 2.0F,
                    w, h, 0, 0, 1, 1, 0xFFFFFFFF);
        }
    }
}
