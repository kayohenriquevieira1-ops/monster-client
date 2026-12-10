package com.monsterclient.mixin;
import com.monsterclient.ui.MonsterMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(Minecraft.class)
public abstract class MinecraftMenuMixin {
 @ModifyVariable(method="displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private GuiScreen monster$replaceMainMenu(GuiScreen screen){
  if(screen instanceof GuiMainMenu&&!(screen instanceof MonsterMainMenu))return new MonsterMainMenu();
  return screen;
 }
}