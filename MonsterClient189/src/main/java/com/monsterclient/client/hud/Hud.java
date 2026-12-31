package com.monsterclient.client.hud;

import com.monsterclient.client.MonsterClientMod;
import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.Stats;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

import java.util.*;

/**
 * Every HUD element: what it shows, how big it is and how it is drawn. The game overlay and
 * the HUD editor use the same code, so the editor shows exactly what the game shows.
 */
public final class Hud {
    public static final String[] NAMES = {"FPS", "Ping", "CPS", "Keys", "Coords", "Biome", "Direction",
            "Armor", "Potions", "Scoreboard", "Combo Counter", "Reach Display", "Hit Counter",
            "Session Info", "Stopwatch", "Speed", "Motion", "Jump Counter", "Hit Delay",
            "Damage Indicator", "Target Info", "Attack Stats"};
    public static final String[] COLORS = {"Branco", "Roxo", "Vermelho", "Ciano", "Verde", "Amarelo", "Rosa", "Azul"};
    private static final int[] RGB = {0xFFFFFF, 0xC27BFF, 0xFF5555, 0x40E8FF, 0x55FF7F, 0xFFE14D, 0xFF77C8, 0x5B8CFF};
    public static final Keystrokes KEYSTROKES = new Keystrokes();

    static final Deque<Long> LEFT = new ArrayDeque<Long>(), RIGHT = new ArrayDeque<Long>();

    private static Object cachedWorld;
    private static int cachedTick = -1;
    private static final Map<String, List<String>> CACHE = new HashMap<String, List<String>>();
    private static Board board;

    private Hud() {}

    public static int leftCps() { trim(LEFT); return LEFT.size(); }
    public static int rightCps() { trim(RIGHT); return RIGHT.size(); }

    private static void trim(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000L;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.removeFirst();
    }

    // ---- style, all stored per element in moduleSettings ----

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }

    private static int get(String name, String key, int fallback) { return ClientConfig.getSetting(name, key, fallback); }

    /** Percent. CPS and Keys keep the size chosen in older versions until it is changed. */
    public static int scalePercent(String name) {
        int fallback = 100;
        if ("CPS".equals(name)) fallback = new int[]{85, 100, 120}[clamp(get(name, "Escala", 1), 0, 2)];
        if ("Keys".equals(name)) fallback = new int[]{80, 100, 130}[clamp(get(name, "Escala", 1), 0, 2)];
        return clamp(get(name, "HudScale", fallback), 50, 250);
    }

    public static float scale(String name) { return scalePercent(name) / 100.0F; }

    public static int defaultOpacity(String name) {
        return "CPS".equals(name) ? 6 : "FPS".equals(name) || "Ping".equals(name) ? 4
                : "Scoreboard".equals(name) ? 3 : 0;
    }

    public static boolean multiline(String name) {
        return "Potions".equals(name) || "Session Info".equals(name) || "Target Info".equals(name)
                || "Attack Stats".equals(name) || "Motion".equals(name);
    }

    private static int color(String name, String key, int fallback) {
        return RGB[clamp(get(name, key, fallback), 0, RGB.length - 1)];
    }

    // ---- content ----

    public static void refresh(Minecraft mc) {
        if (mc.theWorld != cachedWorld || mc.thePlayer == null || mc.thePlayer.ticksExisted != cachedTick) {
            cachedWorld = mc.theWorld;
            cachedTick = mc.thePlayer == null ? -1 : mc.thePlayer.ticksExisted;
            CACHE.clear();
            board = null;
        }
    }

    private static List<String> lines(Minecraft mc, String name) {
        // These change between ticks, so they are never cached.
        if ("CPS".equals(name)) return cps();
        if ("FPS".equals(name)) return one("FPS: " + Minecraft.getDebugFPS());
        List<String> cached = CACHE.get(name);
        if (cached == null) {
            cached = build(mc, name);
            CACHE.put(name, cached);
        }
        return cached;
    }

    private static List<String> one(String text) { return Collections.singletonList(text); }

    private static List<String> cps() {
        boolean showLeft = get("CPS", "Exibir Esquerdo", 0) == 0;
        boolean showRight = get("CPS", "Exibir Direito", 0) == 0;
        boolean compact = get("CPS", "Formato", 0) == 1;
        if (!showLeft && !showRight) return Collections.emptyList();
        return one((compact ? "" : "CPS ") + (showLeft ? (compact ? "L " : "L: ") + leftCps() : "")
                + (showLeft && showRight ? "  " : "") + (showRight ? (compact ? "R " : "R: ") + rightCps() : ""));
    }

    private static List<String> build(Minecraft mc, String name) {
        if (mc.thePlayer == null || mc.theWorld == null) return Collections.emptyList();
        if ("Ping".equals(name)) {
            NetworkPlayerInfo info = mc.getNetHandler() == null ? null
                    : mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            return one("Ping: " + (info == null ? "--" : info.getResponseTime() + "ms"));
        }
        if ("Coords".equals(name)) return one(String.format(Locale.US, "XYZ: %.1f %.1f %.1f",
                mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ));
        if ("Biome".equals(name)) return one("Biome: "
                + mc.theWorld.getBiomeGenForCoords(mc.thePlayer.getPosition()).biomeName);
        if ("Direction".equals(name)) return one("Facing: "
                + mc.thePlayer.getHorizontalFacing().getName().toUpperCase(Locale.US));
        if ("Combo Counter".equals(name)) return one("Combo: " + MonsterClientMod.comboCount);
        if ("Reach Display".equals(name)) return one(String.format(Locale.US, "Reach: %.2fm", MonsterClientMod.lastReach));
        if ("Hit Counter".equals(name)) return one("Acertos: " + Stats.hits);
        if ("Stopwatch".equals(name)) return one("Cronômetro: " + Stats.time(Stats.stopwatchMillis()));
        double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX, dy = mc.thePlayer.posY - mc.thePlayer.prevPosY,
                dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
        if ("Speed".equals(name)) return one(String.format(Locale.US, "Velocidade: %.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        if ("Motion".equals(name)) return Arrays.asList(
                String.format(Locale.US, "Motion X: %.3f", dx), String.format(Locale.US, "Motion Y: %.3f", dy),
                String.format(Locale.US, "Motion Z: %.3f", dz));
        if ("Jump Counter".equals(name)) return one("Pulos: " + Stats.jumps);
        if ("Hit Delay".equals(name)) return one("Entre acertos: " + (Stats.hitInterval < 0 ? "--" : Stats.hitInterval + " ms"));
        if ("Damage Indicator".equals(name)) {
            boolean recent = Stats.lastDamage > 0 && System.currentTimeMillis() - Stats.lastDamageTime < 3000L;
            return one("Dano: " + (recent ? String.format(Locale.US, "%.1f ❤", Stats.lastDamage / 2) : "--"));
        }
        if ("Session Info".equals(name)) {
            String server = mc.getCurrentServerData() == null ? "Um jogador" : mc.getCurrentServerData().serverIP;
            return Arrays.asList("Sessão: " + Stats.time(System.currentTimeMillis() - Stats.SESSION_START),
                    "Servidor: " + server);
        }
        if ("Target Info".equals(name)) {
            EntityLivingBase t = Stats.target;
            if (t == null || t.isDead || System.currentTimeMillis() - Stats.targetTime > 5000L) return one("Alvo: --");
            return Arrays.asList("Alvo: " + t.getName(),
                    String.format(Locale.US, "Vida: %.1f ❤  %.1fm", t.getHealth() / 2, mc.thePlayer.getDistanceToEntity(t)));
        }
        if ("Attack Stats".equals(name)) return Arrays.asList("Ataques: " + Stats.attacks,
                "Acertos: " + Stats.hits, "Maior combo: " + Stats.bestCombo);
        if ("Potions".equals(name)) {
            List<String> result = new ArrayList<String>();
            for (Object obj : mc.thePlayer.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) obj;
                Potion potion = Potion.potionTypes[effect.getPotionID()];
                if (potion == null) continue;
                String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
                result.add(I18n.format(potion.getName()) + level + "  " + Stats.time(effect.getDuration() * 50L));
            }
            return result;
        }
        return Collections.emptyList();
    }

    /** Shown only by the editor when an element has nothing to show right now. */
    private static List<String> sample(String name) {
        if ("Potions".equals(name)) return Arrays.asList("Velocidade 2  1:30", "Força  0:45");
        return one(name);
    }

    // ---- size and drawing, in the element's own coordinates (0,0 = saved position) ----

    private static List<String> visibleLines(Minecraft mc, String name, boolean editor) {
        List<String> lines = lines(mc, name);
        return lines.isEmpty() && editor ? sample(name) : lines;
    }

    /** {left, top, width, height} around the anchor, before scaling; null if there is nothing to draw. */
    public static int[] bounds(Minecraft mc, String name, boolean editor) {
        FontRenderer f = mc.fontRendererObj;
        if ("Keys".equals(name)) return new int[]{0, 0, Keystrokes.WIDTH, Keystrokes.height()};
        if ("Armor".equals(name)) return new int[]{0, 0, 184, 16};
        if ("Scoreboard".equals(name)) {
            Board b = board(mc);
            if (b.title == null) return editor ? new int[]{-2, -2, 94, 62} : null;
            return new int[]{-2, -2, b.width + 4, 10 * (b.names.size() + 1) + 2};
        }
        List<String> lines = visibleLines(mc, name, editor);
        if (lines.isEmpty()) return null;
        int width = 0;
        for (String line : lines) width = Math.max(width, f.getStringWidth(line));
        return new int[]{-3, -2, width + 7, (lines.size() - 1) * spacing(name) + 12};
    }

    private static int spacing(String name) { return clamp(get(name, "Espaco", 12), 9, 20); }

    private static void background(String name, int[] b) {
        int opacity = clamp(get(name, "Opacidade", defaultOpacity(name)), 0, 10);
        boolean shown = !"CPS".equals(name) || get(name, "Mostrar Fundo", 0) == 0;
        int radius = clamp(get(name, "Canto", 2), 0, 6);
        int style = clamp(get(name, "Estilo", 0), 0, 2);
        int accent = 0xFF000000 | color(name, "Cor2", 1);
        if (shown && opacity > 0) RenderUtils.roundedRect(b[0], b[1], b[2], b[3], radius, (opacity * 255 / 10) << 24);
        if (style == 1) RenderUtils.rect(b[0] + 2, b[1] + b[3], b[2] - 4, 1, accent);
        if (style == 2) RenderUtils.border(b[0], b[1], b[2], b[3], 1, accent);
    }

    /** Draws one element at the current origin and scale. */
    public static void draw(Minecraft mc, String name, boolean editor) {
        FontRenderer f = mc.fontRendererObj;
        int[] b = bounds(mc, name, editor);
        if (b == null) return;
        if ("Keys".equals(name)) {
            KEYSTROKES.draw(mc, leftCps(), rightCps());
            return;
        }
        if (!"Armor".equals(name)) background(name, b);
        if ("Armor".equals(name)) {
            armor(mc, f, editor);
            return;
        }
        boolean shadow = get(name, "Sombra", 0) == 0;
        if ("Scoreboard".equals(name)) {
            Board board = board(mc);
            if (board.title == null) {
                f.drawString("Scoreboard", 8, 4, 0xFFFFFF, shadow);
                return;
            }
            f.drawString(board.title, (board.width - f.getStringWidth(board.title)) / 2, 0, 0xFFFFFF, shadow);
            int y = 0;
            // getSortedScores is ascending; the sidebar shows the highest first.
            for (int i = board.names.size() - 1; i >= 0; i--) {
                y += 10;
                f.drawString(board.names.get(i), 0, y, 0xFFFFFF, shadow);
                f.drawString(board.points.get(i), board.width - f.getStringWidth(board.points.get(i)), y, 0xFF5555, shadow);
            }
            return;
        }
        int color = color(name, "Cor", 0), y = 0;
        for (String line : visibleLines(mc, name, editor)) {
            f.drawString(line, 0, y, color, shadow);
            y += spacing(name);
        }
    }

    private static void armor(Minecraft mc, FontRenderer f, boolean editor) {
        int color = color("Armor", "Cor", 0);
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableRescaleNormal();
        for (int i = 0; i < 4; i++) {
            ItemStack item = mc.thePlayer == null ? null : mc.thePlayer.inventory.armorInventory[3 - i];
            if (item == null && editor) item = new ItemStack(new net.minecraft.item.Item[]{Items.diamond_helmet,
                    Items.diamond_chestplate, Items.diamond_leggings, Items.diamond_boots}[i]);
            if (item == null) continue;
            int x = i * 46;
            GlStateManager.color(1, 1, 1, 1);
            mc.getRenderItem().renderItemAndEffectIntoGUI(item, x, 0);
            mc.getRenderItem().renderItemOverlayIntoGUI(f, item, x, 0, "");
            if (item.isItemStackDamageable()) {
                f.drawStringWithShadow(String.valueOf(item.getMaxDamage() - item.getItemDamage()), x + 18, 4, color);
            }
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableBlend();
    }

    /**
     * Screen position of an element. A position saved on a bigger screen or another GUI scale
     * is pulled back inside, without changing what is saved.
     */
    public static float[] position(String name, int[] bounds, int screenW, int screenH) {
        Integer sx = ClientConfig.hudX.get(name), sy = ClientConfig.hudY.get(name);
        float s = scale(name);
        float x = sx == null ? 5 : sx, y = sy == null ? 5 : sy;
        if ("Scoreboard".equals(name) && x < 0) x = screenW - (bounds[0] + bounds[2]) * s - 3;
        x = Math.max(-bounds[0] * s, Math.min(screenW - (bounds[0] + bounds[2]) * s, x));
        y = Math.max(-bounds[1] * s, Math.min(screenH - (bounds[1] + bounds[3]) * s, y));
        return new float[]{x, y};
    }

    // ---- scoreboard ----

    private static final class Board {
        String title;
        final List<String> names = new ArrayList<String>();
        final List<String> points = new ArrayList<String>();
        int width;
    }

    private static Board board(Minecraft mc) {
        if (board != null) return board;
        Board result = new Board();
        if (mc.theWorld == null || mc.thePlayer == null) return result;
        board = result;
        FontRenderer f = mc.fontRendererObj;
        Scoreboard data = mc.theWorld.getScoreboard();
        ScoreObjective objective = data.getObjectiveInDisplaySlot(1);
        ScorePlayerTeam own = data.getPlayersTeam(mc.thePlayer.getName());
        if (own != null) {
            // Team-specific sidebar (slots 3 to 18), used by some minigames.
            int color = own.getChatFormat().getColorIndex();
            if (color >= 0 && data.getObjectiveInDisplaySlot(3 + color) != null)
                objective = data.getObjectiveInDisplaySlot(3 + color);
        }
        if (objective == null) return result;
        List<Score> scores = new ArrayList<Score>();
        for (Object value : data.getSortedScores(objective)) {
            Score score = (Score) value;
            if (score.getPlayerName() != null && !score.getPlayerName().startsWith("#")) scores.add(score);
        }
        if (scores.size() > 15) scores = scores.subList(scores.size() - 15, scores.size());
        result.title = objective.getDisplayName();
        result.width = f.getStringWidth(result.title);
        for (Score score : scores) {
            String name = ScorePlayerTeam.formatPlayerName(data.getPlayersTeam(score.getPlayerName()), score.getPlayerName());
            result.names.add(name);
            result.points.add(String.valueOf(score.getScorePoints()));
            result.width = Math.max(result.width, f.getStringWidth(name + ": " + score.getScorePoints()));
        }
        return result;
    }
}
