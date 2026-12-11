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
            drawModule(f, "CPS", "CPS  L: " + leftClicks.size() + "  R: " + rightClicks.size(), 29);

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
                        drawModule(f, "Potions", name + " " + (effect.getAmplifier() + 1)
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
        RenderUtils.roundedRect(x - 4, y - 12, 66, 61, 5, 0xD9090B12);
        RenderUtils.border(x - 4, y - 12, 66, 61, 1, 0xFF57336D);
        f.drawStringWithShadow("MOVEMENT", x + 2, y - 9, 0xFFCF9BFF);

        drawKey(f, "W", x + 23, y + 2, 19, 16, mc.gameSettings.keyBindForward.isKeyDown());
        drawKey(f, "A", x + 2, y + 21, 19, 16, mc.gameSettings.keyBindLeft.isKeyDown());
        drawKey(f, "S", x + 23, y + 21, 19, 16, mc.gameSettings.keyBindBack.isKeyDown());
        drawKey(f, "D", x + 44, y + 21, 19, 16, mc.gameSettings.keyBindRight.isKeyDown());
        drawKey(f, "SPACE", x + 2, y + 40, 61, 12, mc.gameSettings.keyBindJump.isKeyDown());
    }

    private void drawKey(FontRenderer f, String key, int x, int y, int width, int height, boolean pressed) {
        int fill = pressed ? 0xFF8B35C7 : 0xFF17141F;
        int edge = pressed ? 0xFFE2A5FF : 0xFF51445F;
        int text = pressed ? 0xFFFFFFFF : 0xFFD7C9E2;
        RenderUtils.roundedRect(x, y, width, height, 3, fill);
        RenderUtils.border(x, y, width, height, 1, edge);
        f.drawStringWithShadow(key, x + (width - f.getStringWidth(key)) / 2,
                y + (height - 8) / 2, text);
    }

    private void drawModule(FontRenderer f, String key, String value, int defaultY) {
        if (!ClientConfig.isEnabled(key)) return;
        int x = ClientConfig.hudX.containsKey(key) ? ClientConfig.hudX.get(key) : 5;
        int y = ClientConfig.hudY.containsKey(key) ? ClientConfig.hudY.get(key) : defaultY;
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
        int y = 5;
        int shown = 0;
        for (Object value : collection) {
            Score score = (Score) value;
            if (score.getPlayerName().startsWith("#") || shown >= 8) continue;
            String name = ScorePlayerTeam.formatPlayerName(board.getPlayersTeam(score.getPlayerName()), score.getPlayerName());
            String line = name + ": " + score.getScorePoints();
            f.drawStringWithShadow(line, Math.max(5, screenWidth - f.getStringWidth(line) - 5), y, 0xFFFFFF);
            y += 10;
            shown++;
        }
    }
}