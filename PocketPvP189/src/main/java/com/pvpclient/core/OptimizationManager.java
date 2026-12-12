package com.pvpclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Configurable and reversible graphics profile for Forge 1.8.9 and mobile launchers. */
public final class OptimizationManager {
    private static boolean boostCaptured, particlesCaptured, cloudsCaptured, shadowsCaptured;
    private static int oldParticles,oldClouds,oldRenderDistance,oldAmbientOcclusion,oldMipmaps;
    private static int individualParticles,individualClouds;
    private static boolean oldEntityShadows,oldUseVbo,individualShadows;
    public OptimizationManager(){}

    /** Native Forge client-tick hook; no Mixin is required for graphics options. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tick(Minecraft.getMinecraft());
    }

    public static void tick(Minecraft mc){
        if(mc==null||mc.gameSettings==null)return;
        GameSettings s=mc.gameSettings;
        boolean boost=ClientConfig.isEnabled("FPS Boost");
        boolean particlesModule=ClientConfig.isEnabled("Reduzir Partículas")||ClientConfig.isEnabled("No Lag Particles");
        boolean cloudsModule=ClientConfig.isEnabled("Otimizar Nuvens");
        boolean shadowsModule=ClientConfig.isEnabled("Otimizar Sombras");
        if(boost&&!boostCaptured){
            oldParticles=s.particleSetting;oldClouds=s.clouds;oldRenderDistance=s.renderDistanceChunks;
            oldAmbientOcclusion=s.ambientOcclusion;oldMipmaps=s.mipmapLevels;
            oldEntityShadows=s.entityShadows;oldUseVbo=s.useVbo;boostCaptured=true;
        }
        if(boost){
            s.renderDistanceChunks=clamp(ClientConfig.getSetting("FPS Boost","Distância de Renderização",8),2,16);
            s.particleSetting=clamp(ClientConfig.getSetting("FPS Boost","Partículas",2),0,2);
            s.clouds=clamp(ClientConfig.getSetting("FPS Boost","Nuvens",0),0,2);
            s.ambientOcclusion=clamp(ClientConfig.getSetting("FPS Boost","Iluminação Suave",0),0,2);
            s.entityShadows=ClientConfig.getSetting("FPS Boost","Sombras de Entidades",1)==0;
            s.useVbo=ClientConfig.getSetting("FPS Boost","VBO",0)==0;
            s.mipmapLevels=clamp(ClientConfig.getSetting("FPS Boost","Mipmaps",0),0,4);
        }else if(boostCaptured){
            s.particleSetting=oldParticles;s.clouds=oldClouds;s.renderDistanceChunks=oldRenderDistance;
            s.ambientOcclusion=oldAmbientOcclusion;s.mipmapLevels=oldMipmaps;
            s.entityShadows=oldEntityShadows;s.useVbo=oldUseVbo;boostCaptured=false;
        }
        if(!boost){
            if(particlesModule){if(!particlesCaptured){individualParticles=s.particleSetting;particlesCaptured=true;}s.particleSetting=2;}
            else if(particlesCaptured){s.particleSetting=individualParticles;particlesCaptured=false;}
            if(cloudsModule){if(!cloudsCaptured){individualClouds=s.clouds;cloudsCaptured=true;}s.clouds=0;}
            else if(cloudsCaptured){s.clouds=individualClouds;cloudsCaptured=false;}
            if(shadowsModule){if(!shadowsCaptured){individualShadows=s.entityShadows;shadowsCaptured=true;}s.entityShadows=false;}
            else if(shadowsCaptured){s.entityShadows=individualShadows;shadowsCaptured=false;}
        }else{
            particlesCaptured=false;cloudsCaptured=false;shadowsCaptured=false;
        }
        // Avoid forced System.gc(): it creates frame-time spikes on Android.
    }
    private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
    public static void restore(Minecraft mc){
        if(mc==null||mc.gameSettings==null)return;
        GameSettings s=mc.gameSettings;
        if(boostCaptured){s.particleSetting=oldParticles;s.clouds=oldClouds;s.renderDistanceChunks=oldRenderDistance;s.ambientOcclusion=oldAmbientOcclusion;s.mipmapLevels=oldMipmaps;s.entityShadows=oldEntityShadows;s.useVbo=oldUseVbo;boostCaptured=false;}
        if(particlesCaptured){s.particleSetting=individualParticles;particlesCaptured=false;}
        if(cloudsCaptured){s.clouds=individualClouds;cloudsCaptured=false;}
        if(shadowsCaptured){s.entityShadows=individualShadows;shadowsCaptured=false;}
    }
}