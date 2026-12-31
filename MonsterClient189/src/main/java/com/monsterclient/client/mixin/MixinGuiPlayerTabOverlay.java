package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientBadgeRenderer;
import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.ClientUserManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiPlayerTabOverlay.class)
public abstract class MixinGuiPlayerTabOverlay {
    /**
     * drawPing runs once per player and receives its NetworkPlayerInfo, so this
     * works even when the server adds ranks or team prefixes to the name.
     */
    @Inject(method = "drawPing", at = @At("HEAD"), require = 0)
    private void monster$drawTabBadge(int width, int x, int y, NetworkPlayerInfo info, CallbackInfo ci) {
        if (!ClientConfig.isEnabled("Client Badge") || info.getGameProfile().getName() == null
                || !ClientUserManager.isActive(info.getGameProfile().getName())) return;
        Minecraft mc = Minecraft.getMinecraft();
        // Same condition vanilla uses to decide whether heads are drawn.
        boolean heads = mc.isIntegratedServerRunning()
                || mc.getNetHandler().getNetworkManager().getIsencrypted();
        String name = ((GuiPlayerTabOverlay) (Object) this).getPlayerName(info);
        int badgeX = x + (heads ? 9 : 0) + mc.fontRendererObj.getStringWidth(name) + 1;
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.color(1F, 1F, 1F, 1F);
        ClientBadgeRenderer.draw(badgeX, y, 8);
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    /** Widens each TAB cell (vanilla padding 13) so the badge never covers the ping bars. */
    @ModifyConstant(method = "renderPlayerlist", constant = @Constant(intValue = 13), require = 0)
    private int monster$makeRoomForBadge(int padding) {
        return ClientConfig.isEnabled("Client Badge") ? padding + 9 : padding;
    }
}
