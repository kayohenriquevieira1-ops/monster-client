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
    private final Deque<Long> clicks = new ArrayDeque<Long>();

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        // Mouse button 0 is the left click. Count press edges, not held frames.
        if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState()) {
            clicks.addLast(System.currentTimeMillis());
        }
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
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();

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
            drawModule(f, "CPS", "CPS: " + clicks.size(), 29);

            if (ClientConfig.isEnabled("Coords"))
                drawModule(f, "Coords", String.format(Locale.US, "XYZ: %.1f %.1f %.1f", mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), 41);
            if (ClientConfig.isEnabled("Keys")) {
                String keys = (mc.gameSettings.keyBindForward.isKeyDown() ? "[W]" : " W ")
                        + (mc.gameSettings.keyBindLeft.isKeyDown() ? "[A]" : " A ")
                        + (mc.gameSettings.keyBindBack.isKeyDown() ? "[S]" : " S ")
                        + (mc.gameSettings.keyBindRight.isKeyDown() ? "[D]" : " D ");
                drawModule(f, "Keys", keys, 53);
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