package com.pvpclient.mixin;

import com.pvpclient.core.ClientConfig;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps multiplayer Time Changer client-side and stable by ignoring server
 * time corrections while the visual time override is active.
 */
@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient {
    @Inject(method = "handleTimeUpdate", at = @At("HEAD"), cancellable = true)
    private void pocketpvp$keepLocalTime(S03PacketTimeUpdate packet, CallbackInfo callbackInfo) {
        if (ClientConfig.isEnabled("Time Changer")) {
            callbackInfo.cancel();
        }
    }
}
