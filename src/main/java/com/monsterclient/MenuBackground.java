package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Fundo dos menus. Usa .minecraft/config/monsterclient/background.png se existir (fundo personalizado),
 * senão o fundo padrão do client. Com animação ligada, a imagem se move bem devagar.
 */
public class MenuBackground {

    private static final ResourceLocation DEFAULT = new ResourceLocation("monsterclient", "textures/gui/menu_bg.png");
    private static final int DEF_W = 320, DEF_H = 180;

    private static ResourceLocation custom;
    private static int customW, customH;
    private static boolean tried;

    private static void loadCustom(Minecraft mc) {
        tried = true;
        try {
            File f = new File(mc.mcDataDir, "config/monsterclient/background.png");
            if (!f.isFile()) return;
            BufferedImage img = ImageIO.read(f);
            if (img == null) return;
            if (img.getWidth() > 1920) { // evita gastar memória à toa
                int nw = 1920;
                int nh = Math.max(1, img.getHeight() * nw / img.getWidth());
                BufferedImage small = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = small.createGraphics();
                g.drawImage(img, 0, 0, nw, nh, null);
                g.dispose();
                img = small;
            }
            customW = img.getWidth();
            customH = img.getHeight();
            custom = mc.getTextureManager().getDynamicTextureLocation("monster_bg", new DynamicTexture(img));
        } catch (Throwable t) {
            Diag.menu(t);
            custom = null;
        }
    }

    /** dim = escurecimento por cima da imagem, de 0 a 255. */
    public static void draw(Minecraft mc, int w, int h, boolean animate, int dim) {
        if (!tried) loadCustom(mc);
        try {
            ResourceLocation loc = custom != null ? custom : DEFAULT;
            int iw = custom != null ? customW : DEF_W;
            int ih = custom != null ? customH : DEF_H;

            mc.getTextureManager().bindTexture(loc);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.disableBlend();

            float sa = w / (float) h;
            float ia = iw / (float) ih;
            float zoom = 0.92f;
            float cw, ch;
            if (ia > sa) {
                ch = ih * zoom;
                cw = ch * sa;
            } else {
                cw = iw * zoom;
                ch = cw / sa;
            }
            double t = System.currentTimeMillis() / 1000.0;
            float px = animate ? 0.5f + 0.5f * (float) Math.sin(t * 0.25) : 0.5f;
            float py = animate ? 0.5f + 0.5f * (float) Math.cos(t * 0.19) : 0.5f;
            float u = (iw - cw) * px;
            float v = (ih - ch) * py;
            Gui.drawScaledCustomSizeModalRect(0, 0, u, v, (int) cw, (int) ch, w, h, (float) iw, (float) ih);
        } catch (Throwable t) {
            Diag.menu(t);
            Gui.drawRect(0, 0, w, h, 0xFF0B0618);
        }
        Gui.drawRect(0, 0, w, h, (Math.max(0, Math.min(255, dim)) << 24) | 0x07040F);
    }
}
