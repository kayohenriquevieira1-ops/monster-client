package com.pvpclient.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;

/** Startup diagnostic only. The Forge GuiOpenEvent owns main-menu replacement. */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "startGame", at = @At("HEAD"))
    private void pocketpvp$onStartGame(CallbackInfo ci) {
        System.out.println("[POCKETPVP-MIXIN] Minecraft.startGame interceptado.");
    }
}
