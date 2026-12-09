package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Troca as telas do jogo pelas do MONSTER CLIENT. */
public class GuiEvents {

    private static final int MONSTER_BUTTON_ID = 9001;
    private static final int HUD_BUTTON_ID = 9002;

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu && Settings.customMenu) {
            event.gui = new MonsterMainMenu();
        } else if (event.gui instanceof GuiMultiplayer && Settings.customServerList) {
            GuiScreen parent = Minecraft.getMinecraft().currentScreen;
            if (parent instanceof MonsterServerScreen) {
                return;
            }
            event.gui = new MonsterServerScreen(parent != null ? parent : new MonsterMainMenu());
        }
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu) {
            event.buttonList.add(new MonsterButton(MONSTER_BUTTON_ID, event.gui.width - 76, 4, 72, 20, "Monster"));
            event.buttonList.add(new MonsterButton(HUD_BUTTON_ID, event.gui.width - 152, 4, 72, 20, "HUD"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.gui instanceof GuiIngameMenu && event.button.id == MONSTER_BUTTON_ID) {
            Minecraft.getMinecraft().displayGuiScreen(new MonsterSettingsScreen(event.gui));
            event.setCanceled(true);
        }
        if (event.gui instanceof GuiIngameMenu && event.button.id == HUD_BUTTON_ID) {
            Minecraft.getMinecraft().displayGuiScreen(new MonsterHudEditor(event.gui));
            event.setCanceled(true);
        }
    }
}
