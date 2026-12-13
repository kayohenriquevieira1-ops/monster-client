package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.FreeLookController;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Startup diagnostic and hold-to-activate Freelook polling. */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "startGame", at = @At("HEAD"))
    private void pocketpvp$onStartGame(CallbackInfo ci) {
        System.out.println("[POCKETPVP-MIXIN] Minecraft.startGame interceptado.");
    }

    @Inject(method = "runTick()V", at = @At("HEAD"))
    private void pocketpvp$updateFreelook(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        int key = ClientConfig.getModuleKey("Freelook");
        boolean held = key > 0 && Keyboard.isKeyDown(key)
                && ClientConfig.isEnabled("Freelook");
        FreeLookController.setActive(mc, held);
    }
}
