package com.monsterclient.video;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

/** OptiFine-inspired, vanilla 1.8.9 style video submenu. */
public class GuiMonsterVideoSubMenu extends GuiScreen {
    public enum Category { DETAILS, ANIMATIONS, PERFORMANCE }
    private final GuiScreen parent;
    private final Category category;
    private int particleIndex;

    public GuiMonsterVideoSubMenu(GuiScreen parent, Category category) {
        this.parent = parent;
        this.category = category;
    }

    @Override public void initGui() {
        buttonList.clear();
        int w = Math.min(300, width - 24);
        int x = (width - w) / 2;
        int half = (w - 8) / 2;
        int y = Math.max(42, height / 6);
        if (category == Category.DETAILS) {
            addToggle(0, x, y, half, "Weather", MonsterVideoConfig.weather); 
            addToggle(1, x + half + 8, y, half, "Fog", MonsterVideoConfig.fog);
            addToggle(2, x, y + 26, half, "Sky", MonsterVideoConfig.sky);
        } else if (category == Category.ANIMATIONS) {
            addToggle(0, x, y, half, "Smart Animations", MonsterVideoConfig.smartAnimations);
            particleIndex = MonsterVideoConfig.renderParticles.ordinal();
            buttonList.add(new GuiButton(1, x + half + 8, y, half, 20, "Particles: " + MonsterVideoConfig.renderParticles.name()));
        } else {
            addToggle(0, x, y, half, "Fast Math", MonsterVideoConfig.fastMath);
            addToggle(1, x + half + 8, y, half, "Smooth FPS", MonsterVideoConfig.smoothFps);
            buttonList.add(new GuiButton(2, x, y + 26, w, 20, "Chunk Updates: " + MonsterVideoConfig.chunkUpdates));
        }
        buttonList.add(new GuiButton(200, width / 2 - 100, height - 28, 200, 20, "Done"));
    }

    private void addToggle(int id, int x, int y, int w, String label, boolean enabled) {
        buttonList.add(new GuiButton(id, x, y, w, 20, label + ": " + (enabled ? "ON" : "OFF")));
    }

    @Override protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 200) { mc.displayGuiScreen(parent); return; }
        if (category == Category.DETAILS) {
            if (button.id == 0) MonsterVideoConfig.weather = !MonsterVideoConfig.weather;
            if (button.id == 1) MonsterVideoConfig.fog = !MonsterVideoConfig.fog;
            if (button.id == 2) MonsterVideoConfig.sky = !MonsterVideoConfig.sky;
        } else if (category == Category.ANIMATIONS) {
            if (button.id == 0) MonsterVideoConfig.smartAnimations = !MonsterVideoConfig.smartAnimations;
            if (button.id == 1) {
                particleIndex = (particleIndex + 1) % MonsterVideoConfig.ParticleMode.values().length;
                MonsterVideoConfig.renderParticles = MonsterVideoConfig.ParticleMode.values()[particleIndex];
            }
        } else {
            if (button.id == 0) MonsterVideoConfig.fastMath = !MonsterVideoConfig.fastMath;
            if (button.id == 1) MonsterVideoConfig.smoothFps = !MonsterVideoConfig.smoothFps;
            if (button.id == 2) MonsterVideoConfig.chunkUpdates = MonsterVideoConfig.chunkUpdates % 5 + 1;
        }
        MonsterVideoConfig.save();
        initGui();
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        String title = category == Category.DETAILS ? "Details" : category == Category.ANIMATIONS ? "Animations" : "Performance";
        drawCenteredString(fontRendererObj, title, width / 2, 20, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public void onGuiClosed() { MonsterVideoConfig.save(); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
