package com.monsterclient.ui;

import org.lwjgl.opengl.GL11;

/**
 * Lightweight, world-independent Minecraft-proportioned avatar used in the menu.
 * Kept as simple cuboids so it renders reliably on Forge/Pojav without a world.
 */
public final class DummyPlayer {
    private DummyPlayer() {}

    public static void render(float yaw, boolean cape, boolean wings, boolean bandana) {
        GL11.glPushMatrix();
        GL11.glRotatef(18.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);

        // Cape sits behind the body and stays inside the player's silhouette.
        if (cape) box(-0.25F, -0.34F, -0.205F, 0.50F, 0.78F, 0.055F, 0xFF35104F);

        // Slim shoulder accents, not oversized wings.
        if (wings) {
            box(-0.39F, -0.13F, -0.13F, 0.12F, 0.48F, 0.16F, 0xFF7626B8);
            box(0.27F, -0.13F, -0.13F, 0.12F, 0.48F, 0.16F, 0xFF7626B8);
        }

        // Legs and boots: equal size and aligned directly under the torso.
        box(-0.23F, -0.98F, -0.115F, 0.21F, 0.68F, 0.23F, 0xFF292536);
        box(0.02F, -0.98F, -0.115F, 0.21F, 0.68F, 0.23F, 0xFF292536);
        box(-0.23F, -1.02F, -0.145F, 0.21F, 0.13F, 0.28F, 0xFF17131F);
        box(0.02F, -1.02F, -0.145F, 0.21F, 0.13F, 0.28F, 0xFF17131F);

        // Jacket torso.
        box(-0.25F, -0.30F, -0.13F, 0.50F, 0.68F, 0.27F, 0xFF241331);
        box(-0.045F, -0.29F, 0.142F, 0.09F, 0.55F, 0.012F, 0xFF9D35E8);

        // Arms are mirrored and connect to the shoulders.
        box(-0.40F, -0.28F, -0.115F, 0.14F, 0.63F, 0.23F, 0xFF7626B8);
        box(0.26F, -0.28F, -0.115F, 0.14F, 0.63F, 0.23F, 0xFF7626B8);
        box(-0.40F, -0.31F, -0.115F, 0.14F, 0.16F, 0.23F, 0xFFD0A087);
        box(0.26F, -0.31F, -0.115F, 0.14F, 0.16F, 0.23F, 0xFFD0A087);

        // Head, hair and face details.
        box(-0.25F, 0.43F, -0.13F, 0.50F, 0.50F, 0.27F, 0xFFD0A087);
        box(-0.26F, 0.86F, -0.145F, 0.52F, 0.14F, 0.29F, 0xFF17131F);
        box(-0.26F, 0.53F, -0.145F, 0.075F, 0.34F, 0.29F, 0xFF17131F);
        box(0.185F, 0.53F, -0.145F, 0.075F, 0.34F, 0.29F, 0xFF17131F);
        box(-0.145F, 0.63F, 0.141F, 0.055F, 0.045F, 0.012F, 0xFF25152F);
        box(0.09F, 0.63F, 0.141F, 0.055F, 0.045F, 0.012F, 0xFF25152F);

        // Optional violet bandana accent across the forehead.
        if (bandana) box(-0.255F, 0.75F, 0.145F, 0.51F, 0.085F, 0.018F, 0xFF9D35E8);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    private static void box(float x, float y, float z, float w, float h, float d, int color) {
        GL11.glColor4f(((color >> 16) & 255) / 255.0F,
                ((color >> 8) & 255) / 255.0F,
                (color & 255) / 255.0F,
                ((color >>> 24) & 255) / 255.0F);
        float x2 = x + w, y2 = y + h, z2 = z + d;
        GL11.glBegin(GL11.GL_QUADS);
        // Front
        GL11.glVertex3f(x, y, z2); GL11.glVertex3f(x2, y, z2);
        GL11.glVertex3f(x2, y2, z2); GL11.glVertex3f(x, y2, z2);
        // Back
        GL11.glVertex3f(x2, y, z); GL11.glVertex3f(x, y, z);
        GL11.glVertex3f(x, y2, z); GL11.glVertex3f(x2, y2, z);
        // Left
        GL11.glVertex3f(x, y, z); GL11.glVertex3f(x, y, z2);
        GL11.glVertex3f(x, y2, z2); GL11.glVertex3f(x, y2, z);
        // Right
        GL11.glVertex3f(x2, y, z2); GL11.glVertex3f(x2, y, z);
        GL11.glVertex3f(x2, y2, z); GL11.glVertex3f(x2, y2, z2);
        // Top
        GL11.glVertex3f(x, y2, z2); GL11.glVertex3f(x2, y2, z2);
        GL11.glVertex3f(x2, y2, z); GL11.glVertex3f(x, y2, z);
        // Bottom
        GL11.glVertex3f(x, y, z); GL11.glVertex3f(x2, y, z);
        GL11.glVertex3f(x2, y, z2); GL11.glVertex3f(x, y, z2);
        GL11.glEnd();
    }
}