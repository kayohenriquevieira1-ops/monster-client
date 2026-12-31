package com.monsterclient.client.hud;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.gui.HudEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;

/** Counts real clicks and draws the enabled HUD elements. */
public class HudRenderer {
    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        // Press edge only, never while held.
        if (!Mouse.getEventButtonState()) return;
        click(Mouse.getEventButton());
    }

    static void click(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) Hud.LEFT.addLast(now);
        else if (button == 1) Hud.RIGHT.addLast(now);
        // Keeps the queues short even with the CPS module off.
        Hud.leftCps();
        Hud.rightCps();
    }

    @SubscribeEvent
    public void onRenderText(RenderGameOverlayEvent.Text event) {
        render(event.resolution);
    }

    public void render(ScaledResolution resolution) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.gameSettings.showDebugInfo
                || mc.currentScreen instanceof HudEditor) return;
        Hud.refresh(mc);
        GlStateManager.disableLighting();
        for (String name : Hud.NAMES) {
            if (!ClientConfig.isEnabled(name)) continue;
            int[] b = Hud.bounds(mc, name, false);
            if (b == null) continue;
            float[] p = Hud.position(name, b, resolution.getScaledWidth(), resolution.getScaledHeight());
            GlStateManager.pushMatrix();
            GlStateManager.translate(p[0], p[1], 0.0F);
            GlStateManager.scale(Hud.scale(name), Hud.scale(name), 1.0F);
            Hud.draw(mc, name, false);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
