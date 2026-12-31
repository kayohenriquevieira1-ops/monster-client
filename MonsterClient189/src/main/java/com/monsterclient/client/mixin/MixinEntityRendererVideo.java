package com.monsterclient.client.mixin;

import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererVideo {
    /** Prevents the rain/snow pass entirely when Weather is disabled. */
    @Inject(method = "renderRainSnow", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableWeather(float partialTicks, CallbackInfo ci) {
        if (!MonsterVideoConfig.weather) ci.cancel();
    }

    /** Removes distance fog only. Water, lava and blindness keep their vanilla fog. */
    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableFog(int mode, float partialTicks, CallbackInfo ci) {
        if (MonsterVideoConfig.fog) return;
        Entity view = Minecraft.getMinecraft().getRenderViewEntity();
        if (view == null || view.isInsideOfMaterial(Material.water) || view.isInsideOfMaterial(Material.lava)
                || view instanceof EntityLivingBase && ((EntityLivingBase) view).isPotionActive(Potion.blindness)) return;
        // GlStateManager keeps its cache in sync, so fog comes back when needed.
        GlStateManager.disableFog();
        ci.cancel();
    }
}
