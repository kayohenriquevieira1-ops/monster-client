package com.monsterclient.client.mixin;

import com.monsterclient.client.MonsterClientMod;
import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Depois que o servidor atualiza a hora, reaplica a hora visual escolhida. */
@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient {
    @Inject(method = "handleTimeUpdate", at = @At("RETURN"))
    private void monsterclient$keepLocalTime(S03PacketTimeUpdate packet, CallbackInfo callbackInfo) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != null && ClientConfig.isEnabled("Time Changer")) {
            mc.theWorld.setWorldTime(MonsterClientMod.timeChangerTarget());
        }
    }
}
