package com.pvpclient.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "startGame", at = @At("HEAD"))
    private void pocketpvp$onStartGame(CallbackInfo callbackInfo) {
        System.out.println("[POCKETPVP-MIXIN] Mixins aplicados com sucesso! Minecraft.startGame foi interceptado.");
    }
}
