package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/** Configurable and reversible graphics profile for Forge 1.8.9 and mobile launchers. */
public final class OptimizationManager {
    private static boolean captured;
    private static int oldParticles,oldClouds,oldRenderDistance,oldAmbientOcclusion,oldMipmaps;
    private static boolean oldEntityShadows,oldUseVbo;
    private OptimizationManager(){}
    public static void tick(Minecraft mc){
        if(mc==null||mc.gameSettings==null)return;
        GameSettings s=mc.gameSettings;
        boolean boost=ClientConfig.isEnabled("FPS Boost");
        boolean particlesModule=ClientConfig.isEnabled("Reduzir Partículas")||ClientConfig.isEnabled("No Lag Particles");
        boolean cloudsModule=ClientConfig.isEnabled("Otimizar Nuvens");
        boolean shadowsModule=ClientConfig.isEnabled("Otimizar Sombras");
        if(boost&&!captured){
            oldParticles=s.particleSetting;oldClouds=s.clouds;oldRenderDistance=s.renderDistanceChunks;
            oldAmbientOcclusion=s.ambientOcclusion;oldMipmaps=s.mipmapLevels;
            oldEntityShadows=s.entityShadows;oldUseVbo=s.useVbo;captured=true;
        }
        if(boost){
            s.renderDistanceChunks=clamp(ClientConfig.getSetting("FPS Boost","Distância de Renderização",8),2,16);
            s.particleSetting=clamp(ClientConfig.getSetting("FPS Boost","Partículas",2),0,2);
            s.clouds=clamp(ClientConfig.getSetting("FPS Boost","Nuvens",0),0,2);
            s.ambientOcclusion=clamp(ClientConfig.getSetting("FPS Boost","Iluminação Suave",0),0,2);
            s.entityShadows=ClientConfig.getSetting("FPS Boost","Sombras de Entidades",1)==0;
            s.useVbo=ClientConfig.getSetting("FPS Boost","VBO",1)==0;
            s.mipmapLevels=clamp(ClientConfig.getSetting("FPS Boost","Mipmaps",0),0,4);
        }else if(captured){
            s.particleSetting=oldParticles;s.clouds=oldClouds;s.renderDistanceChunks=oldRenderDistance;
            s.ambientOcclusion=oldAmbientOcclusion;s.mipmapLevels=oldMipmaps;
            s.entityShadows=oldEntityShadows;s.useVbo=oldUseVbo;captured=false;
        }
        if(!boost&&(particlesModule||cloudsModule||shadowsModule)){
            if(particlesModule)s.particleSetting=2;
            if(cloudsModule)s.clouds=0;
            if(shadowsModule)s.entityShadows=false;
        }
        // Avoid forced System.gc(): it creates frame-time spikes on Android.
    }
    private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
    public static void restore(Minecraft mc){
        if(mc==null||mc.gameSettings==null||!captured)return;
        GameSettings s=mc.gameSettings;s.particleSetting=oldParticles;s.clouds=oldClouds;
        s.renderDistanceChunks=oldRenderDistance;s.ambientOcclusion=oldAmbientOcclusion;
        s.mipmapLevels=oldMipmaps;s.entityShadows=oldEntityShadows;s.useVbo=oldUseVbo;captured=false;
    }
}