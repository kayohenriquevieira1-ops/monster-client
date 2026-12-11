package com.pvpclient.mixin;

import com.monsterclient.video.GuiMonsterVideoSubMenu;
import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.io.IOException;
import java.util.List;

@Mixin(GuiVideoSettings.class)
public abstract class MixinGuiVideoSettings extends GuiScreen {
    @Shadow @Final protected List<GuiButton> buttonList;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void monsterclient$addVideoButtons(CallbackInfo ci) {
        MonsterVideoConfig.load(mc.mcDataDir);
        int gap = 4;
        int total = Math.min(width - 12, 3 * 104 + 2 * gap);
        int buttonW = (total - 2 * gap) / 3;
        int startX = (width - total) / 2;
        int y = height - 52;
        buttonList.add(new GuiButton(9100, startX, y, buttonW, 20, "Details..."));
        buttonList.add(new GuiButton(9101, startX + buttonW + gap, y, buttonW, 20, "Animations..."));
        buttonList.add(new GuiButton(9102, startX + (buttonW + gap) * 2, y, buttonW, 20, "Performance..."));
        int quickY = height - 29;
        int quickW = Math.max(54, (width - 24) / 4);
        buttonList.add(new GuiButton(9110, 8, quickY, quickW, 20, "Weather " + (MonsterVideoConfig.weather ? "ON" : "OFF")));
        buttonList.add(new GuiButton(9111, 12 + quickW, quickY, quickW, 20, "Fog " + (MonsterVideoConfig.fog ? "ON" : "OFF")));
        buttonList.add(new GuiButton(9112, 16 + quickW * 2, quickY, quickW, 20, "Sky " + (MonsterVideoConfig.sky ? "ON" : "OFF")));
        buttonList.add(new GuiButton(9113, 20 + quickW * 3, quickY, quickW, 20, "FastMath " + (MonsterVideoConfig.fastMath ? "ON" : "OFF")));
        // Move the native Done button above the two added rows.
        for (GuiButton b : buttonList) if (b.id == 200) b.yPosition = height - 76;
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void monsterclient$handleVideoButtons(GuiButton button, CallbackInfo ci) throws IOException {
        if (button.id >= 9100 && button.id <= 9102) {
            GuiMonsterVideoSubMenu.Category category = button.id == 9100 ? GuiMonsterVideoSubMenu.Category.DETAILS
                    : button.id == 9101 ? GuiMonsterVideoSubMenu.Category.ANIMATIONS : GuiMonsterVideoSubMenu.Category.PERFORMANCE;
            mc.displayGuiScreen(new GuiMonsterVideoSubMenu((GuiScreen) (Object) this, category));
            ci.cancel();
        } else if (button.id >= 9110 && button.id <= 9113) {
            if (button.id == 9110) MonsterVideoConfig.weather = !MonsterVideoConfig.weather;
            if (button.id == 9111) MonsterVideoConfig.fog = !MonsterVideoConfig.fog;
            if (button.id == 9112) MonsterVideoConfig.sky = !MonsterVideoConfig.sky;
            if (button.id == 9113) MonsterVideoConfig.fastMath = !MonsterVideoConfig.fastMath;
            MonsterVideoConfig.save();
            mc.displayGuiScreen((GuiScreen) (Object) this);
            ci.cancel();
        }
    }
}
