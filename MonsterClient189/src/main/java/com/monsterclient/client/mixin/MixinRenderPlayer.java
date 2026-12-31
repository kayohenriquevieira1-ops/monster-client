package com.monsterclient.client.mixin;

import com.monsterclient.cosmetics.LayerMonsterCosmetics;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.model.ModelBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds Monster cosmetics to the inherited living-entity render layer list.
 * In 1.8.9 addLayer is declared by RendererLivingEntity, not RenderPlayer.
 */
@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer extends RendererLivingEntity {

    protected MixinRenderPlayer() {
        super(null, (ModelBase) null, 0.0F);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/client/renderer/entity/RenderManager;Z)V",
        at = @At("RETURN")
    )
    private void monsterclient$addCosmetics(RenderManager renderManager, boolean smallArms, CallbackInfo ci) {
        this.addLayer(new LayerMonsterCosmetics((RenderPlayer) (Object) this));
    }
}
