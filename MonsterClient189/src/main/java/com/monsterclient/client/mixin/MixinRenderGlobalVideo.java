package com.monsterclient.client.mixin;

import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sky rendering is owned by RenderGlobal in Minecraft 1.8.9, not EntityRenderer. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobalVideo {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$disableSky(WorldRenderer worldRenderer, float partialTicks, boolean renderSun, CallbackInfo ci) {
        if (!MonsterVideoConfig.sky) ci.cancel();
    }
}
