package com.monsterclient.ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
public class NeonButton extends GuiButton {
 private float hover=0;
 public NeonButton(int id,int x,int y,int w,int h,String text){super(id,x,y,w,h,text);}
 @Override public void drawButton(Minecraft mc,int mx,int my){
  if(!visible)return;
  boolean over=mx>=xPosition&&my>=yPosition&&mx<xPosition+width&&my<yPosition+height;
  hover+=( (over?1F:0F)-hover)*0.28F;
  RenderUtils.roundedRect(xPosition,yPosition,width,height,4,over?0xE622172B:0xCC101016);
  if(hover>0.02F)RenderUtils.roundedRect(xPosition,yPosition,width,height,4,((int)(0x4D*hover)<<24)|0x009D00FF);
  RenderUtils.border(xPosition,yPosition,width,height,1,over?RenderUtils.PURPLE:0xAA6C3288);
  drawCenteredString(mc.fontRendererObj,displayString,xPosition+width/2,yPosition+(height-8)/2,enabled?(over?0xFFFFFFFF:0xFFE6D8F2):0xFF777777);
 }
}