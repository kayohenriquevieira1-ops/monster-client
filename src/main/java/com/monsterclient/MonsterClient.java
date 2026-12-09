package com.monsterclient;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "monsterclient", name = "MONSTER CLIENT", version = "0.1.3",
        acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public class MonsterClient {

    public static final String VERSION = "0.1.3";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Settings.load();

        ClientRegistry.registerKeyBinding(Features.KEY_ZOOM);
        ClientRegistry.registerKeyBinding(Features.KEY_MENU);

        MinecraftForge.EVENT_BUS.register(new GuiEvents());
        Features features = new Features();
        MinecraftForge.EVENT_BUS.register(features);
        FMLCommonHandler.instance().bus().register(features); // eventos de tick do 1.8.9
        MinecraftForge.EVENT_BUS.register(new ViewModel());
        MinecraftForge.EVENT_BUS.register(new HudRenderer());
        MinecraftForge.EVENT_BUS.register(new ClickTracker());
    }
}
