package com.monsterclient.client.mixin;

import com.monsterclient.client.core.NameBadge;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Standing players: the badge is drawn right after the solid pass of the nickname. */
@Mixin(Render.class)
public abstract class MixinRenderName {
    @Inject(method = "renderLivingLabel", require = 0, at = @At(value = "INVOKE", ordinal = 1,
            shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private void monsterclient$badgeOnName(Entity entity, String text, double x, double y, double z,
            int maxDistance, CallbackInfo ci) {
        NameBadge.draw(entity, text, 1.0F);
    }
}
