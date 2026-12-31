package com.monsterclient.ui;

import com.monsterclient.client.Brand;
import com.monsterclient.ui.lobby.LobbyRenderer;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.Sys;

import java.io.IOException;

/** Main menu: 3D lobby with the account's character, a top bar and the play panel. */
public class GuiMonsterMainMenu extends GuiScreen {
    private static final String DISCORD = "https://discord.gg/Pf4BUM47rd";
    private static final String SKIN_PAGE = "https://www.minecraft.net/msaprofile/mygames/editskin";
    private static final int BAR = 24, PANEL_HEIGHT = 102;
    private static final int MODULES = 1, OPTIONS = 2, LANGUAGE = 3, CHAT = 4, QUIT = 5,
            PROFILE = 6, SINGLE = 7, MULTI = 8, PREVIOUS = 9, NEXT = 10, LIST = 11, PLAY = 12, OPTIFINE = 13;

    private final LobbyRenderer lobby = new LobbyRenderer();
    private final MenuServers servers = new MenuServers();
    private boolean multiplayer;
    private int panelX, panelY, panelWidth, logoWidth, worlds;

    @Override
    public void initGui() {
        buttonList.clear();
        // Needed before FMLClientHandler.connectToServer when the server list was never opened.
        FMLClientHandler.instance().setupServerList();
        multiplayer = MenuServers.multiplayerMode();
        servers.load();
        worlds = countWorlds();

        panelWidth = Math.max(150, Math.min(204, Math.round(width * 0.36F)));
        panelX = width - panelWidth - 8;
        panelY = height - PANEL_HEIGHT - 8;

        logoWidth = Math.round(MenuFont.width(Brand.TITLE, 11)) + 14;
        String name = mc.getSession().getUsername();
        int chip = Math.round(MenuFont.width(name, 8)) + 28;

        String[] labels = {"Módulos", "Opções", "Idioma", "Discord", "OptiFine", "Sair"};
        String[] icons = {"puzzle", "gear", "list", "swords", "download", "close"};
        int[] ids = {MODULES, OPTIONS, LANGUAGE, CHAT, OPTIFINE, QUIT};
        float labelled = 0;
        for (String label : labels) labelled += MenuFont.width(label, 8) + 20;
        boolean showLabels = logoWidth + labelled + chip + 12 < width;
        float x = logoWidth;
        for (int i = 0; i < labels.length; i++) {
            float w = showLabels ? MenuFont.width(labels[i], 8) + 20 : 18;
            buttonList.add(new MenuButton(ids[i], x, 4, w, 16, showLabels ? labels[i] : "", icons[i], MenuButton.GHOST));
            x += w;
        }
        buttonList.add(new MenuButton(PROFILE, width - chip - 4, 4, chip, 16, "", null, MenuButton.GHOST));

        float tab = (panelWidth - 16) / 2.0F;
        addPanelButton(SINGLE, 6, 6, tab, 16, "Singleplayer", MenuButton.TAB);
        addPanelButton(MULTI, 10 + tab, 6, tab, 16, "Multiplayer", MenuButton.TAB);
        addPanelButton(PREVIOUS, panelWidth - 34, 52, 13, 13, "<", MenuButton.TAB);
        addPanelButton(NEXT, panelWidth - 20, 52, 13, 13, ">", MenuButton.TAB);
        addPanelButton(PLAY, 6, 74, panelWidth - 76, 22, "PLAY", MenuButton.PRIMARY);
        addPanelButton(LIST, panelWidth - 66, 74, 60, 22, "Lista", MenuButton.TAB);
        updateButtons();
    }

    private void addPanelButton(int id, float x, float y, float w, float h, String text, int style) {
        buttonList.add(new MenuButton(id, panelX + x, panelY + y, w, h, text, null, style));
    }

    private int countWorlds() {
        try { return mc.getSaveLoader().getSaveList().size(); }
        catch (Exception e) { return 0; }
    }

    private void updateButtons() {
        for (GuiButton raw : buttonList) {
            MenuButton button = (MenuButton) raw;
            if (button.id == SINGLE) button.selected = !multiplayer;
            if (button.id == MULTI) button.selected = multiplayer;
            if (button.id == PREVIOUS || button.id == NEXT) button.visible = multiplayer && servers.count() > 1;
            if (button.id == PLAY) button.enabled = !multiplayer || servers.selected() != null;
        }
    }

    @Override
    public void updateScreen() { servers.tick(); }

    @Override
    public void onGuiClosed() {
        servers.close();
        lobby.release();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // The character stands left of the panel, in the lower right part of the screen.
        float half = height * 0.15F;
        float characterX = Math.max(width * 0.3F, Math.min(width * 0.62F, panelX - half - 6));
        lobby.render(width, height, characterX, height * 0.63F);

        drawRect(0, 0, width, BAR, 0xB0050308);
        MenuFont.draw("MONSTER", 7, 5, 11, 0xFFFFFFFF);
        MenuFont.draw("CLIENT", 7 + MenuFont.width("MONSTER ", 11), 5, 11, 0xFFA855F7);
        RenderUtils.roundedRect(panelX, panelY, panelWidth, PANEL_HEIGHT, 7, 0xC008050D);
        drawCard();
        updateButtons();
        super.drawScreen(mouseX, mouseY, partialTicks);

        String name = mc.getSession().getUsername();
        float chipX = width - MenuFont.width(name, 8) - 32;
        lobby.character().drawHead(chipX + 5, 6, 12);
        MenuFont.draw(name, chipX + 22, 7, 8, 0xFFFFFFFF);
        MenuFont.draw(Brand.NAME + " " + Brand.VERSION, 6, height - 12, 7, 0x80FFFFFF);
    }

    private void drawCard() {
        float x = panelX + 6, y = panelY + 27, w = panelWidth - 12;
        RenderUtils.roundedRect(x, y, w, 42, 4, 0x70140D1F);
        ServerData server = servers.selected();
        if (multiplayer && server != null) {
            MenuRender.texture(servers.icon(), x + 5, y + 5, 32, 32, 0, 0, 1, 1, 0xFFFFFFFF);
            float textWidth = w - 46;
            MenuFont.draw(MenuFont.trim(server.serverName, 8.5F, textWidth), x + 42, y + 4, 8.5F, 0xFFFFFFFF);
            MenuFont.draw(MenuFont.trim(server.serverIP, 7, textWidth), x + 42, y + 16, 7, 0xFFB7AEC6);
            MenuFont.draw(MenuFont.trim(servers.status(), 7, textWidth - 30), x + 42, y + 28, 7, 0xFFC99BFA);
        } else if (multiplayer) {
            MenuFont.draw("Nenhum servidor salvo", x + 8, y + 9, 8.5F, 0xFFFFFFFF);
            MenuFont.draw("Adicione um pela Lista.", x + 8, y + 24, 7, 0xFFB7AEC6);
        } else {
            MenuFont.draw("Singleplayer", x + 8, y + 9, 8.5F, 0xFFFFFFFF);
            MenuFont.draw("Mundos salvos: " + worlds, x + 8, y + 24, 7, 0xFFB7AEC6);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case MODULES: mc.displayGuiScreen(new ClickGuiScreen()); break;
            case OPTIONS: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case LANGUAGE: mc.displayGuiScreen(new GuiLanguage(this, mc.gameSettings, mc.getLanguageManager())); break;
            case CHAT: open(DISCORD); break;
            case OPTIFINE: open("https://optifine.net/downloads"); break;
            case QUIT: mc.shutdown(); break;
            case PROFILE: open(SKIN_PAGE); break;
            case SINGLE:
            case MULTI:
                multiplayer = button.id == MULTI;
                MenuServers.saveMode(multiplayer);
                break;
            case PREVIOUS: servers.cycle(-1); break;
            case NEXT: servers.cycle(1); break;
            case LIST:
                mc.displayGuiScreen(multiplayer ? new GuiMultiplayer(this) : new GuiSelectWorld(this));
                break;
            case PLAY:
                if (!multiplayer) mc.displayGuiScreen(new GuiSelectWorld(this));
                else if (servers.selected() != null) {
                    ServerData data = servers.selected();
                    MenuServers.remember(data.serverIP);
                    // A fresh entry from the saved list keeps the resource pack preference.
                    net.minecraft.client.multiplayer.ServerList list = new net.minecraft.client.multiplayer.ServerList(mc);
                    for (int i = 0; i < list.countServers(); i++) {
                        if (list.getServerData(i).serverIP.equals(data.serverIP)) data = list.getServerData(i);
                    }
                    FMLClientHandler.instance().connectToServer(this, data);
                }
                break;
            default: break;
        }
    }

    private void open(String url) {
        try { Sys.openURL(url); }
        catch (Throwable e) { System.err.println("[MONSTERCLIENT] Nao foi possivel abrir " + url + ": " + e); }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode != 1) super.keyTyped(typedChar, keyCode);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
