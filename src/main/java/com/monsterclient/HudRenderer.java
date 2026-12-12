package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * HUD do client. Cada elemento (FPS/CPS, teclas, poções, armadura, monitor) tem posição própria,
 * editável no editor de HUD. A posição é uma fração do espaço livre da tela (0 = canto esquerdo/topo,
 * 1 = canto direito/base), então funciona em qualquer tamanho de tela.
 */
public class HudRenderer {

    public static final int E_INFO = 0, E_KEYS = 1, E_POTIONS = 2, E_ARMOR = 3, E_MONITOR = 4, COUNT = 5;
    private static final String[] NAMES = {"FPS e CPS", "Teclas", "Poções", "Armadura", "Monitor"};

    private static ItemStack[] dummyArmor;

    public static String name(int id) { return NAMES[id]; }

    public static boolean enabled(int id) {
        switch (id) {
            case E_INFO: return Settings.showFps || Settings.showCps;
            case E_KEYS: return Settings.showKeys;
            case E_POTIONS: return Settings.showPotions;
            case E_ARMOR: return Settings.showArmor;
            default: return Settings.showMonitor;
        }
    }

    // ---------------------------------------------------------------- textos

    private static String infoText(boolean ref) {
        StringBuilder sb = new StringBuilder();
        if (Settings.showFps) sb.append(ref ? "000" : String.valueOf(Minecraft.getDebugFPS())).append(" FPS");
        if (Settings.showFps && Settings.showCps) sb.append("  |  ");
        if (Settings.showCps) {
            sb.append(ref ? "00 | 00" : ClickTracker.leftCps() + " | " + ClickTracker.rightCps()).append(" CPS");
        }
        return sb.toString();
    }

    private static String[] monitorLines(boolean ref) {
        if (ref) {
            return new String[]{"FPS 000  min 000", "RAM 0000/0000 MB", "Entidades 000  Ocultas 000"};
        }
        Minecraft mc = Minecraft.getMinecraft();
        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory() / 1048576L;
        long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
        int ents = mc.theWorld != null ? mc.theWorld.loadedEntityList.size() : 0;
        return new String[]{
                "FPS " + Minecraft.getDebugFPS() + "  min " + Features.minFps(),
                "RAM " + used + "/" + max + " MB",
                "Entidades " + ents + "  Ocultas " + Features.hiddenCount()
        };
    }

    private static class Line {
        final String text;
        final int color;
        Line(String text, int color) { this.text = text; this.color = color; }
    }

    private static List<Line> potionLines(boolean preview) {
        List<Line> out = new ArrayList<Line>();
        if (preview) {
            out.add(new Line("Velocidade II  1:30", 0xFF4ADE80));
            out.add(new Line("Força  0:45", UiUtil.WHITE));
            return out;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return out;
        Collection<PotionEffect> effects = mc.thePlayer.getActivePotionEffects();
        if (effects == null) return out;
        for (PotionEffect e : effects) {
            Potion p = Potion.potionTypes[e.getPotionID()];
            if (p == null) continue;
            String name = I18n.format(e.getEffectName());
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            out.add(new Line(name + "  " + Potion.getDurationString(e),
                    e.getDuration() < 200 ? 0xFFF87171 : UiUtil.WHITE));
        }
        return out;
    }

    // ---------------------------------------------------------------- tamanho e posição

    /** Tamanho do elemento em unidades de GUI, sem o zoom do HUD. {0,0} = nada para desenhar. */
    public static int[] size(int id, boolean preview) {
        FontRenderer fr = Minecraft.getMinecraft().fontRendererObj;
        switch (id) {
            case E_INFO:
                return new int[]{fr.getStringWidth(infoText(true)) + 10,
                        (Settings.showFps && Settings.showCps) ? 35 : 16};
            case E_KEYS:
                return new int[]{60, 76};
            case E_POTIONS: {
                List<Line> l = potionLines(preview);
                if (l.isEmpty()) return new int[]{0, 0};
                int w = 0;
                for (Line x : l) w = Math.max(w, fr.getStringWidth(x.text));
                return new int[]{w + 10, l.size() * 17 - 3};
            }
            case E_ARMOR:
                return new int[]{58, 78};
            default: {
                int w = 0;
                for (String s : monitorLines(true)) w = Math.max(w, fr.getStringWidth(s));
                return new int[]{w + 10, 40};
            }
        }
    }

    /** Canto superior esquerdo do elemento na tela (unidades de GUI). */
    public static float[] origin(int id, int[] sz, int sw, int sh) {
        float s = Settings.hudScale;
        return new float[]{
                Settings.hudX[id] * Math.max(0f, sw - sz[0] * s),
                Settings.hudY[id] * Math.max(0f, sh - sz[1] * s)
        };
    }

    public static void drawAt(int id, int[] sz, int sw, int sh, boolean preview) {
        float s = Settings.hudScale;
        float[] o = origin(id, sz, sw, sh);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(o[0], o[1], 0f);
            GlStateManager.scale(s, s, 1f);
            GlStateManager.enableBlend();
            draw(id, preview);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    // ---------------------------------------------------------------- desenho (origem em 0,0)

    private static void key(FontRenderer fr, int x, int y, int w, int h, String label, boolean down) {
        UiUtil.roundedRect(x, y, w, h, 3, down ? 0xDD8B5CF6 : UiUtil.PANEL);
        fr.drawStringWithShadow(label, x + (w - fr.getStringWidth(label)) / 2f, y + (h - 8) / 2f,
                down ? UiUtil.WHITE : UiUtil.GRAY);
    }

    public static void draw(int id, boolean preview) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fr = mc.fontRendererObj;
        switch (id) {
            case E_INFO: {
                String fpsText = Settings.showFps ? Minecraft.getDebugFPS() + " FPS" : "";
                String cpsText = Settings.showCps
                        ? ClickTracker.leftCps() + " LMB  " + ClickTracker.rightCps() + " RMB"
                        : "";
                int y = 0;
                if (!fpsText.isEmpty()) {
                    int w = fr.getStringWidth(fpsText) + 12;
                    UiUtil.roundedRect(0, y, w, 16, 4, UiUtil.PANEL);
                    fr.drawStringWithShadow(fpsText, 6f, 4f, UiUtil.PURPLE_LIGHT);
                    y += 19;
                }
                if (!cpsText.isEmpty()) {
                    int w = fr.getStringWidth(cpsText) + 12;
                    UiUtil.roundedRect(0, y, w, 16, 4, UiUtil.PANEL);
                    fr.drawStringWithShadow(cpsText, 6f, 4f, UiUtil.PURPLE_LIGHT);
                }
                break;
            }
            case E_KEYS: {
                GameSettings gs = mc.gameSettings;
                int k = 18, g = 2;
                key(fr, k + g, 0, k, k, "W", !preview && gs.keyBindForward.isKeyDown());
                key(fr, 0, k + g, k, k, "A", !preview && gs.keyBindLeft.isKeyDown());
                key(fr, k + g, k + g, k, k, "S", !preview && gs.keyBindBack.isKeyDown());
                key(fr, 2 * (k + g), k + g, k, k, "D", !preview && gs.keyBindRight.isKeyDown());
                int bw = 29;
                int by = 2 * (k + g);
                String left = Settings.showCpsInKeys ? "L " + (preview ? 0 : ClickTracker.leftCps()) : "LMB";
                String right = Settings.showCpsInKeys ? "R " + (preview ? 0 : ClickTracker.rightCps()) : "RMB";
                key(fr, 0, by, bw, k, left, !preview && gs.keyBindAttack.isKeyDown());
                key(fr, bw + g, by, bw, k, right, !preview && gs.keyBindUseItem.isKeyDown());
                boolean jump = !preview && gs.keyBindJump.isKeyDown();
                UiUtil.roundedRect(0, 62, 60, 10, 3, jump ? 0xDD8B5CF6 : UiUtil.PANEL);
                Gui_drawLine(17, 66, 43, jump ? UiUtil.WHITE : UiUtil.GRAY);
                break;
            }
            case E_POTIONS: {
                List<Line> lines = potionLines(preview);
                int y = 0;
                for (Line l : lines) {
                    int w = fr.getStringWidth(l.text) + 10;
                    UiUtil.roundedRect(0, y, w, 14, 4, UiUtil.PANEL);
                    fr.drawStringWithShadow(l.text, 5f, y + 3f, l.color);
                    y += 17;
                }
                break;
            }
            case E_ARMOR:
                drawArmor(mc, fr, preview);
                break;
            default: {
                int[] sz = size(E_MONITOR, false);
                UiUtil.roundedRect(0, 0, sz[0], sz[1], 4, UiUtil.PANEL);
                String[] lines = monitorLines(false);
                Runtime rt = Runtime.getRuntime();
                boolean highRam = (rt.totalMemory() - rt.freeMemory()) > rt.maxMemory() * 0.85;
                for (int i = 0; i < lines.length; i++) {
                    int c = (i == 1 && highRam) ? 0xFFF87171 : UiUtil.PURPLE_LIGHT;
                    fr.drawStringWithShadow(lines[i], 5f, 4f + i * 12f, c);
                }
                break;
            }
        }
    }

    private static void Gui_drawLine(int x0, int y, int x1, int color) {
        net.minecraft.client.gui.Gui.drawRect(x0, y, x1, y + 2, color);
    }

    private static ItemStack[] dummies() {
        if (dummyArmor == null) {
            dummyArmor = new ItemStack[]{
                    new ItemStack(Items.diamond_helmet), new ItemStack(Items.diamond_chestplate),
                    new ItemStack(Items.diamond_leggings), new ItemStack(Items.diamond_boots)};
        }
        return dummyArmor;
    }

    private static void drawArmor(Minecraft mc, FontRenderer fr, boolean preview) {
        for (int i = 0; i < 4; i++) {
            ItemStack st = preview ? dummies()[i] : (mc.thePlayer == null ? null : mc.thePlayer.inventory.armorInventory[3 - i]);
            if (st == null) continue;
            int y = i * 20;
            UiUtil.roundedRect(0, y, 58, 18, 4, UiUtil.PANEL);
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(st, 2, y + 1);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
            if (st.isItemStackDamageable()) {
                int max = st.getMaxDamage();
                int pct = max <= 0 ? 100 : (max - st.getItemDamage()) * 100 / max;
                int col = pct > 50 ? 0xFF4ADE80 : pct > 20 ? 0xFFFACC15 : 0xFFF87171;
                fr.drawStringWithShadow(pct + "%", 24f, y + 5f, col);
            }
        }
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    // ---------------------------------------------------------------- evento

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo || mc.gameSettings.hideGUI) return;
        try {
            ScaledResolution res = event.resolution;
            int sw = res.getScaledWidth();
            int sh = res.getScaledHeight();
            for (int id = 0; id < COUNT; id++) {
                if (!enabled(id)) continue;
                int[] sz = size(id, false);
                if (sz[0] <= 0) continue;
                drawAt(id, sz, sw, sh, false);
            }
        } catch (Throwable t) {
            Diag.hud(t);
        }
    }
}
