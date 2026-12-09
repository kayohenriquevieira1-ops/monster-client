package com.monsterclient.mixin;

import com.monsterclient.MonsterClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "startGame()V", at = @At("TAIL"))
    private void monsterclient$initialize(CallbackInfo ci) {
        MonsterClient.initialize((Minecraft) (Object) this);
    }
}
