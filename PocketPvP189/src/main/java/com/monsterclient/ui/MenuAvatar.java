package com.monsterclient.ui;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.util.ResourceLocation;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Shows the logged account's skin without needing a world or a player entity. */
final class MenuAvatar {
    private static String loadedFor;
    private static ResourceLocation skin;
    private static boolean slim;
    private static ModelPlayer classicModel, slimModel;

    private MenuAvatar() {}

    static void load() {
        Minecraft mc = Minecraft.getMinecraft();
        GameProfile profile = mc.getSession().getProfile();
        final String name = mc.getSession().getUsername();
        if (name.equals(loadedFor)) return;
        loadedFor = name;

        UUID id = profile.getId() != null ? profile.getId()
                : UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        skin = DefaultPlayerSkin.getDefaultSkin(id);
        slim = "slim".equals(DefaultPlayerSkin.getSkinType(id));

        // Offline accounts keep the default skin.
        if (profile.getId() == null) return;
        mc.getSkinManager().loadProfileTextures(profile, new SkinManager.SkinAvailableCallback() {
            @Override
            public void skinAvailable(MinecraftProfileTexture.Type type, ResourceLocation location,
                                      MinecraftProfileTexture texture) {
                if (type == MinecraftProfileTexture.Type.SKIN && name.equals(loadedFor)) {
                    skin = location;
                    slim = "slim".equals(texture.getMetadata("model"));
                }
            }
        }, false);
    }

    /** Front view of the head, including the hat layer. */
    static void drawHead(float x, float y, float size) {
        MenuRender.texture(skin, x, y, size, size, 8 / 64F, 8 / 64F, 16 / 64F, 16 / 64F, 0xFFFFFFFF);
        MenuRender.texture(skin, x, y, size, size, 40 / 64F, 8 / 64F, 48 / 64F, 16 / 64F, 0xFFFFFFFF);
    }

    /** Full body standing at feetY. The model is two blocks tall, so height = 2 * scale. */
    static void drawBody(float centerX, float feetY, float scale, float yaw) {
        if (classicModel == null) {
            classicModel = new ModelPlayer(0.0F, false);
            slimModel = new ModelPlayer(0.0F, true);
            classicModel.isChild = false;
            slimModel.isChild = false;
        }
        ModelPlayer model = slim ? slimModel : classicModel;
        Minecraft.getMinecraft().getTextureManager().bindTexture(skin);

        GlStateManager.pushMatrix();
        GlStateManager.enableDepth();
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        // Model space has Y pointing down, like the GUI. Its feet are 1.5 units below the origin.
        GlStateManager.translate(centerX, feetY - 1.5F * scale, 100.0F);
        GlStateManager.scale(-scale, scale, scale);
        GlStateManager.rotate(180.0F + yaw, 0.0F, 1.0F, 0.0F);

        float unit = 0.0625F;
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

        GlStateManager.enableCull();
        GlStateManager.disableDepth();
        GlStateManager.popMatrix();
    }
}
