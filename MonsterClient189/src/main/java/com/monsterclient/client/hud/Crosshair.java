package com.monsterclient.client.hud;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

/** The custom crosshair, drawn the same way in game and in its editor. Visual only. */
public final class Crosshair {
    public static final String NAME = "Custom Crosshair";
    /** The first three keep the numbers saved by older versions. */
    public static final String[] STYLES = {"Classic", "Dot", "Circle", "Minimal", "Cross", "Dynamic", "Compact", "Custom"};
    public static final String[] COLORS = {"Roxo neon", "Branco", "Vermelho", "Ciano", "Verde", "Amarelo", "Rosa", "Preto"};
    private static final int[] RGB = {0x9D00FF, 0xFFFFFF, 0xFF4040, 0x40E8FF, 0x55FF7F, 0xFFE14D, 0xFF77C8, 0x000000};

    private static float spread;
    private static long lastFrame;

    private Crosshair() {}

    public static int get(String key, int fallback) { return ClientConfig.getSetting(NAME, key, fallback); }

    private static int argb(String key, int fallback) {
        int alpha = Math.max(1, Math.min(10, get("Opacidade", 10))) * 255 / 10;
        return (alpha << 24) | RGB[Math.max(0, Math.min(RGB.length - 1, get(key, fallback)))];
    }

    private static float expansion(Minecraft mc) {
        float target = 0;
        if (mc.thePlayer != null && get("Estilo", 0) == 5) {
            double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX, dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
            float power = get("Intensidade", 5) / 5.0F;
            if (get("DinMovimento", 0) == 0) target += (float) Math.min(1.0, Math.sqrt(dx * dx + dz * dz) * 4) * 3;
            if (get("DinPulo", 0) == 0 && !mc.thePlayer.onGround) target += 3;
            if (get("DinAtaque", 0) == 0 && mc.thePlayer.isSwingInProgress) target += 3;
            target *= power;
        }
        long now = Minecraft.getSystemTime();
        float step = Math.min(1.0F, (now - lastFrame) * get("Velocidade", 5) / 500.0F);
        lastFrame = now;
        spread += (target - spread) * step;
        return spread;
    }

    /** cx and cy are the exact center, in GUI units; unit is the size of one screen pixel. */
    public static void draw(Minecraft mc, float cx, float cy) {
        int style = Math.max(0, Math.min(STYLES.length - 1, get("Estilo", 0)));
        float size = Math.max(2, Math.min(20, get("Tamanho", 8)));
        float t = Math.max(1, Math.min(8, get("Espessura", 2)));
        float gap = get("Espaco", -1);
        if (gap < 0) gap = Math.max(2, (int) size / 3);
        int color = argb("Cor", 0), second = argb("Cor2", 1);
        float outline = get("Contorno", 1) == 0 ? Math.max(1, get("LarguraContorno", 1)) * 0.5F : 0;
        gap += expansion(mc);
        float horizontal = get("LinhaH", -1) < 0 ? size : get("LinhaH", -1);
        float vertical = get("LinhaV", -1) < 0 ? size : get("LinhaV", -1);

        switch (style) {
            case 1:
                box(cx - t / 2, cy - t / 2, t, t, color, outline);
                break;
            case 2:
                ring(cx, cy, size + spread, t, color, outline);
                if (get("Ponto", 1) == 0) dot(cx, cy, second, outline);
                break;
            case 3:
                arms(cx, cy, Math.max(2, horizontal / 2), Math.max(2, vertical / 2), gap, 1.0F, color, outline, true);
                break;
            case 4:
                box(cx - t / 2, cy - vertical, t, vertical * 2, color, outline);
                box(cx - horizontal, cy - t / 2, horizontal * 2, t, color, outline);
                break;
            case 6: {
                float d = gap + 1;
                box(cx - t / 2, cy - d - t, t, t, color, outline);
                box(cx - t / 2, cy + d, t, t, color, outline);
                box(cx - d - t, cy - t / 2, t, t, color, outline);
                box(cx + d, cy - t / 2, t, t, color, outline);
                dot(cx, cy, second, outline);
                break;
            }
            default:
                arms(cx, cy, horizontal, vertical, gap, t, color, outline, style != 7 || get("LinhaTopo", 0) == 0);
                if (get("Ponto", 1) == 0) dot(cx, cy, second, outline);
        }
        GlStateManager.color(1, 1, 1, 1);
    }

    /** Four lines starting "gap" from the center; horizontal/vertical measure from the center. */
    private static void arms(float cx, float cy, float horizontal, float vertical, float gap, float t,
                             int color, float outline, boolean top) {
        float h = Math.max(1, horizontal - Math.max(2, (int) horizontal / 3));
        float v = Math.max(1, vertical - Math.max(2, (int) vertical / 3));
        if (top) box(cx - t / 2, cy - gap - v, t, v, color, outline);
        box(cx - t / 2, cy + gap, t, v, color, outline);
        box(cx - gap - h, cy - t / 2, h, t, color, outline);
        box(cx + gap, cy - t / 2, h, t, color, outline);
    }

    private static void dot(float cx, float cy, int color, float outline) {
        float d = Math.max(1, Math.min(6, get("TamanhoPonto", 2)));
        box(cx - d / 2, cy - d / 2, d, d, color, outline);
    }

    private static void box(float x, float y, float w, float h, int color, float outline) {
        if (outline > 0) {
            RenderUtils.rect(x - outline, y - outline, w + outline * 2, h + outline * 2,
                    (color & 0xFF000000) | (argb("CorContorno", 7) & 0xFFFFFF));
        }
        RenderUtils.rect(x, y, w, h, color);
    }

    private static void ring(float cx, float cy, float radius, float t, int color, float outline) {
        int steps = 48;
        for (int i = 0; i < steps; i++) {
            double a = Math.PI * 2 * i / steps;
            box(cx + (float) Math.cos(a) * radius - t / 2, cy + (float) Math.sin(a) * radius - t / 2, t, t, color, outline);
        }
    }
}
