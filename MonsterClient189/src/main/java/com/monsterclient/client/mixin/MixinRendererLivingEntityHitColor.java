package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.nio.FloatBuffer;

/**
 * Hit Color. While an entity is hurt, vanilla always writes red into the overlay buffer and
 * ignores getColorMultiplier, so the color is replaced right before it is sent to OpenGL.
 */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntityHitColor {
    private static final int[] COLORS = {0xFF3B3B, 0xFF9B35, 0xB44CFF, 0x35D9FF, 0x35E879, 0xFFFFFF};

    @Redirect(method = "setBrightness",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTexEnv(IILjava/nio/FloatBuffer;)V",
                    remap = false),
            require = 0)
    private void monster$hitColor(int target, int name, FloatBuffer buffer,
            EntityLivingBase entity, float partialTicks, boolean combineTextures) {
        if (ClientConfig.isEnabled("Hit Color") && (entity.hurtTime > 0 || entity.deathTime > 0)) {
            int choice = ClientConfig.getSetting("Hit Color", "Cor", 0);
            int rgb = COLORS[Math.max(0, Math.min(COLORS.length - 1, choice))];
            int position = buffer.position();
            buffer.put(position, ((rgb >> 16) & 255) / 255.0F);
            buffer.put(position + 1, ((rgb >> 8) & 255) / 255.0F);
            buffer.put(position + 2, (rgb & 255) / 255.0F);
            buffer.put(position + 3, 0.45F);
        }
        GL11.glTexEnv(target, name, buffer);
    }
}
