package com.pvpclient.mixin;

import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererVideo {
    /** Prevents the rain/snow pass entirely when Weather is disabled. */
    @Inject(method = "renderRainSnow", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableWeather(float partialTicks, int pass, CallbackInfo ci) {
        if (!MonsterVideoConfig.weather) ci.cancel();
    }

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableSky(float partialTicks, int pass, CallbackInfo ci) {
        if (!MonsterVideoConfig.sky) ci.cancel();
    }

    /** Vanilla setupFog has the same descriptor in 1.8.9 MCP and SRG mappings. */
    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableFog(int mode, float partialTicks, CallbackInfo ci) {
        if (!MonsterVideoConfig.fog) {
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_FOG);
            ci.cancel();
        }
    }
}
