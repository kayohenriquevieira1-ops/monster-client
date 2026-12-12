package com.monsterclient.cosmetics.models;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
public abstract class CosmeticModel extends ModelBase {
 protected final ModelRenderer[] parts;
 protected CosmeticModel(ModelRenderer... p){textureWidth=64;textureHeight=32;parts=p;}
 @Override public void render(Entity e,float a,float b,float c,float d,float f,float s){for(ModelRenderer p:parts)p.render(s);}
}