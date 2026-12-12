package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticBandana extends CosmeticModel {
 public ModelCosmeticBandana(){super(part0());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-4.5F,-7F,-4.5F,9,2,9);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}