package com.monsterclient.client.mixin;

import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public abstract class MixinEffectRendererVideo {
    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void monsterclient$particleLimit(EntityFX effect, CallbackInfo ci) {
        MonsterVideoConfig.ParticleMode mode = MonsterVideoConfig.renderParticles;
        if (mode == MonsterVideoConfig.ParticleMode.OFF) { ci.cancel(); return; }
        if (mode == MonsterVideoConfig.ParticleMode.MINIMAL && (effect.getFXLayer() != 0 || (effect.hashCode() & 3) != 0)) {
            ci.cancel();
        } else if (mode == MonsterVideoConfig.ParticleMode.DECREASED && (effect.hashCode() & 1) == 0) {
            ci.cancel();
        }
    }
}
