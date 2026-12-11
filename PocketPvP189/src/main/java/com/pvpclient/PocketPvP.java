package com.pvpclient;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.EntityCullingHandler;
import com.pvpclient.core.OptimizationManager;
import com.pvpclient.gui.HudEditor;
import com.pvpclient.hud.HudRenderer;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.MonsterMainMenu;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

@Mod(modid = PocketPvP.MODID, name = "PocketPvP 1.8.9", version = "0.2.3", acceptedMinecraftVersions = "[1.8.9]")
public class PocketPvP {
    public static final String MODID = "pocketpvp";
    private static KeyBinding clickGuiKey, hudEditorKey, sneakToggleKey;
    private static boolean sneakToggled;
    private static float oldGamma = 1.0F;
    private static boolean gammaCaptured;
    private static boolean zoomWasDown;
    private static boolean oldSmoothCamera;
    private static net.minecraft.world.World timeChangerWorld;
    public static int comboCount = 0;
    public static double lastReach = 0.0D;
    private final HudRenderer hudRenderer = new HudRenderer();
    private final EntityCullingHandler entityCullingHandler = new EntityCullingHandler();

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

        // Forge bus: GUI, FOV, attack and overlay events.
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(hudRenderer);
        MinecraftForge.EVENT_BUS.register(entityCullingHandler);

        // FML bus: client ticks and keyboard/mouse input in Forge 1.8.9.
        FMLCommonHandler.instance().bus().register(this);
        FMLCommonHandler.instance().bus().register(hudRenderer);

        System.out.println("[POCKETPVP] Event handlers registrados nos barramentos Forge e FML.");
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu) event.gui = new MonsterMainMenu();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (clickGuiKey.isPressed()) mc.displayGuiScreen(new ClickGuiScreen());
        if (hudEditorKey.isPressed()) mc.displayGuiScreen(new HudEditor());
        if (sneakToggleKey.isPressed()) sneakToggled = !sneakToggled;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) return;

        OptimizationManager.tick(mc);

        if (mc.thePlayer == null) {
            if (gammaCaptured) {
                mc.gameSettings.gammaSetting = oldGamma;
                gammaCaptured = false;
            }
            if (zoomWasDown) {
                mc.gameSettings.smoothCamera = oldSmoothCamera;
                zoomWasDown = false;
            }
            return;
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

        if (ClientConfig.isEnabled("ToggleSprint")) {
            boolean movingForward = mc.thePlayer.moveForward > 0.0F;
            boolean canSprint = movingForward && !mc.thePlayer.isCollidedHorizontally
                    && !mc.thePlayer.isSneaking()
                    && mc.thePlayer.getFoodStats().getFoodLevel() > 6;
            mc.thePlayer.setSprinting(canSprint);
        }

        if (ClientConfig.isEnabled("ToggleSneak")) {
            mc.thePlayer.setSneaking(sneakToggled || mc.gameSettings.keyBindSneak.isKeyDown());
        } else if (sneakToggled) {
            sneakToggled = false;
            mc.thePlayer.setSneaking(mc.gameSettings.keyBindSneak.isKeyDown());
        }

        if (ClientConfig.isEnabled("Time Changer") && mc.theWorld != null) {
            // Apply the selected local night time only once per world. Incoming server time packets
            // are filtered by MixinNetHandlerPlayClient while this module is enabled.
            if (timeChangerWorld != mc.theWorld) {
                mc.theWorld.setWorldTime(18000L);
                timeChangerWorld = mc.theWorld;
            }
        } else {
            timeChangerWorld = null;
        }

        if (mc.thePlayer.hurtTime > 0) comboCount = 0;
    }

    @SubscribeEvent
    public void onFOV(FOVUpdateEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entity != mc.thePlayer) return;
        boolean zoomDown = ClientConfig.isEnabled("Zoom") && Keyboard.isKeyDown(Keyboard.KEY_C);
        if (zoomDown) {
            if (!zoomWasDown) {
                oldSmoothCamera = mc.gameSettings.smoothCamera;
                zoomWasDown = true;
            }
            event.newfov = event.fov / 4.0F;
            mc.gameSettings.smoothCamera = true;
        } else if (zoomWasDown) {
            mc.gameSettings.smoothCamera = oldSmoothCamera;
            zoomWasDown = false;
        }
    }

    @SubscribeEvent
    public void onRenderPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS
                || !ClientConfig.isEnabled("Custom Crosshair")) return;

        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;
        int color = 0xFF9D00FF;
        RenderUtils.rect(cx - 1, cy - 5, 2, 3, color);
        RenderUtils.rect(cx - 1, cy + 2, 2, 3, color);
        RenderUtils.rect(cx - 5, cy - 1, 3, 2, color);
        RenderUtils.rect(cx + 2, cy - 1, 3, 2, color);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || event.target == null || mc.thePlayer == null) return;
        if (ClientConfig.isEnabled("Combo Counter")) comboCount++;
        if (ClientConfig.isEnabled("Reach Display")) {
            lastReach = mc.thePlayer.getDistanceToEntity(event.target);
        }
    }
}