package com.monsterclient.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.Locale;

/** ToggleSneak, AutoRespawn, AutoGG, weather, camera distance and the jump counter. */
public final class GameplayModules {
    private boolean sneakLatched, sneakWasDown, wasOnGround = true, stopwatchDown, cameraChanged;
    private int deadTicks, ggTicks = -1;
    private long lastGg;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) return;
        if (event.phase == TickEvent.Phase.START) {
            toggleSneak(mc);
            camera(mc);
            return;
        }
        int key = ClientConfig.getModuleKey("Stopwatch");
        boolean down = key > 0 && mc.currentScreen == null && ClientConfig.isEnabled("Stopwatch")
                && Keyboard.isKeyDown(key);
        if (down && !stopwatchDown) Stats.stopwatchKey();
        stopwatchDown = down;
        if (mc.thePlayer == null || mc.theWorld == null) {
            deadTicks = 0;
            ggTicks = -1;
            return;
        }

        boolean onGround = mc.thePlayer.onGround;
        if (wasOnGround && !onGround && mc.thePlayer.motionY > 0.3) Stats.jumps++;
        wasOnGround = onGround;

        if (ClientConfig.isEnabled("AutoRespawn") && mc.currentScreen instanceof GuiGameOver) {
            if (++deadTicks == 20) {
                mc.thePlayer.respawnPlayer();
                mc.displayGuiScreen(null);
            }
        } else {
            deadTicks = 0;
        }

        if (ggTicks >= 0 && ggTicks-- == 0 && ClientConfig.isEnabled("AutoGG")) mc.thePlayer.sendChatMessage("gg");

        if (ClientConfig.isEnabled("WeatherChanger")) {
            // Visual only; the server keeps its own weather.
            float rain = ClientConfig.getSetting("WeatherChanger", "Clima", 0) == 0 ? 0.0F : 1.0F;
            mc.theWorld.setRainStrength(rain);
            mc.theWorld.setThunderStrength(ClientConfig.getSetting("WeatherChanger", "Clima", 0) == 2 ? 1.0F : 0.0F);
        }
    }

    private void toggleSneak(Minecraft mc) {
        int key = mc.gameSettings.keyBindSneak.getKeyCode();
        boolean physical = key < 0 ? Mouse.isButtonDown(key + 100) : key > 0 && Keyboard.isKeyDown(key);
        if (mc.currentScreen != null || mc.thePlayer == null || !ClientConfig.isEnabled("ToggleSneak")) {
            if (sneakLatched) KeyBinding.setKeyBindState(key, false);
            sneakLatched = false;
            sneakWasDown = physical;
            return;
        }
        if (physical && !sneakWasDown) sneakLatched = !sneakLatched;
        sneakWasDown = physical;
        KeyBinding.setKeyBindState(key, sneakLatched);
    }

    /** Third person distance; vanilla is 4 blocks and walls still block the camera. */
    private void camera(Minecraft mc) {
        boolean on = ClientConfig.isEnabled("Camera");
        if (on && ClientConfig.getSetting("Camera", "SemFrontal", 1) == 0 && mc.gameSettings.thirdPersonView == 2) {
            mc.gameSettings.thirdPersonView = 0;
        }
        if (!on && !cameraChanged) return;
        float distance = on ? Math.max(2, Math.min(6, ClientConfig.getSetting("Camera", "Distancia", 4))) : 4.0F;
        try {
            ReflectionHelper.setPrivateValue(EntityRenderer.class, mc.entityRenderer, distance,
                    "thirdPersonDistance", "field_78490_B");
            cameraChanged = on;
        } catch (RuntimeException e) {
            System.err.println("[MONSTERCLIENT] Camera indisponivel: " + e);
            cameraChanged = false;
        }
    }

    /** Only server lines that start with an end-of-match phrase, so player chat does not trigger it. */
    static boolean isMatchEnd(String message) {
        String text = message.trim().toLowerCase(Locale.ROOT);
        for (String start : new String[]{"vencedor", "winner", "fim de jogo", "game over", "1st killer",
                "a partida terminou", "partida encerrada", "vitória", "victory"}) {
            if (text.startsWith(start)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type == 2 || !ClientConfig.isEnabled("AutoGG")) return;
        if (!isMatchEnd(EnumChatFormatting.getTextWithoutFormattingCodes(event.message.getUnformattedText()))) return;
        long now = System.currentTimeMillis();
        if (now - lastGg < 30000L) return;
        lastGg = now;
        ggTicks = 20;
    }
}
