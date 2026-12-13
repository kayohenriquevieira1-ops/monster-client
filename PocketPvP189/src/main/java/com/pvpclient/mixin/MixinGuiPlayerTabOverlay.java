package com.pvpclient.mixin;

import com.pvpclient.core.ClientBadgeRenderer;
import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.ClientUserManager;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiPlayerTabOverlay.class)
public abstract class MixinGuiPlayerTabOverlay {
    @Redirect(
        method = "renderPlayerlist",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I")
    )
    private int pocketpvp$drawBadgeBesideTabName(FontRenderer font, String text, float x, float y, int color) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("Client Badge") && text != null && mc.getNetHandler() != null) {
            String plain = net.minecraft.util.StringUtils.stripControlCodes(text);
            NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(plain);
            if (info != null && ClientUserManager.isActive(info.getGameProfile().getName())) {
                GlStateManager.disableLighting();
                GlStateManager.enableBlend();
                GlStateManager.color(1F, 1F, 1F, 1F);
                ClientBadgeRenderer.draw((int)x - 9, (int)y, 8);
                GlStateManager.color(1F, 1F, 1F, 1F);
                GlStateManager.disableBlend();
            }
        }
        return font.drawStringWithShadow(text, x, y, color);
    }
}
