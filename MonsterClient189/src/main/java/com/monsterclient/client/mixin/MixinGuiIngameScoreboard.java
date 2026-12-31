package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.ScoreObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the vanilla sidebar while the movable one is on, so it is not drawn twice. */
@Mixin(GuiIngame.class)
public abstract class MixinGuiIngameScoreboard {
    @Inject(method = "renderScoreboard", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$hideVanillaSidebar(ScoreObjective objective, ScaledResolution resolution, CallbackInfo ci) {
        if (ClientConfig.isEnabled("Scoreboard")) ci.cancel();
    }
}
