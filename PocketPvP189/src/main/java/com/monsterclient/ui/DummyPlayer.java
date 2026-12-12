package com.monsterclient.ui;
import org.lwjgl.opengl.GL11;
/** World-independent procedural player model for the main-menu preview. */
public final class DummyPlayer {
 private DummyPlayer(){}
 public static void render(float yaw, boolean cape, boolean wings, boolean bandana){
  GL11.glPushMatrix(); GL11.glRotatef(18F,1,0,0); GL11.glRotatef(yaw,0,1,0);
  if(wings){ box(-.58F,.10F,-.18F,.30F,.72F,.07F,0xFF7626B8); box(.28F,.10F,-.18F,.30F,.72F,.07F,0xFF7626B8); }
  if(cape) box(-.25F,-.78F,-.18F,.50F,.92F,.055F,0xFF40116E);
  box(-.22F,-1.28F,-.12F,.20F,.62F,.22F,0xFF252333); box(.02F,-1.28F,-.12F,.20F,.62F,.22F,0xFF252333);
  box(-.25F,-.62F,-.12F,.50F,.70F,.25F,0xFF17131F);
  box(-.43F,-.62F,-.10F,.16F,.66F,.18F,0xFFD0A087); box(.27F,-.62F,-.10F,.16F,.66F,.18F,0xFFD0A087);
  box(-.25F,.12F,-.13F,.50F,.50F,.25F,0xFFD0A087); box(-.25F,.48F,-.14F,.50F,.14F,.27F,0xFF17131F);
  if(bandana) box(-.255F,.29F,.125F,.51F,.11F,.025F,0xFF9D35E8);
  GL11.glPopMatrix();
 }
 private static void box(float x,float y,float z,float w,float h,float d,int c){
  GL11.glColor4f(((c>>16)&255)/255F,((c>>8)&255)/255F,(c&255)/255F,((c>>>24)&255)/255F);
  GL11.glBegin(GL11.GL_QUADS);
  GL11.glVertex3f(x,y,z+d);GL11.glVertex3f(x+w,y,z+d);GL11.glVertex3f(x+w,y+h,z+d);GL11.glVertex3f(x,y+h,z+d);
  GL11.glVertex3f(x+w,y,z);GL11.glVertex3f(x,y,z);GL11.glVertex3f(x,y+h,z);GL11.glVertex3f(x+w,y+h,z);
  GL11.glVertex3f(x,y,z);GL11.glVertex3f(x,y,z+d);GL11.glVertex3f(x,y+h,z+d);GL11.glVertex3f(x,y+h,z);
  GL11.glVertex3f(x+w,y,z+d);GL11.glVertex3f(x+w,y,z);GL11.glVertex3f(x+w,y+h,z);GL11.glVertex3f(x+w,y+h,z+d);
  GL11.glVertex3f(x,y+h,z+d);GL11.glVertex3f(x+w,y+h,z+d);GL11.glVertex3f(x+w,y+h,z);GL11.glVertex3f(x,y+h,z);
  GL11.glVertex3f(x,y,z);GL11.glVertex3f(x+w,y,z);GL11.glVertex3f(x+w,y,z+d);GL11.glVertex3f(x,y,z+d); GL11.glEnd();
 }
}