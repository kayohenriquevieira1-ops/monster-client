package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Render Boost: water, lava and fire textures stop being re-uploaded every tick. */
@Mixin(TextureMap.class)
public abstract class MixinTextureMapBoost {
    @Inject(method = "updateAnimations", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$freezeAnimations(CallbackInfo ci) {
        if (ClientConfig.isEnabled("Render Boost")
                && ClientConfig.getSetting("Render Boost", "Animacoes", 0) == 0) ci.cancel();
    }
}
