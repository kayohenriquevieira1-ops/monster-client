package com.pvpclient.mixin;
import com.monsterclient.ui.GuiMonsterMainMenu;
import com.monsterclient.ui.MonsterMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
 @Inject(method="startGame",at=@At("HEAD"))
 private void pocketpvp$onStartGame(CallbackInfo ci){System.out.println("[POCKETPVP-MIXIN] Minecraft.startGame interceptado.");}
 @Inject(method="displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V",at=@At("HEAD"),cancellable=true,require=0)
 private void pocketpvp$replaceMainMenu(GuiScreen screen,CallbackInfo ci){
  if(screen instanceof GuiMainMenu||screen instanceof MonsterMainMenu){
   ((Minecraft)(Object)this).displayGuiScreen(new GuiMonsterMainMenu());ci.cancel();
  }
 }
}