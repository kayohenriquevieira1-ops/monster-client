package com.monsterclient.client.mixin;

import com.monsterclient.client.core.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Item Lock: ignores the drop key while holding a protected item. */
@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSPItemLock {
    @Inject(method = "dropOneItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void monster$lockItem(boolean dropAll, CallbackInfoReturnable<EntityItem> cir) {
        if (!ClientConfig.isEnabled("Item Lock")) return;
        ItemStack held = ((EntityPlayerSP) (Object) this).getHeldItem();
        if (held == null) return;
        Item item = held.getItem();
        String option = item instanceof ItemSword ? "Espada"
                : item instanceof ItemBow ? "Arco"
                : item instanceof ItemTool ? "Ferramentas"
                : item instanceof ItemFishingRod ? "Vara"
                : item == Items.golden_apple ? "Maçã dourada" : null;
        // Stored like the other switches: 0 = ON, 1 = OFF.
        if (option == null || ClientConfig.getSetting("Item Lock", option, 0) != 0) return;
        Minecraft.getMinecraft().ingameGUI.setRecordPlaying("Item travado", false);
        cir.setReturnValue(null);
    }
}
