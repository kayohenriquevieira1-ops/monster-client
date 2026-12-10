package com.monsterclient.ui;
import com.pvpclient.core.ClientConfig;
import com.pvpclient.gui.HudEditor;
import net.minecraft.client.gui.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class ClickGuiScreen extends GuiScreen {
 private final List<String> modules=new ArrayList<String>(); private String selected;
 private int px,py,pw,ph,sx,sy,cw,ch;
 @Override public void initGui(){
  modules.clear();modules.addAll(ClientConfig.enabled.keySet());
  pw=Math.min(420,Math.max(260,width-12));ph=Math.min(260,Math.max(210,height-12));px=(width-pw)/2;py=(height-ph)/2;
  cw=(pw-34)/3;ch=25;sx=px+12;sy=py+48;buttonList.clear();
  for(int i=0;i<modules.size();i++){int col=i%3,row=i/3;String n=modules.get(i);buttonList.add(new NeonButton(i,sx+col*(cw+4),sy+row*ch,cw,21,label(n)));}
  buttonList.add(new NeonButton(900,px+12,py+ph-32,112,22,"Editar HUD"));
  buttonList.add(new NeonButton(901,px+pw-92,py+ph-32,80,22,"Fechar"));
 }
 private String label(String n){return n+"  "+(ClientConfig.isEnabled(n)?"ON":"OFF");}
 @Override protected void actionPerformed(GuiButton b){
  if(b.id>=0&&b.id<modules.size()){String n=modules.get(b.id);ClientConfig.toggle(n);b.displayString=label(n);}
  else if(b.id==900)mc.displayGuiScreen(new HudEditor());else if(b.id==901)mc.displayGuiScreen(null);
 }
 @Override protected void mouseClicked(int mx,int my,int button)throws IOException{
  if(selected!=null&&button==0){
   int bx=px+pw-142,by=py+42;
   if(mx>=bx+36&&mx<=bx+64&&my>=by+21&&my<=by+39){ClientConfig.hudX.put(selected,Math.max(0,value(ClientConfig.hudX.get(selected))-1));ClientConfig.save();return;}
   if(mx>=bx+66&&mx<=bx+94&&my>=by+21&&my<=by+39){ClientConfig.hudX.put(selected,Math.min(width-20,value(ClientConfig.hudX.get(selected))+1));ClientConfig.save();return;}
   if(mx>=bx+36&&mx<=bx+64&&my>=by+40&&my<=by+58){ClientConfig.hudY.put(selected,Math.max(0,value(ClientConfig.hudY.get(selected))-1));ClientConfig.save();return;}
   if(mx>=bx+66&&mx<=bx+94&&my>=by+40&&my<=by+58){ClientConfig.hudY.put(selected,Math.min(height-12,value(ClientConfig.hudY.get(selected))+1));ClientConfig.save();return;}
  }
  if(button==1)for(int i=0;i<modules.size();i++){int x=sx+(i%3)*(cw+4),y=sy+(i/3)*ch;if(mx>=x&&mx<=x+cw&&my>=y&&my<=y+21){selected=modules.get(i);return;}}
  super.mouseClicked(mx,my,button);
 }
 @Override public void drawScreen(int mx,int my,float pt){
  drawDefaultBackground();RenderUtils.panel(px,py,pw,ph);
  drawString(fontRendererObj,"MONSTER CLIENT",px+13,py+12,0xFFB85CFF);
  drawString(fontRendererObj,"MODULOS | Clique: ON/OFF | Botao direito: ajustes",px+13,py+27,0xFFB8A9C6);
  if(selected!=null){
   int x=px+pw-142,y=py+42;RenderUtils.roundedRect(x,y,130,74,4,0xEE17131F);RenderUtils.border(x,y,130,74,1,RenderUtils.PURPLE);
   drawString(fontRendererObj,selected,x+8,y+8,0xFFCB83FF);
   drawString(fontRendererObj,"X "+value(ClientConfig.hudX.get(selected)),x+8,y+27,0xFFFFFFFF);
   drawString(fontRendererObj,"-",x+47,y+27,0xFFFFFFFF);drawString(fontRendererObj,"+",x+76,y+27,0xFFFFFFFF);
   drawString(fontRendererObj,"Y "+value(ClientConfig.hudY.get(selected)),x+8,y+46,0xFFFFFFFF);
   drawString(fontRendererObj,"-",x+47,y+46,0xFFFFFFFF);drawString(fontRendererObj,"+",x+76,y+46,0xFFFFFFFF);
   RenderUtils.border(x+36,y+21,28,18,1,0xAA9D00FF);RenderUtils.border(x+66,y+21,28,18,1,0xAA9D00FF);
   RenderUtils.border(x+36,y+40,28,18,1,0xAA9D00FF);RenderUtils.border(x+66,y+40,28,18,1,0xAA9D00FF);
  }
  super.drawScreen(mx,my,pt);
 }
 private int value(Integer v){return v==null?5:v;}
 @Override protected void keyTyped(char c,int k)throws IOException{if(k==1||k==54)mc.displayGuiScreen(null);else super.keyTyped(c,k);}
 @Override public boolean doesGuiPauseGame(){return false;}
}