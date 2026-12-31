package com.monsterclient.cosmetics;

import com.monsterclient.cosmetics.models.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

/** Renders the six cosmetic slots using shared base textures and per-variant tint. */
public final class LayerMonsterCosmetics implements LayerRenderer<EntityPlayer> {
    private static ResourceLocation tex(String slot) {
        return new ResourceLocation("monsterclient", "textures/cosmetics/" + slot + ".png");
    }

    private final CosmeticModel[] models = {
        new ModelCosmeticCape(), new ModelCosmeticWings(), new ModelCosmeticBandana(),
        new ModelCosmeticHalo(), new ModelCosmeticHorns(), new ModelCosmeticEars()
    };
    private static final String[] NAMES = {"cape", "wings", "bandana", "halo", "horns", "ears"};
    private final RenderPlayer renderer;

    public LayerMonsterCosmetics(RenderPlayer renderer) { this.renderer = renderer; }

    private static int[] tint(String variant, String slot) {
        String v = variant == null ? "" : variant.toLowerCase(java.util.Locale.ROOT);
        if (v.contains("dark_monster")) return new int[]{105, 35, 160};
        if (v.contains("dragon_purple")) return new int[]{145, 65, 235};
        if (v.contains("black_band")) return new int[]{45, 40, 55};
        if ("halo".equals(slot)) return new int[]{220, 180, 255};
        if ("horns".equals(slot) || "ears".equals(slot)) return new int[]{170, 90, 220};
        // Unknown non-empty IDs remain renderable with a stable color derived from their ID.
        int hash = v.hashCode();
        return new int[]{100 + (hash & 0x5F), 70 + ((hash >> 8) & 0x5F), 130 + ((hash >> 16) & 0x7F)};
    }

    @Override
    public void doRenderLayer(EntityPlayer player, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (player == null || player.isInvisible()) return;
        CosmeticManager.PlayerCosmetics cosmetics = CosmeticManager.getCosmetics(player);
        if (cosmetics == null || !cosmetics.hasAny()) return;

        String[] values = {cosmetics.cape, cosmetics.wings, cosmetics.bandana,
                cosmetics.halo, cosmetics.horns, cosmetics.ears};
        GlStateManager.pushMatrix();
        try {
            if (player.isSneaking()) GlStateManager.translate(0.0F, 0.2F, 0.0F);
            for (int i = 0; i < models.length; i++) {
                String variant = values[i];
                if (variant == null || variant.trim().isEmpty()) continue;
                int[] color = tint(variant, NAMES[i]);
                GlStateManager.pushMatrix();
                try {
                    // Every slot has a bundled base PNG; variant IDs never become file paths.
                    Minecraft.getMinecraft().getTextureManager().bindTexture(tex(NAMES[i]));
                    GlStateManager.color(color[0] / 255.0F, color[1] / 255.0F, color[2] / 255.0F, 1.0F);
                    models[i].render(player, limbSwing, limbSwingAmount, ageInTicks,
                            netHeadYaw, headPitch, scale);
                } catch (Throwable error) {
                    System.err.println("[MONSTER-COSMETICS] Falha ao renderizar " + NAMES[i]
                            + " (" + variant + "): " + error.getClass().getSimpleName());
                } finally {
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                }
            }
        } finally {
            GlStateManager.popMatrix();
        }
    }

    @Override public boolean shouldCombineTextures() { return false; }
}
