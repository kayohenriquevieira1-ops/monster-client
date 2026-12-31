package com.monsterclient.client.hud;

import com.monsterclient.client.MonsterClientMod;
import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Deque;
import java.util.Locale;

public class HudRenderer {
    private final Keystrokes keystrokes = new Keystrokes();
    private static final int[] CPS_COLORS = {0xFFFFFF, 0xC27BFF, 0xFF5555, 0x40E8FF, 0x55FF7F};
    private Object cachedWorld;
    private int cachedTick = -1, screenWidth, lastFps = -1, lastPing = -2, lastCombo = -1, cpsKey = -1;
    private double reachValue = Double.NaN;
    private String fpsText, pingText, coords, biome, facingText, comboText, reachText, cpsText;
    private net.minecraft.util.EnumFacing lastFacing;
    private List<String> potions;
    private Board board;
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
        screenWidth = event.resolution.getScaledWidth();
        render();
    }

    /** Called from the Forge overlay Text event; all HUD elements honor their module toggles. */
    public void render() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.gameSettings.showDebugInfo
                || mc.currentScreen instanceof com.monsterclient.client.gui.HudEditor) return;
        long now = System.currentTimeMillis();
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000L) leftClicks.removeFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000L) rightClicks.removeFirst();

        // Position, biome, potions and scoreboard only change on game ticks.
        if (mc.theWorld != cachedWorld || mc.thePlayer.ticksExisted != cachedTick) {
            cachedWorld = mc.theWorld;
            cachedTick = mc.thePlayer.ticksExisted;
            coords = null;
            biome = null;
            potions = null;
            board = null;
        }

        FontRenderer f = mc.fontRendererObj;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        try {
            if (ClientConfig.isEnabled("FPS")) {
                int fps = Minecraft.getDebugFPS();
                if (fps != lastFps) { lastFps = fps; fpsText = "FPS: " + fps; }
                drawModule(f, "FPS", fpsText, 5);
            }
            if (ClientConfig.isEnabled("Ping")) {
                int ping = -1;
                if (mc.getNetHandler() != null) {
                    net.minecraft.client.network.NetworkPlayerInfo info =
                            mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                    if (info != null) ping = info.getResponseTime();
                }
                if (ping != lastPing || pingText == null) {
                    lastPing = ping;
                    pingText = "Ping: " + (ping < 0 ? "--" : ping + "ms");
                }
                drawModule(f, "Ping", pingText, 17);
            }
            if (ClientConfig.isEnabled("CPS")) renderCps(f, leftClicks.size(), rightClicks.size());
            if (ClientConfig.isEnabled("Coords")) {
                if (coords == null) coords = String.format(Locale.US, "XYZ: %.1f %.1f %.1f",
                        mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
                drawModule(f, "Coords", coords, 41);
            }
            if (ClientConfig.isEnabled("Keys")) {
                Integer kx = ClientConfig.hudX.get("Keys"), ky = ClientConfig.hudY.get("Keys");
                keystrokes.draw(mc, kx == null ? 100 : kx, ky == null ? 53 : ky, leftClicks.size(), rightClicks.size());
            }
            if (ClientConfig.isEnabled("Biome")) {
                if (biome == null) biome = "Biome: " + mc.theWorld.getBiomeGenForCoords(mc.thePlayer.getPosition()).biomeName;
                drawModule(f, "Biome", biome, 65);
            }
            if (ClientConfig.isEnabled("Direction")) {
                net.minecraft.util.EnumFacing facing = mc.thePlayer.getHorizontalFacing();
                if (facing != lastFacing) {
                    lastFacing = facing;
                    facingText = "Facing: " + facing.getName().toUpperCase(Locale.US);
                }
                drawModule(f, "Direction", facingText, 77);
            }
            if (ClientConfig.isEnabled("Armor")) drawArmor(mc, f);
            if (ClientConfig.isEnabled("Potions")) {
                if (potions == null) potions = potionLines(mc);
                Integer saved = ClientConfig.hudY.get("Potions");
                int y = saved == null ? 101 : saved;
                for (int i = 0; i < potions.size(); i++, y += 12) drawModuleAt(f, "Potions", potions.get(i), y);
            }
            if (ClientConfig.isEnabled("Combo Counter")) {
                if (MonsterClientMod.comboCount != lastCombo) {
                    lastCombo = MonsterClientMod.comboCount;
                    comboText = "Combo: " + lastCombo;
                }
                drawModule(f, "Combo Counter", comboText, 113);
            }
            if (ClientConfig.isEnabled("Reach Display")) {
                if (MonsterClientMod.lastReach != reachValue) {
                    reachValue = MonsterClientMod.lastReach;
                    reachText = String.format(Locale.US, "Reach: %.2fm", reachValue);
                }
                drawModule(f, "Reach Display", reachText, 125);
            }
            if (ClientConfig.isEnabled("Scoreboard")) drawScoreboard(mc, f);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private List<String> potionLines(Minecraft mc) {
        List<String> lines = new ArrayList<String>();
        for (Object obj : mc.thePlayer.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) obj;
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) continue;
            int seconds = effect.getDuration() / 20;
            String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
            lines.add(I18n.format(potion.getName()) + level + "  "
                    + (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60));
        }
        return lines;
    }

    private void renderCps(FontRenderer f, int left, int right) {
        boolean showLeft = ClientConfig.getSetting("CPS", "Exibir Esquerdo", 0) == 0;
        boolean showRight = ClientConfig.getSetting("CPS", "Exibir Direito", 0) == 0;
        if (!showLeft && !showRight) return;
        boolean compact = ClientConfig.getSetting("CPS", "Formato", 0) == 1;
        int key = left * 4000 + right * 8 + (showLeft ? 4 : 0) + (showRight ? 2 : 0) + (compact ? 1 : 0);
        if (key != cpsKey) {
            cpsKey = key;
            cpsText = (compact ? "" : "CPS ") + (showLeft ? (compact ? "L " : "L: ") + left : "")
                    + (showLeft && showRight ? "  " : "")
                    + (showRight ? (compact ? "R " : "R: ") + right : "");
        }
        Integer x = ClientConfig.hudX.get("CPS"), y = ClientConfig.hudY.get("CPS");
        int scaleMode = ClientConfig.getSetting("CPS", "Escala", 1);
        float scale = scaleMode == 0 ? 0.85F : (scaleMode == 2 ? 1.2F : 1.0F);
        int color = CPS_COLORS[Math.max(0, Math.min(CPS_COLORS.length - 1, ClientConfig.getSetting("CPS", "Cor", 0)))];
        int opacity = Math.max(0, Math.min(10, ClientConfig.getSetting("CPS", "Opacidade", 6)));
        boolean neon = ClientConfig.getSetting("CPS", "Estilo", 0) == 1;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x == null ? 5 : x, y == null ? 29 : y, 0.0F);
        GlStateManager.scale(scale, scale, 1.0F);
        int width = f.getStringWidth(cpsText) + 7;
        if (ClientConfig.getSetting("CPS", "Mostrar Fundo", 0) == 0 && opacity > 0) {
            RenderUtils.roundedRect(-3, -2, width, 12, 2, (opacity * 255 / 10) << 24);
            if (neon) RenderUtils.rect(-1, 10, width - 4, 1, 0xFFA855F7);
        }
        f.drawStringWithShadow(cpsText, 0, 0, color);
        GlStateManager.popMatrix();
    }

    private void drawModule(FontRenderer f, String key, String value, int defaultY) {
        Integer saved = ClientConfig.hudY.get(key);
        drawModuleAt(f, key, value, saved == null ? defaultY : saved);
    }

    private void drawModuleAt(FontRenderer f, String key, String value, int y) {
        Integer saved = ClientConfig.hudX.get(key);
        int x = saved == null ? 5 : saved;
        if ("FPS".equals(key) || "Ping".equals(key)) {
            RenderUtils.roundedRect(x - 3, y - 2, f.getStringWidth(value) + 7, 12, 2, 0x66000000);
        }
        f.drawStringWithShadow(value, x, y, 0xFFFFFF);
    }

    /** Armor icons with the vanilla durability bar and the remaining percentage. */
    private void drawArmor(Minecraft mc, FontRenderer f) {
        int x = ClientConfig.hudX.containsKey("Armor") ? ClientConfig.hudX.get("Armor") : 5;
        int y = ClientConfig.hudY.containsKey("Armor") ? ClientConfig.hudY.get("Armor") : 89;
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.thePlayer.getCurrentArmor(i);
            if (stack == null) continue;
            GlStateManager.enableRescaleNormal();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
            mc.getRenderItem().renderItemOverlays(f, stack, x, y);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableLighting();
            if (stack.getMaxDamage() > 0) {
                int percent = 100 * (stack.getMaxDamage() - stack.getItemDamage()) / stack.getMaxDamage();
                f.drawStringWithShadow(percent + "%", x + 18, y + 4, percent <= 15 ? 0xFF5555 : 0xFFFFFF);
            }
            x += 46;
        }
    }

    /** Scoreboard lines, rebuilt once per tick. */
    private static final class Board {
        String title;
        final List<String> names = new ArrayList<String>();
        final List<String> points = new ArrayList<String>();
        int width;
    }

    private Board buildBoard(Minecraft mc, FontRenderer f) {
        Board result = new Board();
        Scoreboard board = mc.theWorld.getScoreboard();
        ScoreObjective objective = board.getObjectiveInDisplaySlot(1);
        ScorePlayerTeam own = board.getPlayersTeam(mc.thePlayer.getName());
        if (own != null) {
            // Team-specific sidebar (slots 3 to 18), used by some minigames.
            int color = own.getChatFormat().getColorIndex();
            if (color >= 0 && board.getObjectiveInDisplaySlot(3 + color) != null)
                objective = board.getObjectiveInDisplaySlot(3 + color);
        }
        if (objective == null) return result;

        List<Score> scores = new ArrayList<Score>();
        for (Object value : board.getSortedScores(objective)) {
            Score score = (Score) value;
            if (score.getPlayerName() != null && !score.getPlayerName().startsWith("#")) scores.add(score);
        }
        if (scores.size() > 15) scores = scores.subList(scores.size() - 15, scores.size());

        result.title = objective.getDisplayName();
        result.width = f.getStringWidth(result.title);
        for (Score score : scores) {
            String name = ScorePlayerTeam.formatPlayerName(board.getPlayersTeam(score.getPlayerName()), score.getPlayerName());
            result.names.add(name);
            result.points.add(String.valueOf(score.getScorePoints()));
            result.width = Math.max(result.width, f.getStringWidth(name + ": " + score.getScorePoints()));
        }
        return result;
    }

    /** Same content and order as the vanilla sidebar, at the position chosen in the editor. */
    private void drawScoreboard(Minecraft mc, FontRenderer f) {
        if (board == null) board = buildBoard(mc, f);
        if (board.title == null) return;
        Integer savedX = ClientConfig.hudX.get("Scoreboard"), savedY = ClientConfig.hudY.get("Scoreboard");
        int x = savedX == null ? -1 : savedX;
        int y = savedY == null ? 5 : savedY;
        if (x < 0) x = Math.max(5, screenWidth - board.width - 5);

        Gui.drawRect(x - 2, y - 2, x + board.width + 2, y + 10 * (board.names.size() + 1), 0x50000000);
        f.drawString(board.title, x + (board.width - f.getStringWidth(board.title)) / 2, y, 0xFFFFFF);
        // getSortedScores is ascending; the sidebar shows the highest first.
        for (int i = board.names.size() - 1; i >= 0; i--) {
            y += 10;
            f.drawString(board.names.get(i), x, y, 0xFFFFFF);
            f.drawString(board.points.get(i), x + board.width - f.getStringWidth(board.points.get(i)), y, 0xFF5555);
        }
    }
}
