package com.pvpclient;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.EntityCullingHandler;
import com.pvpclient.core.OptimizationManager;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.MonsterMainMenu;
import com.pvpclient.gui.HudEditor;
import com.pvpclient.hud.HudRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = PocketPvP.MODID, name = "PocketPvP 1.8.9", version = "0.2.0", acceptedMinecraftVersions = "[1.8.9]")
public class PocketPvP {
    public static final String MODID = "pocketpvp";
    private static KeyBinding clickGuiKey, hudEditorKey, sneakToggleKey;
    private static boolean sneakToggled;
    private static float oldGamma = 1.0F;
    private static boolean gammaCaptured;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ClientConfig.load(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        clickGuiKey = new KeyBinding("PocketPvP: ClickGUI", Keyboard.KEY_RSHIFT, "PocketPvP");
        hudEditorKey = new KeyBinding("PocketPvP: HUD Editor", Keyboard.KEY_RCONTROL, "PocketPvP");
        sneakToggleKey = new KeyBinding("PocketPvP: Toggle Sneak", Keyboard.KEY_G, "PocketPvP");
        ClientRegistry.registerKeyBinding(clickGuiKey);
        ClientRegistry.registerKeyBinding(hudEditorKey);
        ClientRegistry.registerKeyBinding(sneakToggleKey);
        MinecraftForge.EVENT_BUS.register(new MainMenuHandler());
        MinecraftForge.EVENT_BUS.register(new HudRenderer());
        MinecraftForge.EVENT_BUS.register(new KeyHandler());
        MinecraftForge.EVENT_BUS.register(new GameplayHandler());
        MinecraftForge.EVENT_BUS.register(new EntityCullingHandler());
    }

    public static class MainMenuHandler {
        @SubscribeEvent
        public void onGuiOpen(GuiOpenEvent event) {
            if (event.gui instanceof GuiMainMenu) {
                event.gui = new MonsterMainMenu();
            }
        }
    }

    public static class KeyHandler {
        @SubscribeEvent
        public void onKey(InputEvent.KeyInputEvent event) {
            Minecraft mc = Minecraft.getMinecraft();
            if (clickGuiKey.isPressed()) mc.displayGuiScreen(new ClickGuiScreen());
            if (hudEditorKey.isPressed()) mc.displayGuiScreen(new HudEditor());
            if (sneakToggleKey.isPressed()) sneakToggled = !sneakToggled;
        }
    }

    public static class GameplayHandler {
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.gameSettings == null) return;
            OptimizationManager.tick(mc);
            if (mc.thePlayer == null) return;

            if (ClientConfig.isEnabled("ToggleSprint") && mc.gameSettings.keyBindForward.isKeyDown()
                    && !mc.thePlayer.isSneaking() && mc.thePlayer.getFoodStats().getFoodLevel() > 6) {
                mc.thePlayer.setSprinting(true);
            }
            if (ClientConfig.isEnabled("ToggleSneak")) {
                mc.thePlayer.setSneaking(sneakToggled || mc.gameSettings.keyBindSneak.isKeyDown());
            } else {
                mc.thePlayer.setSneaking(mc.gameSettings.keyBindSneak.isKeyDown());
            }

            if (ClientConfig.isEnabled("Fullbright")) {
                if (!gammaCaptured) {
                    oldGamma = mc.gameSettings.gammaSetting;
                    gammaCaptured = true;
                }
                mc.gameSettings.gammaSetting = 100.0F;
            } else if (gammaCaptured) {
                mc.gameSettings.gammaSetting = oldGamma;
                gammaCaptured = false;
            }
        }
    }
}