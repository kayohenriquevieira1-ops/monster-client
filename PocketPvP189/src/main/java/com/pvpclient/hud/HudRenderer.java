package com.pvpclient.hud;

import com.pvpclient.PocketPvP;
import com.pvpclient.core.ClientConfig;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Locale;

public class HudRenderer {
    private final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private final Deque<Long> rightClicks = new ArrayDeque<Long>();

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        // 0 = botão esquerdo (quebrar/atacar); 1 = botão direito (usar/colocar).
        // Conta somente a borda de pressionamento, nunca enquanto fica segurado.
        if (!Mouse.getEventButtonState()) return;
        long now = System.currentTimeMillis();
        if (Mouse.getEventButton() == 0) leftClicks.addLast(now);
        else if (Mouse.getEventButton() == 1) rightClicks.addLast(now);
    }

    @SubscribeEvent
    public void onRenderText(RenderGameOverlayEvent.Text event) {
        render();
    }

    /** Called from the Forge overlay Text event; all HUD elements honor their module toggles. */
    public void render() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        long now = System.currentTimeMillis();
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000L) leftClicks.removeFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000L) rightClicks.removeFirst();

        FontRenderer f = mc.fontRendererObj;
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.disableLighting();
        try {
            drawModule(f, "FPS", "FPS: " + Minecraft.getDebugFPS(), 5);
            int ping = -1;
            if (mc.getNetHandler() != null && mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null) {
                ping = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).getResponseTime();
            }
            drawModule(f, "Ping", "Ping: " + (ping < 0 ? "--" : ping + "ms"), 17);
            renderCps(f, leftClicks.size(), rightClicks.size());

            if (ClientConfig.isEnabled("Coords"))
                drawModule(f, "Coords", String.format(Locale.US, "XYZ: %.1f %.1f %.1f", mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), 41);
            if (ClientConfig.isEnabled("Keys")) {
                int kx = ClientConfig.hudX.containsKey("Keys") ? ClientConfig.hudX.get("Keys") : 5;
                int ky = ClientConfig.hudY.containsKey("Keys") ? ClientConfig.hudY.get("Keys") : 53;
                drawKeyCluster(f, mc, kx, ky);
            }
            if (ClientConfig.isEnabled("Biome"))
                drawModule(f, "Biome", "Biome: " + mc.theWorld.getBiomeGenForCoords(mc.thePlayer.getPosition()).biomeName, 65);
            if (ClientConfig.isEnabled("Direction"))
                drawModule(f, "Direction", "Facing: " + mc.thePlayer.getHorizontalFacing().getName().toUpperCase(Locale.US), 77);
            if (ClientConfig.isEnabled("Armor")) {
                StringBuilder armor = new StringBuilder("Armor: ");
                for (int i = 3; i >= 0; i--) {
                    net.minecraft.item.ItemStack stack = mc.thePlayer.getCurrentArmor(i);
                    armor.append(stack == null ? "[ ] " : "[" + stack.getDisplayName() + "] ");
                }
                drawModule(f, "Armor", armor.toString(), 89);
            }
            if (ClientConfig.isEnabled("Potions")) {
                int y = 101;
                for (Object obj : mc.thePlayer.getActivePotionEffects()) {
                    PotionEffect effect = (PotionEffect) obj;
                    Potion potion = Potion.potionTypes[effect.getPotionID()];
                    if (potion != null) {
                        String name = potion.getName().replace("potion.", "");
                        drawModuleAt(f, "Potions", name + " " + (effect.getAmplifier() + 1)
                                + " (" + (effect.getDuration() / 20) + "s)", y);
                        y += 12;
                    }
                }
            }
            if (ClientConfig.isEnabled("Combo Counter"))
                drawModule(f, "Combo Counter", "Combo: " + PocketPvP.comboCount, 113);
            if (ClientConfig.isEnabled("Reach Display"))
                drawModule(f, "Reach Display", String.format(Locale.US, "Reach: %.2fm", PocketPvP.lastReach), 125);
            if (ClientConfig.isEnabled("Scoreboard")) drawScoreboard(mc, f);
        } finally {
            net.minecraft.client.renderer.GlStateManager.popMatrix();
        }
    }

    private void drawKeyCluster(FontRenderer f, Minecraft mc, int x, int y) {
        // Compact premium keystrokes panel with consistent spacing and live key feedback.
        int scaleMode = ClientConfig.getSetting("Keys", "Escala", 1);
        float scale = scaleMode == 0 ? 0.85F : (scaleMode == 2 ? 1.2F : 1.0F);
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(x, y, 0.0F);
        net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1.0F);
        boolean neon = ClientConfig.getSetting("Keys", "Estilo", 0) == 0;
        boolean title = ClientConfig.getSetting("Keys", "Mostrar Título", 0) == 0;
        boolean space = ClientConfig.getSetting("Keys", "Mostrar SPACE", 0) == 0;
        int top = title ? -12 : -3;
        int bottom = space ? 53 : 34;
        RenderUtils.roundedRect(-4, top, 68, bottom-top, 5, 0xD9090B12);
        RenderUtils.border(-4, top, 68, bottom-top, 1, neon ? 0xFF8B45C7 : 0xFF51445F);
        if (title) f.drawStringWithShadow("MOVEMENT", 2, -9, 0xFFCF9BFF);
        drawKey(f, "W", 23, title ? 2 : -2, 19, 16, mc.gameSettings.keyBindForward.isKeyDown(), neon);
        drawKey(f, "A", 2, title ? 21 : 17, 19, 16, mc.gameSettings.keyBindLeft.isKeyDown(), neon);
        drawKey(f, "S", 23, title ? 21 : 17, 19, 16, mc.gameSettings.keyBindBack.isKeyDown(), neon);
        drawKey(f, "D", 44, title ? 21 : 17, 19, 16, mc.gameSettings.keyBindRight.isKeyDown(), neon);
        if (space) drawKey(f, "SPACE", 2, title ? 40 : 36, 61, 12, mc.gameSettings.keyBindJump.isKeyDown(), neon);
        net.minecraft.client.renderer.GlStateManager.popMatrix();
    }

    private void drawKey(FontRenderer f, String key, int x, int y, int width, int height, boolean pressed, boolean neon) {
        int fill = pressed ? (neon ? 0xFF8B35C7 : 0xFF55515A) : 0xFF17141F;
        int edge = pressed ? 0xFFE2A5FF : (neon ? 0xFF51445F : 0xFF383838);
        int text = pressed ? 0xFFFFFFFF : 0xFFD7C9E2;
        RenderUtils.roundedRect(x, y, width, height, 3, fill);
        RenderUtils.border(x, y, width, height, 1, edge);
        f.drawStringWithShadow(key, x + (width - f.getStringWidth(key)) / 2,
                y + (height - 8) / 2, text);
    }

    private void renderCps(FontRenderer f, int left, int right) {
        if (!ClientConfig.isEnabled("CPS")) return;
        boolean showLeft = ClientConfig.getSetting("CPS", "Exibir Esquerdo", 0) == 0;
        boolean showRight = ClientConfig.getSetting("CPS", "Exibir Direito", 0) == 0;
        if (!showLeft && !showRight) return;
        boolean compact = ClientConfig.getSetting("CPS", "Formato", 0) == 1;
        String value = (compact ? "" : "CPS ") + (showLeft ? (compact ? "L " : "L: ") + left : "")
                + (showLeft && showRight ? "  " : "")
                + (showRight ? (compact ? "R " : "R: ") + right : "");
        int x = ClientConfig.hudX.containsKey("CPS") ? ClientConfig.hudX.get("CPS") : 5;
        int y = ClientConfig.hudY.containsKey("CPS") ? ClientConfig.hudY.get("CPS") : 29;
        int scaleMode = ClientConfig.getSetting("CPS", "Escala", 1);
        float scale = scaleMode == 0 ? 0.85F : (scaleMode == 2 ? 1.2F : 1.0F);
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(x, y, 0.0F);
        net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1.0F);
        if (ClientConfig.getSetting("CPS", "Mostrar Fundo", 0) == 0)
            RenderUtils.roundedRect(-3, -2, f.getStringWidth(value) + 7, 12, 2, 0x99000000);
        f.drawStringWithShadow(value, 0, 0, 0xFFFFFF);
        net.minecraft.client.renderer.GlStateManager.popMatrix();
    }

    private void drawModule(FontRenderer f, String key, String value, int defaultY) {
        int y = ClientConfig.hudY.containsKey(key) ? ClientConfig.hudY.get(key) : defaultY;
        drawModuleAt(f, key, value, y);
    }

    private void drawModuleAt(FontRenderer f, String key, String value, int y) {
        if (!ClientConfig.isEnabled(key)) return;
        int x = ClientConfig.hudX.containsKey(key) ? ClientConfig.hudX.get(key) : 5;
        if ("FPS".equals(key) || "Ping".equals(key) || "CPS".equals(key)) {
            RenderUtils.roundedRect(x - 3, y - 2, f.getStringWidth(value) + 7, 12, 2, 0x66000000);
        }
        f.drawStringWithShadow(value, x, y, 0xFFFFFF);
    }

    private void drawScoreboard(Minecraft mc, FontRenderer f) {
        Scoreboard board = mc.theWorld.getScoreboard();
        ScoreObjective objective = board.getObjectiveInDisplaySlot(1);
        if (objective == null) return;
        Collection collection = board.getSortedScores(objective);
        ScaledResolution resolution = new ScaledResolution(mc);
        int screenWidth = resolution.getScaledWidth();
        int x = ClientConfig.hudX.containsKey("Scoreboard") ? ClientConfig.hudX.get("Scoreboard") : -1;
        int y = ClientConfig.hudY.containsKey("Scoreboard") ? ClientConfig.hudY.get("Scoreboard") : 5;
        int shown = 0;
        for (Object value : collection) {
            Score score = (Score) value;
            if (score.getPlayerName().startsWith("#") || shown >= 8) continue;
            String name = ScorePlayerTeam.formatPlayerName(board.getPlayersTeam(score.getPlayerName()), score.getPlayerName());
            String line = name + ": " + score.getScorePoints();
            int drawX = x < 0 ? Math.max(5, screenWidth - f.getStringWidth(line) - 5) : x;
            f.drawStringWithShadow(line, drawX, y, 0xFFFFFF);
            y += 10;
            shown++;
        }
    }
}