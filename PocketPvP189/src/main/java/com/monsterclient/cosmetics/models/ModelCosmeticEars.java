package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticEars extends CosmeticModel {
 public ModelCosmeticEars(){super(part0(),part1());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-5F,-9F,-1F,3,4,2);return p;}
private static ModelRenderer part1(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(2F,-9F,-1F,3,4,2);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}