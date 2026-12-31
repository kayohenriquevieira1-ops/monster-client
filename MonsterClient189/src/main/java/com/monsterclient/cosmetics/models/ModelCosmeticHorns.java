package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelRenderer;
public class ModelCosmeticHorns extends CosmeticModel {
 public ModelCosmeticHorns(){super(part0(),part1());}
 private static ModelRenderer part0(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(-4F,-10F,-1F,2,4,2);return p;}
private static ModelRenderer part1(){ModelRenderer p=new ModelRenderer(new CosmeticModelBase(),0,0);p.addBox(2F,-10F,-1F,2,4,2);return p;}
 private static class CosmeticModelBase extends net.minecraft.client.model.ModelBase {}
}