package com.pvpclient;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.EntityCullingHandler;
import com.pvpclient.core.OptimizationManager;
import com.pvpclient.core.FreeLookController;
import com.pvpclient.core.CleanChatHandler;
import com.pvpclient.gui.HudEditor;
import com.pvpclient.hud.HudRenderer;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.GuiMonsterMainMenu;
import com.monsterclient.ui.MonsterMultiplayer;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.EnumAction;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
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
import org.lwjgl.input.Mouse;

@Mod(modid = PocketPvP.MODID, name = Brand.NAME + " 1.8.9", version = "0.3.7", acceptedMinecraftVersions = "[1.8.9]")
public class PocketPvP {
    public static final String MODID = "pocketpvp";
    private static KeyBinding clickGuiKey, hudEditorKey, sneakToggleKey;
    private static boolean sneakToggled;
    private static float oldGamma = 1.0F;
    private static boolean gammaCaptured;
    private static boolean zoomWasDown;
    private static final java.util.Set<String> moduleHotkeysDown = new java.util.HashSet<String>();
    private static boolean oldSmoothCamera;
    private static net.minecraft.world.World timeChangerWorld;
    private static long timeChangerApplied = Long.MIN_VALUE;
    public static int comboCount = 0;
    public static double lastReach = 0.0D;
    private static final int PAUSE_BUTTON_ID = 9701;
    private static final int HIT_CONFIRM_TICKS = 20;
    private static EntityLivingBase pendingTarget;
    private static int pendingHurtTime, pendingTicks, ownHurtTime;
    private static double pendingReach = -1.0D;
    private static boolean attackClicked;
    private final HudRenderer hudRenderer = new HudRenderer();
    private final EntityCullingHandler entityCullingHandler = new EntityCullingHandler();
    private final CleanChatHandler cleanChatHandler = new CleanChatHandler();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ClientConfig.load(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        clickGuiKey = new KeyBinding(Brand.NAME + ": ClickGUI", Keyboard.KEY_RSHIFT, Brand.NAME);
        hudEditorKey = new KeyBinding(Brand.NAME + ": HUD Editor", Keyboard.KEY_RCONTROL, Brand.NAME);
        sneakToggleKey = new KeyBinding(Brand.NAME + ": Toggle Sneak", Keyboard.KEY_G, Brand.NAME);
        ClientRegistry.registerKeyBinding(clickGuiKey);
        ClientRegistry.registerKeyBinding(hudEditorKey);
        ClientRegistry.registerKeyBinding(sneakToggleKey);

        // Forge bus: GUI, FOV, attack and overlay events.
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(hudRenderer);
        MinecraftForge.EVENT_BUS.register(entityCullingHandler);
        MinecraftForge.EVENT_BUS.register(cleanChatHandler);

        // FML bus: client ticks and keyboard/mouse input in Forge 1.8.9.
        FMLCommonHandler.instance().bus().register(this);
        FMLCommonHandler.instance().bus().register(hudRenderer);
        FMLCommonHandler.instance().bus().register(new OptimizationManager());

        System.out.println("[POCKETPVP] Event handlers registrados nos barramentos Forge e FML.");
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu) event.gui = new GuiMonsterMainMenu();
    }

    /** Remembers quick taps that start and end between two client ticks. */
    @SubscribeEvent
    public void onMouseClick(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.buttonstate && mc.currentScreen == null
                && event.button - 100 == mc.gameSettings.keyBindAttack.getKeyCode()) attackClicked = true;
    }

    /**
     * 1.7 swing while using an item (sword block, food, bow). 1.8 ignores attack in that
     * state, so the arm never moves. Like the old game, it only swings when aiming at a
     * block or an entity. Visual only: no packet is sent and nothing is attacked.
     */
    private void updateUseSwing(Minecraft mc) {
        boolean attack = attackClicked || mc.gameSettings.keyBindAttack.isKeyDown();
        attackClicked = false;
        if (!attack || mc.currentScreen != null || !mc.thePlayer.isUsingItem()
                || mc.thePlayer.getItemInUse() == null
                || !ClientConfig.isEnabled("1.7 Animations")) return;
        MovingObjectPosition aim = mc.objectMouseOver;
        if (aim == null || aim.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) return;

        EnumAction action = mc.thePlayer.getItemInUse().getItemUseAction();
        String option = action == EnumAction.BLOCK ? "blockHit"
                : action == EnumAction.EAT || action == EnumAction.DRINK ? "eatAndDrink"
                : action == EnumAction.BOW ? "bow" : null;
        if (option == null || !ClientConfig.isAnimationEnabled(option)) return;

        if (!mc.thePlayer.isSwingInProgress || mc.thePlayer.swingProgressInt >= 3
                || mc.thePlayer.swingProgressInt < 0) {
            mc.thePlayer.swingProgressInt = -1;
            mc.thePlayer.isSwingInProgress = true;
        }
    }

    /** Touch access to the ClickGUI. Top-right, away from the launcher's floating button. */
    @SubscribeEvent
    public void onPauseMenuInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu) {
            event.buttonList.add(new GuiButton(PAUSE_BUTTON_ID, event.gui.width - 106, 6, 100, 20, Brand.NAME));
        }
    }

    @SubscribeEvent
    public void onPauseMenuClick(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu && event.button.id == PAUSE_BUTTON_ID) {
            Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (clickGuiKey.isPressed()) mc.displayGuiScreen(new ClickGuiScreen());
        if (hudEditorKey.isPressed()) mc.displayGuiScreen(new HudEditor());
        if (sneakToggleKey.isPressed() && ClientConfig.isEnabled("ToggleSneak") && mc.currentScreen == null && mc.thePlayer != null) sneakToggled = !sneakToggled;
        // Freelook is hold-to-use; key state is sampled every client tick.
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            updateAutoSprint();
            return;
        }
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) return;
        updateModuleHotkeys(mc);

        int freelookKey = ClientConfig.getModuleKey("Freelook");
        boolean freelookDown = freelookKey > 0 && Keyboard.isKeyDown(freelookKey);
        FreeLookController.setActive(mc, ClientConfig.isEnabled("Freelook") && mc.thePlayer != null
                && mc.theWorld != null && mc.currentScreen == null && freelookDown);
        FreeLookController.onTick(mc);

        if (mc.thePlayer == null) {
            pendingTarget = null;
            ownHurtTime = 0;
            comboCount = 0;
            sneakToggled = false;
            setPhysicalSneakKey(mc);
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

        updateToggleSneak(mc);

        if (ClientConfig.isEnabled("Time Changer") && mc.theWorld != null) {
            // A changed setting is applied immediately on the next client tick.
            int mode = ClientConfig.getSetting("Time Changer", "Horário", 2);
            long targetTime = mode == 0 ? 1000L : (mode == 1 ? 12500L : 18000L);
            if (timeChangerWorld != mc.theWorld || timeChangerApplied != targetTime) {
                mc.theWorld.setWorldTime(targetTime);
                timeChangerWorld = mc.theWorld;
                timeChangerApplied = targetTime;
            }
        } else {
            timeChangerWorld = null;
            timeChangerApplied = Long.MIN_VALUE;
        }

        updateUseSwing(mc);
        updateCombat(mc);
    }


    private void updateToggleSneak(Minecraft mc) {
        int sneakKey = mc.gameSettings.keyBindSneak.getKeyCode();
        boolean physicalSneak = isPhysicalKeyDown(sneakKey);
        if (mc.currentScreen != null || mc.thePlayer.isSprinting()) {
            sneakToggled = false;
            KeyBinding.setKeyBindState(sneakKey, false);
            return;
        }
        if (!ClientConfig.isEnabled("ToggleSneak")) {
            sneakToggled = false;
            KeyBinding.setKeyBindState(sneakKey, physicalSneak);
            return;
        }
        KeyBinding.setKeyBindState(sneakKey, sneakToggled || physicalSneak);
    }

    private void setPhysicalSneakKey(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) return;
        int key = mc.gameSettings.keyBindSneak.getKeyCode();
        KeyBinding.setKeyBindState(key, mc.currentScreen == null && isPhysicalKeyDown(key));
    }

    private boolean isPhysicalKeyDown(int keyCode) {
        if (keyCode == 0) return false;
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100) : Keyboard.isKeyDown(keyCode);
    }

    private void updateModuleHotkeys(Minecraft mc) {
        if (mc.currentScreen != null) {
            moduleHotkeysDown.clear();
            return;
        }
        for (String module : ClientConfig.enabled.keySet()) {
            // Freelook and Zoom are hold-to-use, not toggle hotkeys.
            if ("Freelook".equals(module) || "Zoom".equals(module)) continue;
            int key = ClientConfig.getModuleKey(module);
            if (key <= 0) continue;
            boolean down = Keyboard.isKeyDown(key);
            if (down && !moduleHotkeysDown.contains(module)) {
                ClientConfig.toggle(module);
                moduleHotkeysDown.add(module);
            } else if (!down) {
                moduleHotkeysDown.remove(module);
            }
        }
    }

    /**
     * Lets vanilla handle sprint eligibility instead of forcing setSprinting every tick.
     * This avoids the sprint state fighting EntityPlayerSP's own movement checks.
     */
    private void updateAutoSprint() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) return;

        int sprintKey = mc.gameSettings.keyBindSprint.getKeyCode();
        if (mc.currentScreen != null || mc.thePlayer == null) {
            // Never leave a synthetic sprint input active across GUIs or world changes.
            KeyBinding.setKeyBindState(sprintKey, false);
            return;
        }

        boolean physicalSprint = sprintKey < 0
                ? Mouse.isButtonDown(sprintKey + 100)
                : Keyboard.isKeyDown(sprintKey);

        if (!ClientConfig.isEnabled("ToggleSprint")) {
            // With the module OFF, vanilla keeps full control of the physical key.
            KeyBinding.setKeyBindState(sprintKey, physicalSprint);
            return;
        }

        boolean canAutoSprint = mc.thePlayer.moveForward > 0.8F
                && !mc.thePlayer.isSneaking()
                && !mc.gameSettings.keyBindSneak.isKeyDown()
                && !mc.thePlayer.isCollidedHorizontally
                && mc.thePlayer.getFoodStats().getFoodLevel() > 6;

        // ToggleSprint only supplies the vanilla sprint key while eligible.
        // It does not call setSprinting() or send custom network packets.
        KeyBinding.setKeyBindState(sprintKey, canAutoSprint);
    }

    @SubscribeEvent
    public void onFOV(FOVUpdateEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entity != mc.thePlayer) return;
        int zoomKey = ClientConfig.getModuleKey("Zoom");
        boolean zoomDown = ClientConfig.isEnabled("Zoom") && mc.currentScreen == null
                && zoomKey > 0 && Keyboard.isKeyDown(zoomKey);
        if (zoomDown) {
            if (!zoomWasDown) {
                oldSmoothCamera = mc.gameSettings.smoothCamera;
                zoomWasDown = true;
            }
            int zoomMode = ClientConfig.getSetting("Zoom", "Nível de Zoom", 1);
            float factor = zoomMode == 0 ? 2.0F : (zoomMode == 2 ? 6.0F : 4.0F);
            event.newfov = event.fov / factor;
            mc.gameSettings.smoothCamera = ClientConfig.getSetting("Zoom", "Câmera Suave", 0) == 0;
        } else if (zoomWasDown) {
            mc.gameSettings.smoothCamera = oldSmoothCamera;
            zoomWasDown = false;
        }
    }

    @SubscribeEvent
    public void onRenderPre(RenderGameOverlayEvent.Pre event) {
        // HELMET is the pumpkin blur drawn over the whole screen.
        if (event.type == RenderGameOverlayEvent.ElementType.HELMET && ClientConfig.isEnabled("No Pumpkin")) {
            event.setCanceled(true);
            return;
        }
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS
                || !ClientConfig.isEnabled("Custom Crosshair")) return;

        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;
        int style = ClientConfig.getSetting("Custom Crosshair", "Estilo", 0);
        int size = Math.max(2, Math.min(20, ClientConfig.getSetting("Custom Crosshair", "Tamanho", 8)));
        int thickness = Math.max(1, Math.min(8, ClientConfig.getSetting("Custom Crosshair", "Espessura", 2)));
        int colorMode = ClientConfig.getSetting("Custom Crosshair", "Cor", 0);
        int color = colorMode == 1 ? 0xFFFFFFFF : colorMode == 2 ? 0xFFFF4040
                : colorMode == 3 ? 0xFF40E8FF : 0xFF9D00FF;
        if (style == 1) {
            RenderUtils.rect(cx - thickness / 2, cy - thickness / 2, thickness, thickness, color);
        } else if (style == 2) {
            org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ENABLE_BIT | org.lwjgl.opengl.GL11.GL_LINE_BIT | org.lwjgl.opengl.GL11.GL_CURRENT_BIT);
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
            org.lwjgl.opengl.GL11.glLineWidth((float) thickness);
            org.lwjgl.opengl.GL11.glColor4f(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F,
                    (color & 255) / 255.0F, 1.0F);
            org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_LINE_LOOP);
            for (int i = 0; i < 32; i++) {
                double angle = Math.PI * 2.0D * i / 32.0D;
                org.lwjgl.opengl.GL11.glVertex2d(cx + Math.cos(angle) * size, cy + Math.sin(angle) * size);
            }
            org.lwjgl.opengl.GL11.glEnd();
            org.lwjgl.opengl.GL11.glPopAttrib();
        } else {
            int gap = Math.max(2, size / 3);
            RenderUtils.rect(cx - thickness / 2, cy - size, thickness, size - gap, color);
            RenderUtils.rect(cx - thickness / 2, cy + gap + 1, thickness, size - gap, color);
            RenderUtils.rect(cx - size, cy - thickness / 2, size - gap, thickness, color);
            RenderUtils.rect(cx + gap + 1, cy - thickness / 2, size - gap, thickness, color);
        }
    }

    /** Only remembers the attempt; it counts once the server reports damage on the target. */
    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entityPlayer != mc.thePlayer
                || !(event.target instanceof EntityLivingBase)) return;
        EntityLivingBase target = (EntityLivingBase) event.target;
        if (target != pendingTarget) {
            pendingTarget = target;
            pendingHurtTime = target.hurtTime;
        }
        pendingTicks = HIT_CONFIRM_TICKS;
        pendingReach = reachTo(mc, target);
    }

    /** Distance from the eyes to the point of the hitbox the crosshair is on, or -1 if unknown. */
    private static double reachTo(Minecraft mc, Entity target) {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.entityHit != target || hit.hitVec == null) return -1.0D;
        return mc.thePlayer.getPositionEyes(1.0F).distanceTo(hit.hitVec);
    }

    private void updateCombat(Minecraft mc) {
        // hurtTime only jumps up when new damage arrives.
        if (mc.thePlayer.hurtTime > ownHurtTime) comboCount = 0;
        ownHurtTime = mc.thePlayer.hurtTime;

        if (pendingTarget == null) return;
        if (pendingTarget.hurtTime > pendingHurtTime) {
            if (ClientConfig.isEnabled("Combo Counter")) comboCount++;
            if (ClientConfig.isEnabled("Reach Display") && pendingReach >= 0.0D) lastReach = pendingReach;
            pendingTarget = null;
            return;
        }
        pendingHurtTime = pendingTarget.hurtTime;
        if (--pendingTicks <= 0) pendingTarget = null;
    }
}
