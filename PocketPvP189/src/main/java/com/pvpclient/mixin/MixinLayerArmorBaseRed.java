package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LayerArmorBase.class)
public abstract class MixinLayerArmorBaseRed {
    @Inject(method = "shouldCombineTextures()Z", at = @At("RETURN"),
            cancellable = true, require = 0)
    private void pocketpvp$redArmorOnHurt(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("1.7 Animations")
                && ClientConfig.isAnimationEnabled("Armadura vermelha")
                && mc != null && mc.thePlayer != null && mc.thePlayer.hurtTime > 0) {
            cir.setReturnValue(true);
        }
    }
}
