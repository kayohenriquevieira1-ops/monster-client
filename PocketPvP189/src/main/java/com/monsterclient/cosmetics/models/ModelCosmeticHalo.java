package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticHalo extends CosmeticModel {
 public ModelCosmeticHalo(){super(part0());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-5F,-10F,-1F,10,1,2);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}