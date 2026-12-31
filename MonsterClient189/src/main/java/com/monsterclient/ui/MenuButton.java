package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

/** Flat menu button with an optional icon and a short hover fade. */
final class MenuButton extends GuiButton {
    static final int GHOST = 0, TAB = 1, PRIMARY = 2;

    private final ResourceLocation icon;
    private final int style;
    private float hover;
    boolean selected;

    MenuButton(int id, float x, float y, float w, float h, String text, String iconName, int style) {
        super(id, Math.round(x), Math.round(y), Math.round(w), Math.round(h), text);
        this.icon = iconName == null ? null
                : new ResourceLocation("monsterclient", "textures/menu/icons/" + iconName + ".png");
        this.style = style;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        hovered = enabled && mouseX >= xPosition && mouseY >= yPosition
                && mouseX < xPosition + width && mouseY < yPosition + height;
        hover += ((hovered ? 1.0F : 0.0F) - hover) * 0.25F;

        if (style == PRIMARY) {
            RenderUtils.roundedRect(xPosition, yPosition, width, height, 5, enabled ? 0xFF7E22CE : 0x80333340);
            if (enabled) RenderUtils.roundedRect(xPosition, yPosition, width, height, 5, alpha(hover, 0xA855F7));
        } else if (style == TAB) {
            RenderUtils.roundedRect(xPosition, yPosition, width, height, 4, selected ? 0xCC7E22CE : 0x28FFFFFF);
        }
        if (style != PRIMARY && hover > 0.02F) {
            RenderUtils.roundedRect(xPosition, yPosition, width, height, 4, alpha(hover * 0.3F, 0xA855F7));
        }

        float size = style == PRIMARY ? 10.0F : 8.0F;
        int color = enabled ? 0xFFF4F0FA : 0xFF8A8694;
        float textWidth = displayString.isEmpty() ? 0 : MenuFont.width(displayString, size);
        float iconSize = icon == null ? 0 : 9.0F;
        float gap = icon != null && textWidth > 0 ? 3.0F : 0.0F;
        float x = xPosition + (width - textWidth - iconSize - gap) / 2.0F;
        if (icon != null) {
            MenuRender.texture(icon, x, yPosition + (height - iconSize) / 2.0F, iconSize, iconSize, 0, 0, 1, 1,
                    hovered ? 0xFFA855F7 : color);
        }
        if (textWidth > 0) {
            MenuFont.draw(displayString, x + iconSize + gap, yPosition + (height - size * 1.3F) / 2.0F, size, color);
        }
    }

    private static int alpha(float amount, int rgb) {
        return ((int) (255 * Math.max(0, Math.min(1, amount))) << 24) | rgb;
    }
}
