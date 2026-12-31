package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticCape extends CosmeticModel {
 public ModelCosmeticCape(){super(part0());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-5F,0F,-1F,10,16,1);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}