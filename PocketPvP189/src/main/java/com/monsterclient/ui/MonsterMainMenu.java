package com.monsterclient.ui;
import net.minecraft.client.gui.*;
import java.io.IOException;
public class MonsterMainMenu extends GuiScreen {
 private int ticks;
 @Override public void initGui(){
  buttonList.clear(); int w=Math.min(220,Math.max(150,width-40)),x=width/2-w/2,y=height/2-12;
  buttonList.add(new NeonButton(0,x,y,w,22,"Singleplayer"));
  buttonList.add(new NeonButton(1,x,y+28,w,22,"Multiplayer"));
  buttonList.add(new NeonButton(2,x,y+56,w,22,"Configuracoes"));
  buttonList.add(new NeonButton(3,x,y+84,w,22,"Sair"));
 }
 @Override public void updateScreen(){ticks++;}
 @Override public void drawScreen(int mx,int my,float pt){
  drawDefaultBackground(); RenderUtils.rect(0,0,width,height,0x88090710);
  for(int i=0;i<26;i++){int px=(i*73+(i%5)*31)%Math.max(1,width);int py=(i*47+ticks/(2+i%4)*(i%2==0?1:-1))%Math.max(1,height);if(py<0)py+=height;RenderUtils.rect(px,py,2,2,i%3==0?0x669D00FF:0x337D45A0);}
  drawCenteredString(fontRendererObj,"MONSTER CLIENT",width/2,height/4-8,0xFFB85CFF);
  drawCenteredString(fontRendererObj,"POCKET PVP  |  1.8.9",width/2,height/4+9,0xFFB7A6C5);
  super.drawScreen(mx,my,pt);
 }
 @Override protected void actionPerformed(GuiButton b)throws IOException{
  if(b.id==0)mc.displayGuiScreen(new GuiSelectWorld(this));
  if(b.id==1)mc.displayGuiScreen(new GuiMultiplayer(this));
  if(b.id==2)mc.displayGuiScreen(new GuiOptions(this,mc.gameSettings));
  if(b.id==3)mc.shutdown();
 }
 @Override protected void keyTyped(char c,int k)throws IOException{if(k!=1)super.keyTyped(c,k);}
 @Override public boolean doesGuiPauseGame(){return false;}
}