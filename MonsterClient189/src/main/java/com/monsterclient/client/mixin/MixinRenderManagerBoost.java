package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityXPOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Render Boost: skips far dropped items, XP orbs and item frames. Players are never hidden. */
@Mixin(RenderManager.class)
public abstract class MixinRenderManagerBoost {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$cullSmallEntities(Entity entity, ICamera camera, double camX, double camY,
            double camZ, CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof EntityItem || entity instanceof EntityXPOrb
                || entity instanceof EntityItemFrame)) return;
        if (!ClientConfig.isEnabled("Render Boost")
                || ClientConfig.getSetting("Render Boost", "Itens", 0) != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.getDistanceSqToEntity(entity) > 32.0D * 32.0D) {
            cir.setReturnValue(false);
        }
    }
}
