package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.NameBadge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity {
    @Shadow
    protected abstract boolean canRenderName(EntityLivingBase entity);

    @Inject(method = "canRenderName", at = @At("HEAD"), cancellable = true)
    private void monsterclient$showOwnNameInThirdPerson(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (ClientConfig.isEnabled("Client Badge") && entity != null && entity == mc.thePlayer
                && mc.gameSettings != null && mc.gameSettings.thirdPersonView != 0
                && Minecraft.isGuiEnabled() && !entity.isInvisible()
                && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Sneaking players have their name drawn here, lower than usual. The badge is drawn with
     * the matrix that just drew the name, so it can never drift away from it.
     */
    @Inject(method = "renderName", require = 0, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private void monsterclient$badgeOnSneakingName(EntityLivingBase entity, double x, double y, double z,
            CallbackInfo ci) {
        NameBadge.draw(entity, entity.getDisplayName().getFormattedText(), 0.45F);
    }
}
