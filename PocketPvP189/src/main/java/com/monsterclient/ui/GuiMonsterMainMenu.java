package com.monsterclient.ui;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.Sys;
import java.io.IOException;
/** Fully clickable dark/purple neon PocketPvP title screen. */
public class GuiMonsterMainMenu extends GuiScreen {
 private static final ResourceLocation BG=new ResourceLocation("monsterclient","textures/bg.png");
 private static final ResourceLocation DISCORD_ICON=new ResourceLocation("monsterclient","textures/icons/discord.png");
 private static final String DISCORD="https://discord.gg/SEU_CONVITE";
 private float yaw=-18F; private boolean dragging; private int lastX;
 @Override public void initGui(){
  buttonList.clear(); int x=Math.max(18,width/16), w=Math.min(210,Math.max(145,width/3)), h=27,g=8,y=Math.max(92,height/2-45);
  buttonList.add(new NeonButton(0,x,y,w,h,"SINGLEPLAYER"));
  buttonList.add(new NeonButton(1,x,y+(h+g),w,h,"MULTIPLAYER"));
  buttonList.add(new NeonButton(2,x,y+2*(h+g),w,h,"CLIENT MODULES"));
  buttonList.add(new NeonButton(3,x,y+3*(h+g),w,h,"OPTIONS"));
  buttonList.add(new NeonButton(4,x,y+4*(h+g),w,h,"QUIT GAME"));
  buttonList.add(new NeonButton(5,width-84,42,25,22,"EN"));
  NeonButton discordButton=new NeonButton(6,width-51,42,30,22,"DC");
  discordButton.enabled=!DISCORD.contains("SEU_CONVITE");
  buttonList.add(discordButton);
 }
 private void background(){
  drawGradientRect(0,0,width,height,0xFF100A19,0xFF05040A);
  try{mc.getResourceManager().getResource(BG);mc.getTextureManager().bindTexture(BG);GlStateManager.color(1,1,1,.34F);drawModalRectWithCustomSizedTexture(0,0,0,0,width,height,width,height);GlStateManager.color(1,1,1,1);}catch(IOException ignored){}
  RenderUtils.rect(0,height-3,width,3,0xFF9D35E8);
 }
 @Override public void drawScreen(int mx,int my,float pt){
  background(); int x=Math.max(18,width/16),pw=Math.min(250,Math.max(175,width/3+35));
  RenderUtils.roundedRect(x-9,18,pw,height-36,9,0xD10A0811);RenderUtils.border(x-9,18,pw,height-36,1,0xAA8F39B8);
  RenderUtils.rect(x,30,3,28,0xFFB65BFF);fontRendererObj.drawStringWithShadow("MONSTER CLIENT",x+12,30,0xFFF4E9FF);
  fontRendererObj.drawString("PVP CLIENT | VERSION 1.8.9",x+12,45,0xFFAA91C0);
  fontRendererObj.drawString("SELECT YOUR DESTINATION",x,Math.max(76,height/2-60),0xFFBFA8D5);
  int px=Math.min(width-120,Math.max(width/2+55,width*3/4)),py=height/2+45;
  RenderUtils.roundedRect(px-94,py-132,188,270,10,0x55140D20);RenderUtils.border(px-94,py-132,188,270,1,0x668E43B0);
  RenderUtils.roundedRect(px-67,py+100,134,15,6,0xCC21132D);RenderUtils.border(px-67,py+100,134,15,1,0xFF9D35E8);
  GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT|GL11.GL_CURRENT_BIT);
  GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_CULL_FACE);
  GL11.glPushMatrix();GL11.glTranslatef(px,py+84,0);GL11.glScalef(57,57,57);DummyPlayer.render(yaw,true,true,true);GL11.glPopMatrix();
  GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glPopAttrib();
  int cx=width-188;RenderUtils.roundedRect(cx,10,176,27,6,0xCC0D0A15);RenderUtils.border(cx,10,176,27,1,0x887D43A0);
  String name=mc.getSession()==null?"Player":mc.getSession().getUsername();fontRendererObj.drawString(name,cx+9,15,0xFFF0E5FA);fontRendererObj.drawString("\u25CF Online",cx+9,26,0xFF71D99A);
  fontRendererObj.drawString("Client Status: Stable v1.0.0 | Monster Network",12,height-14,0xFF95869F);
  super.drawScreen(mx,my,pt);
  if(!DISCORD.contains("SEU_CONVITE")){
   try{mc.getResourceManager().getResource(DISCORD_ICON);mc.getTextureManager().bindTexture(DISCORD_ICON);drawModalRectWithCustomSizedTexture(width-51,42,0,0,30,22,30,22);}catch(IOException ignored){}
  }
 }
 @Override protected void actionPerformed(GuiButton b)throws IOException{
  switch(b.id){case 0:mc.displayGuiScreen(new GuiSelectWorld(this));break;case 1:mc.displayGuiScreen(new GuiMultiplayer(this));break;
   case 2:mc.displayGuiScreen(new ClickGuiScreen());break;case 3:mc.displayGuiScreen(new GuiOptions(this,mc.gameSettings));break;
   case 4:mc.shutdown();break;case 5:mc.displayGuiScreen(new GuiLanguage(this,mc.gameSettings,mc.getLanguageManager()));break;
   case 6:try{Sys.openURL(DISCORD);}catch(Throwable ignored){mc.displayGuiScreen(new GuiScreen(){public void drawScreen(int a,int b,float c){drawDefaultBackground();drawCenteredString(fontRendererObj,"Discord: "+DISCORD,width/2,height/2,0xFFFFFFFF);super.drawScreen(a,b,c);}});break;}
  }
 }
 @Override protected void mouseClicked(int mx,int my,int button)throws IOException{
  int px=Math.min(width-120,Math.max(width/2+55,width*3/4)),py=height/2+45;
  if(button==0&&mx>=px-94&&mx<=px+94&&my>=py-132&&my<=py+115){dragging=true;lastX=mx;}
  super.mouseClicked(mx,my,button);
 }
 @Override protected void mouseClickMove(int mx,int my,int button,long elapsed){if(dragging){yaw+=(mx-lastX)*.9F;lastX=mx;}super.mouseClickMove(mx,my,button,elapsed);}
 @Override protected void mouseReleased(int x,int y,int state){dragging=false;super.mouseReleased(x,y,state);}
 @Override protected void keyTyped(char c,int k)throws IOException{if(k!=1)super.keyTyped(c,k);}
 @Override public boolean doesGuiPauseGame(){return false;}
}