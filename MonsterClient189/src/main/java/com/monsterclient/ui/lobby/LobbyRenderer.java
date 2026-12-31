package com.monsterclient.ui.lobby;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

import java.nio.FloatBuffer;
import java.util.Map;

/**
 * Draws the menu lobby: sky, far blocks, blur, near blocks and the character. The geometry is
 * compiled once into display lists (supported by vanilla and by GL4ES) and freed with release().
 */
public final class LobbyRenderer {
    private static final int FAR_Z = -9;
    private static final float FOV = 50.0F;
    private static final float FOG_R = 0.23F, FOG_G = 0.13F, FOG_B = 0.34F;

    private static final FloatBuffer FOG_COLOR = BufferUtils.createFloatBuffer(16);
    static {
        FOG_COLOR.put(FOG_R).put(FOG_G).put(FOG_B).put(1.0F).flip();
    }

    private final MenuCharacter character = new MenuCharacter();
    private final MenuBlur blur = new MenuBlur();
    /** far solid, far translucent, near solid, near translucent. */
    private int lists;
    private DynamicTexture lightmap;
    private boolean failed;
    private long start;

    public MenuCharacter character() { return character; }

    /** screenX/screenY: GUI point where the character's chest stays while the camera turns. */
    public void render(int width, int height, float screenX, float screenY) {
        character.load();
        sky(width, height);
        if (failed) return;
        try {
            if (lists == 0) build();
            if (start == 0L) start = Minecraft.getSystemTime();
            float time = (Minecraft.getSystemTime() - start) / 1000.0F;
            float yaw = (float) Math.sin(time * 0.16F) * 14.0F;
            float pitch = 6.0F + (float) Math.sin(time * 0.11F) * 1.2F;
            // The character is 2 blocks tall and covers 58% of the screen height.
            float distance = 2.0F / (0.58F * 2.0F * (float) Math.tan(Math.toRadians(FOV / 2)));
            float shiftX = 2.0F * screenX / width - 1.0F;
            float shiftY = 1.0F - 2.0F * screenY / height;

            begin3d(shiftX, shiftY, distance, yaw, pitch);
            try { blocks(0); } finally { end3d(); }
            blur.apply(width, height);
            begin3d(shiftX, shiftY, distance, yaw, pitch);
            try {
                blocks(2);
                character.drawBody(time);
            } finally {
                end3d();
            }
        } catch (RuntimeException e) {
            failed = true;
            System.err.println("[MONSTERCLIENT] Cena 3D do menu desativada: " + e);
            e.printStackTrace();
        }
    }

    private static void sky(int width, int height) {
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();
        GlStateManager.shadeModel(7425);
        float[][] stops = {{0, 0.03F, 0.02F, 0.08F}, {0.3F, 0.10F, 0.06F, 0.20F},
                {0.52F, FOG_R, FOG_G, FOG_B}, {1, 0.04F, 0.02F, 0.08F}};
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < stops.length - 1; i++) {
            float[] a = stops[i], b = stops[i + 1];
            buffer.pos(0, b[0] * height, 0).color(b[1], b[2], b[3], 1).endVertex();
            buffer.pos(width, b[0] * height, 0).color(b[1], b[2], b[3], 1).endVertex();
            buffer.pos(width, a[0] * height, 0).color(a[1], a[2], a[3], 1).endVertex();
            buffer.pos(0, a[0] * height, 0).color(a[1], a[2], a[3], 1).endVertex();
        }
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void begin3d(float shiftX, float shiftY, float distance, float yaw, float pitch) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        // Lens shift: moves the whole image, so the orbit keeps the character in place.
        GlStateManager.translate(shiftX, shiftY, 0.0F);
        Project.gluPerspective(FOV, mc.displayWidth / (float) mc.displayHeight, 0.1F, 120.0F);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -distance);
        GlStateManager.rotate(pitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, -1.0F, 0.0F);
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void end3d() {
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.popMatrix();
    }

    private void blocks(int first) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);

        GL11.glFog(GL11.GL_FOG_COLOR, FOG_COLOR);
        GlStateManager.setFog(GL11.GL_LINEAR);
        GlStateManager.setFogStart(10.0F);
        GlStateManager.setFogEnd(48.0F);
        GlStateManager.enableFog();
        lightmap(true);
        GlStateManager.shadeModel(7425);
        GlStateManager.disableLighting();
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.5F);
        GlStateManager.disableBlend();
        GlStateManager.callList(lists + first);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.depthMask(false);
        GlStateManager.callList(lists + first + 1);
        GlStateManager.depthMask(true);

        GlStateManager.shadeModel(7424);
        lightmap(false);
        GlStateManager.disableFog();
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
    }

    private void lightmap(boolean on) {
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.matrixMode(GL11.GL_TEXTURE);
        GlStateManager.loadIdentity();
        if (on) {
            GlStateManager.scale(0.00390625F, 0.00390625F, 0.00390625F);
            GlStateManager.translate(8.0F, 8.0F, 8.0F);
            GlStateManager.bindTexture(lightmap.getGlTextureId());
            GlStateManager.enableTexture2D();
        } else {
            GlStateManager.disableTexture2D();
        }
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    /** Dusk: violet light from the sky and warm light from lamps. */
    private void buildLightmap() {
        lightmap = new DynamicTexture(16, 16);
        int[] data = lightmap.getTextureData();
        for (int sky = 0; sky < 16; sky++) {
            for (int block = 0; block < 16; block++) {
                float s = sky / 15.0F;
                float b = (float) Math.pow(block / 15.0F, 1.6);
                int r = channel(0.10F + 0.48F * s + 0.75F * b);
                int g = channel(0.08F + 0.40F * s + 0.52F * b);
                int bl = channel(0.16F + 0.66F * s + 0.28F * b);
                data[sky * 16 + block] = 0xFF000000 | r << 16 | g << 8 | bl;
            }
        }
        lightmap.updateDynamicTexture();
        GlStateManager.bindTexture(lightmap.getGlTextureId());
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 33071);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 33071);
    }

    private static int channel(float value) { return (int) (Math.min(1.0F, value) * 255.0F); }

    private void build() {
        buildLightmap();
        LobbyWorld world = new LobbyWorld();
        BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
        lists = GLAllocation.generateDisplayLists(4);
        Tessellator tessellator = new Tessellator(2097152);
        for (int i = 0; i < 4; i++) {
            boolean far = i < 2;
            boolean translucent = i % 2 == 1;
            WorldRenderer buffer = tessellator.getWorldRenderer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
            for (Map.Entry<BlockPos, IBlockState> entry : world.blocks.entrySet()) {
                BlockPos pos = entry.getKey();
                IBlockState state = entry.getValue();
                if (pos.getZ() < FAR_Z != far) continue;
                if ((state.getBlock().getBlockLayer() == EnumWorldBlockLayer.TRANSLUCENT) != translucent) continue;
                dispatcher.renderBlock(state, pos, world, buffer);
            }
            GL11.glNewList(lists + i, GL11.GL_COMPILE);
            tessellator.draw();
            GL11.glEndList();
        }
    }

    public void release() {
        if (lists != 0) GLAllocation.deleteDisplayLists(lists, 4);
        if (lightmap != null) lightmap.deleteGlTexture();
        blur.release();
        lists = 0;
        lightmap = null;
    }
}
