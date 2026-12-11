package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Configurable hurt tint using the renderer's native color-multiplier hook. */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntityHitColor {
    @Inject(method = "getColorMultiplier", at = @At("HEAD"), cancellable = true, require = 0)
    private void pocketpvp$editableHitColor(EntityLivingBase entity, float brightness, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (!ClientConfig.isEnabled("Hit Color") || entity == null || entity.hurtTime <= 0) return;

        int choice = ClientConfig.getSetting("Hit Color", "Cor", 0);
        int rgb;
        switch (choice) {
            case 1: rgb = 0xFF9B35; break;
            case 2: rgb = 0xB44CFF; break;
            case 3: rgb = 0x35D9FF; break;
            case 4: rgb = 0x35E879; break;
            case 5: rgb = 0xFFFFFF; break;
            default: rgb = 0xFF3B3B; break;
        }
        cir.setReturnValue(0x66000000 | rgb);
    }
}
