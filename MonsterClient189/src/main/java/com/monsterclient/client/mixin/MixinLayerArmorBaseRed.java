package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.7 red armor. When the armor layer asks to combine textures, the game draws it with the
 * same damage overlay as the body. Setting a GL color does not work: the layer overwrites it.
 */
@Mixin(LayerArmorBase.class)
public abstract class MixinLayerArmorBaseRed {
    @Inject(method = "shouldCombineTextures()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void monsterclient$redArmor(CallbackInfoReturnable<Boolean> cir) {
        if (ClientConfig.isEnabled("1.7 Animations") && ClientConfig.isAnimationEnabled("redArmor")) {
            cir.setReturnValue(true);
        }
    }

    /** Same hook by its SRG name, in case the refmap misses this interface method. */
    @Inject(method = "func_177142_b()Z", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void monsterclient$redArmorSrg(CallbackInfoReturnable<Boolean> cir) {
        monsterclient$redArmor(cir);
    }
}
