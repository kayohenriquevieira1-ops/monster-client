package com.pvpclient;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.gui.ClickGui;
import com.pvpclient.gui.HudEditor;
import com.pvpclient.hud.HudRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = PocketPvP.MODID, name = "PocketPvP 1.8.9", version = "0.1.0", acceptedMinecraftVersions = "[1.8.9]")
public class PocketPvP {
    public static final String MODID = "pocketpvp";
    private static KeyBinding clickGuiKey, hudEditorKey;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ClientConfig.load(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        clickGuiKey = new KeyBinding("PocketPvP: ClickGUI", Keyboard.KEY_RSHIFT, "PocketPvP");
        hudEditorKey = new KeyBinding("PocketPvP: HUD Editor", Keyboard.KEY_RCONTROL, "PocketPvP");
        ClientRegistry.registerKeyBinding(clickGuiKey);
        ClientRegistry.registerKeyBinding(hudEditorKey);
        MinecraftForge.EVENT_BUS.register(new HudRenderer());
        MinecraftForge.EVENT_BUS.register(new KeyHandler());
    }

    public static class KeyHandler {
        @SubscribeEvent
        public void onKey(InputEvent.KeyInputEvent event) {
            Minecraft mc = Minecraft.getMinecraft();
            if (clickGuiKey.isPressed()) mc.displayGuiScreen(new ClickGui());
            if (hudEditorKey.isPressed()) mc.displayGuiScreen(new HudEditor());
        }
    }
}
