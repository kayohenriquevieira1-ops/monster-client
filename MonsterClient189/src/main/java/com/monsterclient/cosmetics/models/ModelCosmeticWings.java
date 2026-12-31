package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticWings extends CosmeticModel {
 public ModelCosmeticWings(){super(part0(),part1());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-10F,-2F,0F,8,12,1);return p;}
private static ModelRenderer part1(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(2F,-2F,0F,8,12,1);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}