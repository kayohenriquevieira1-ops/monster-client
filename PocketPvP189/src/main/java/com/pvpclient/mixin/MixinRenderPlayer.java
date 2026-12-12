package com.pvpclient.mixin;
import com.monsterclient.cosmetics.LayerMonsterCosmetics;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer {
 @Shadow public abstract boolean addLayer(LayerRenderer layer);
 @Inject(method="<init>",at=@At("RETURN"))
 private void monsterclient$addCosmetics(CallbackInfo ci){addLayer(new LayerMonsterCosmetics((RenderPlayer)(Object)this));}
}