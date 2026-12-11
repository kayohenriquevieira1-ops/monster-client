package com.pvpclient.mixin;

import com.monsterclient.video.GuiMonsterVideoSubMenu;
import com.monsterclient.video.MonsterVideoConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.io.IOException;
import java.util.List;

@Mixin(GuiVideoSettings.class)
public abstract class MixinGuiVideoSettings extends GuiScreen {

    @Inject(method = "initGui", at = @At("RETURN"))
    private void monsterclient$addVideoButtons(CallbackInfo ci) {
        MonsterVideoConfig.load(mc.mcDataDir);
        int gap = 4;
        int total = Math.min(width - 12, 3 * 104 + 2 * gap);
        int buttonW = (total - 2 * gap) / 3;
        int startX = (width - total) / 2;
        int y = height - 54;
        buttonList.add(new GuiButton(9100, startX, y, buttonW, 20, "Details..."));
        buttonList.add(new GuiButton(9101, startX + buttonW + gap, y, buttonW, 20, "Animations..."));
        buttonList.add(new GuiButton(9102, startX + (buttonW + gap) * 2, y, buttonW, 20, "Performance..."));
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void monsterclient$handleVideoButtons(GuiButton button, CallbackInfo ci) throws IOException {
        if (button.id >= 9100 && button.id <= 9102) {
            GuiMonsterVideoSubMenu.Category category = button.id == 9100 ? GuiMonsterVideoSubMenu.Category.DETAILS
                    : button.id == 9101 ? GuiMonsterVideoSubMenu.Category.ANIMATIONS : GuiMonsterVideoSubMenu.Category.PERFORMANCE;
            mc.displayGuiScreen(new GuiMonsterVideoSubMenu((GuiScreen) (Object) this, category));
            ci.cancel();

    }
}
