package com.monsterclient.cosmetics;
import com.monsterclient.cosmetics.models.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
public final class LayerMonsterCosmetics implements LayerRenderer<EntityPlayer> {
 private static ResourceLocation tex(String n){return new ResourceLocation("monsterclient","textures/cosmetics/"+n+".png");}
 private final ModelBase[] models={new ModelCosmeticCape(),new ModelCosmeticWings(),new ModelCosmeticBandana(),new ModelCosmeticHalo(),new ModelCosmeticHorns(),new ModelCosmeticEars()};
 private static final String[] NAMES={"cape","wings","bandana","halo","horns","ears"};
 private final RenderPlayer renderer;
 public LayerMonsterCosmetics(RenderPlayer r){renderer=r;}
 public void doRenderLayer(EntityPlayer p,float ls,float lsa,float pt,float age,float yaw,float pitch,float scale){
  if(p==null||p.isInvisible())return;
  CosmeticManager.PlayerCosmetics c=CosmeticManager.getCosmetics(p); if(c==null||!c.hasAny())return;
  String[] values={c.cape,c.wings,c.bandana,c.halo,c.horns,c.ears};
  GlStateManager.pushMatrix();
  try{
   if(p.isSneaking())GlStateManager.translate(0F,0.2F,0F);
   for(int i=0;i<models.length;i++)if(values[i]!=null&&!values[i].isEmpty()){
    GlStateManager.pushMatrix();
    try{Minecraft.getMinecraft().getTextureManager().bindTexture(tex(NAMES[i]));GlStateManager.color(1F,1F,1F,1F);models[i].render(p,ls,lsa,age,yaw,pitch,scale);}
    catch(Throwable ignored){} finally{GlStateManager.popMatrix();}
   }
  }finally{GlStateManager.popMatrix();}
 }
 public boolean shouldCombineTextures(){return false;}
}