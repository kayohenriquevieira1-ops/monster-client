package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Render Boost: water, lava and fire stop animating. Compass and clock keep working. */
@Mixin(TextureMap.class)
public abstract class MixinTextureMapBoost {
    @Shadow @Final private List<TextureAtlasSprite> listAnimatedSprites;

    @Inject(method = "updateAnimations", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$freezeAnimations(CallbackInfo ci) {
        if (!ClientConfig.isEnabled("Render Boost")
                || ClientConfig.getSetting("Render Boost", "Animacoes", 0) != 0) return;
        GlStateManager.bindTexture(((TextureMap) (Object) this).getGlTextureId());
        for (TextureAtlasSprite sprite : listAnimatedSprites) {
            String name = sprite.getIconName();
            if (name.endsWith("/compass") || name.endsWith("/clock")) sprite.updateAnimation();
        }
        ci.cancel();
    }
}
