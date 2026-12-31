package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Render Boost: skips the detailed model of far chests, signs, heads and similar blocks. */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityDispatcherBoost {
    @Inject(method = "renderTileEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$cullTileEntities(TileEntity tile, float partialTicks, int destroyStage,
            CallbackInfo ci) {
        // Beacon beams are meant to be seen from far away.
        if (tile instanceof TileEntityBeacon || !ClientConfig.isEnabled("Render Boost")
                || ClientConfig.getSetting("Render Boost", "Blocos", 0) != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.getDistanceSq(tile.getPos()) > 40.0D * 40.0D) ci.cancel();
    }
}
