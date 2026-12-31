package com.monsterclient.ui.lobby;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** The logged account's full player model, with skin and cape, without a world or entity. */
public final class MenuCharacter {
    private String loadedFor;
    private ResourceLocation skin, cape;
    private boolean slim;
    private ModelPlayer classicModel, slimModel;

    void load() {
        Minecraft mc = Minecraft.getMinecraft();
        GameProfile profile = mc.getSession().getProfile();
        final String name = mc.getSession().getUsername();
        if (name.equals(loadedFor)) return;
        loadedFor = name;

        UUID id = profile.getId() != null ? profile.getId()
                : UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        skin = DefaultPlayerSkin.getDefaultSkin(id);
        cape = null;
        slim = "slim".equals(DefaultPlayerSkin.getSkinType(id));

        // Offline accounts keep the default skin.
        if (profile.getId() == null) return;
        mc.getSkinManager().loadProfileTextures(profile, new SkinManager.SkinAvailableCallback() {
            @Override
            public void skinAvailable(MinecraftProfileTexture.Type type, ResourceLocation location,
                                      MinecraftProfileTexture texture) {
                if (!name.equals(loadedFor)) return;
                if (type == MinecraftProfileTexture.Type.SKIN) {
                    skin = location;
                    slim = "slim".equals(texture.getMetadata("model"));
                } else if (type == MinecraftProfileTexture.Type.CAPE) {
                    cape = location;
                }
            }
        }, false);
    }

    /** Front view of the head, including the hat layer, in GUI coordinates. */
    public void drawHead(float x, float y, float size) {
        if (skin == null) return;
        Minecraft.getMinecraft().getTextureManager().bindTexture(skin);
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        headQuad(x, y, size, 8 / 64F);
        headQuad(x, y, size, 40 / 64F);
    }

    private static void headQuad(float x, float y, float size, float u) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(x, y + size, 0).tex(u, 16 / 64F).endVertex();
        buffer.pos(x + size, y + size, 0).tex(u + 8 / 64F, 16 / 64F).endVertex();
        buffer.pos(x + size, y, 0).tex(u + 8 / 64F, 8 / 64F).endVertex();
        buffer.pos(x, y, 0).tex(u, 8 / 64F).endVertex();
        tessellator.draw();
    }

    /** World space, feet at the origin, facing positive Z. */
    void drawBody(float time) {
        if (classicModel == null) {
            classicModel = new ModelPlayer(0.0F, false);
            slimModel = new ModelPlayer(0.0F, true);
            classicModel.isChild = false;
            slimModel.isChild = false;
        }
        ModelPlayer model = slim ? slimModel : classicModel;
        pose(model, time);
        shadow();

        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.disableCull();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        // Model space has Y pointing down and its feet 1.5 units below the origin.
        // Same transform as the vanilla entity renderer, turned slightly to the side.
        GlStateManager.rotate(168.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.translate(0.0F, -1.501F, 0.0F);

        float unit = 0.0625F;
        mc.getTextureManager().bindTexture(skin);
        model.bipedHead.render(unit);
        model.bipedBody.render(unit);
        model.bipedRightArm.render(unit);
        model.bipedLeftArm.render(unit);
        model.bipedRightLeg.render(unit);
        model.bipedLeftLeg.render(unit);
        model.bipedHeadwear.render(unit);
        model.bipedBodyWear.render(unit);
        model.bipedRightArmwear.render(unit);
        model.bipedLeftArmwear.render(unit);
        model.bipedRightLegwear.render(unit);
        model.bipedLeftLegwear.render(unit);

        if (cape != null && mc.gameSettings.getModelParts().contains(EnumPlayerModelParts.CAPE)) {
            mc.getTextureManager().bindTexture(cape);
            GlStateManager.translate(0.0F, 0.0F, 0.125F);
            GlStateManager.rotate(6.0F + (float) Math.sin(time * 1.3F) * 1.5F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            model.renderCape(unit);
        }

        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    /** Gentle breathing: small arm sway and head movement. */
    private static void pose(ModelPlayer model, float time) {
        float sway = 0.05F + (float) Math.sin(time * 1.4F) * 0.025F;
        model.bipedRightArm.rotateAngleZ = sway;
        model.bipedLeftArm.rotateAngleZ = -sway;
        model.bipedHead.rotateAngleY = (float) Math.sin(time * 0.35F) * 0.12F;
        ModelBase.copyModelAngles(model.bipedHead, model.bipedHeadwear);
        ModelBase.copyModelAngles(model.bipedRightArm, model.bipedRightArmwear);
        ModelBase.copyModelAngles(model.bipedLeftArm, model.bipedLeftArmwear);
    }

    private static void shadow() {
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.color(0, 0, 0, 0.35F);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        buffer.pos(0, 0.01, 0).endVertex();
        for (int i = 0; i <= 24; i++) {
            double angle = Math.PI * 2 * i / 24;
            buffer.pos(Math.cos(angle) * 0.55, 0.01, Math.sin(angle) * 0.4).endVertex();
        }
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
    }
}
