package com.monsterclient.ui;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public final class RenderUtils {
    public static final int BACKGROUND=0xD90D0D12, CARD=0x9916161F, PURPLE=0xFF9D00FF, GLOW=0x4D9D00FF, HOVER=0x4D9D00FF;
    /** Corner arcs in 15 degree steps, starting at 180 degrees. */
    private static final float[] COS=new float[25], SIN=new float[25];
    static {
        for(int i=0;i<25;i++){double a=Math.toRadians(180+i*15);COS[i]=(float)Math.cos(a);SIN[i]=(float)Math.sin(a);}
    }
    private RenderUtils() {}
    public static void rect(float x,float y,float w,float h,int color) {
        if(w<=0||h<=0)return;
        GlStateManager.enableBlend(); GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770,771,1,0); setColor(color);
        Tessellator t=Tessellator.getInstance(); WorldRenderer r=t.getWorldRenderer();
        r.begin(GL11.GL_QUADS,DefaultVertexFormats.POSITION);
        r.pos(x,y+h,0).endVertex(); r.pos(x+w,y+h,0).endVertex();
        r.pos(x+w,y,0).endVertex(); r.pos(x,y,0).endVertex(); t.draw();
        GlStateManager.enableTexture2D(); GlStateManager.disableBlend(); GlStateManager.color(1,1,1,1);
    }
    public static void border(float x,float y,float w,float h,float thick,int color) {
        rect(x,y,w,thick,color); rect(x,y+h-thick,w,thick,color);
        rect(x,y+thick,thick,h-thick*2,color); rect(x+w-thick,y+thick,thick,h-thick*2,color);
    }
    public static void panel(float x,float y,float w,float h) {
        rect(x-2,y-2,w+4,h+4,GLOW); rect(x,y,w,h,BACKGROUND); border(x,y,w,h,1,PURPLE);
    }
    public static void roundedRect(float x,float y,float w,float h,float radius,int color) {
        if(w<=0||h<=0)return;
        float r=Math.max(0,Math.min(radius,Math.min(w,h)/2.0F));
        if(r<1){rect(x,y,w,h,color);return;}
        GlStateManager.enableBlend(); GlStateManager.disableTexture2D(); GlStateManager.tryBlendFuncSeparate(770,771,1,0); setColor(color);
        Tessellator t=Tessellator.getInstance(); WorldRenderer wr=t.getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLE_FAN,DefaultVertexFormats.POSITION); wr.pos(x+w/2,y+h/2,0).endVertex();
        for(int k=0;k<4;k++) {
            float ox=k==0||k==3?x+r:x+w-r, oy=k<2?y+r:y+h-r;
            for(int i=0;i<=6;i++) wr.pos(ox+COS[k*6+i]*r,oy+SIN[k*6+i]*r,0).endVertex();
        }
        wr.pos(x,y+r,0).endVertex(); // close the fan on the left edge
        // The perimeter runs clockwise on screen, which back-face culling would discard.
        GlStateManager.disableCull(); t.draw(); GlStateManager.enableCull();
        GlStateManager.enableTexture2D(); GlStateManager.disableBlend(); GlStateManager.color(1,1,1,1);
    }
    private static void setColor(int c) {
        GlStateManager.color(((c>>16)&255)/255F,((c>>8)&255)/255F,(c&255)/255F,((c>>>24)&255)/255F);
    }
}