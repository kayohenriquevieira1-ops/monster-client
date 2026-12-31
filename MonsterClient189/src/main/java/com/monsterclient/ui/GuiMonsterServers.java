package com.monsterclient.ui;

import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import javax.xml.bind.DatatypeConverter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Server list as cards. It only replaces the look: saved servers (servers.dat), ping, LAN
 * discovery, add/edit/direct screens and the connection are the game's own.
 */
public class GuiMonsterServers extends GuiScreen {
    private static final int JOIN = 1, ADD = 2, EDIT = 3, DELETE = 4, UP = 5, DOWN = 6,
            DIRECT = 7, REFRESH = 8, BACK = 9;
    private static final int HEADER = 30, CARD = 46, GAP = 5;
    private static final ResourceLocation UNKNOWN = new ResourceLocation("textures/misc/unknown_server.png");
    private static final ExecutorService PINGS = Executors.newFixedThreadPool(4, new ThreadFactory() {
        @Override public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "Monster Client server ping");
            thread.setDaemon(true);
            return thread;
        }
    });

    private enum Pending { NONE, ADD, EDIT, DELETE, DIRECT }

    private static final class Icon {
        String data, stored;
        ResourceLocation texture;
    }

    private final GuiScreen parent;
    private final OldServerPinger pinger = new OldServerPinger();
    private final Map<ServerData, Icon> icons = new HashMap<ServerData, Icon>();
    private ServerList servers;
    private LanServerDetector.LanServerList lan;
    private LanServerDetector.ThreadLanServerFind lanThread;
    private List<LanServerDetector.LanServer> lanServers = new ArrayList<LanServerDetector.LanServer>();
    private Pending pending = Pending.NONE;
    private ServerData editing;
    private int selected = -1, listX, listY, listW, listH;
    private float scroll, shownScroll;
    private boolean pressed, dragging;
    private int pressX, pressY;
    private float pressScroll;
    private String tooltip;

    public GuiMonsterServers(GuiScreen parent) { this.parent = parent; }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        FMLClientHandler.instance().setupServerList();
        if (servers == null) {
            servers = new ServerList(mc);
            servers.loadServerList();
            for (int i = 0; i < servers.countServers(); i++) servers.getServerData(i).field_78841_f = false;
        }
        startLan();
        listW = Math.min(520, width - 12);
        listX = (width - listW) / 2;
        listY = HEADER + 4;

        buttonList.clear();
        boolean wide = width >= 560;
        int rows = wide ? 1 : 2;
        listH = height - listY - rows * 24 - 8;
        int[] ids = {JOIN, ADD, EDIT, DELETE, UP, DOWN, DIRECT, REFRESH, BACK};
        String[] labels = {"Entrar", "Adicionar", "Editar", "Excluir", "Subir", "Descer", "Direta", "Atualizar", "Voltar"};
        float[] weights = {1.5F, 1.2F, 0.9F, 1.0F, 0.8F, 0.9F, 0.9F, 1.2F, 0.9F};
        int perRow = wide ? ids.length : 5;
        for (int row = 0; row < rows; row++) {
            int from = row * perRow, to = Math.min(ids.length, from + perRow);
            float total = 0;
            for (int i = from; i < to; i++) total += weights[i];
            float unit = (listW - (to - from - 1) * 3) / total;
            float x = listX;
            int y = height - (rows - row) * 24 - 2;
            for (int i = from; i < to; i++) {
                float w = unit * weights[i];
                buttonList.add(new MenuButton(ids[i], x, y, w, 20, labels[i], null,
                        ids[i] == JOIN ? MenuButton.PRIMARY : MenuButton.TAB));
                x += w + 3;
            }
        }
        updateButtons();
    }

    private void startLan() {
        if (lanThread != null) return;
        lan = new LanServerDetector.LanServerList();
        try {
            lanThread = new LanServerDetector.ThreadLanServerFind(lan);
            lanThread.start();
        } catch (Exception e) {
            System.err.println("[MONSTERCLIENT] Busca de servidores LAN indisponivel: " + e);
        }
    }

    private int entries() { return servers.countServers() + lanServers.size(); }
    private boolean savedSelected() { return selected >= 0 && selected < servers.countServers(); }

    private void updateButtons() {
        for (GuiButton button : buttonList) {
            if (button.id == JOIN) button.enabled = selected >= 0 && selected < entries();
            if (button.id == EDIT || button.id == DELETE) button.enabled = savedSelected();
            if (button.id == UP) button.enabled = savedSelected() && selected > 0;
            if (button.id == DOWN) button.enabled = savedSelected() && selected < servers.countServers() - 1;
        }
    }

    @Override
    public void updateScreen() {
        if (lan != null && lan.getWasUpdated()) {
            lanServers = new ArrayList<LanServerDetector.LanServer>(lan.getLanServers());
            lan.setWasNotUpdated();
        }
        pinger.pingPendingNetworks();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (lanThread != null) {
            lanThread.interrupt();
            lanThread = null;
        }
        pinger.clearPendingNetworks();
        // Pings cancelled here are redone when the list comes back.
        for (int i = 0; i < servers.countServers(); i++) {
            ServerData data = servers.getServerData(i);
            if (data.pingToServer == -2L) data.field_78841_f = false;
        }
        for (Icon icon : icons.values()) release(icon);
        icons.clear();
    }

    private void release(Icon icon) {
        if (icon.texture != null) mc.getTextureManager().deleteTexture(icon.texture);
        icon.texture = null;
    }

    private void ping(final ServerData data) {
        if (data.field_78841_f) return;
        data.field_78841_f = true; // vanilla's "already pinged" flag
        data.pingToServer = -2L;
        data.serverMOTD = "";
        data.populationInfo = "";
        PINGS.submit(new Runnable() {
            @Override public void run() {
                try { pinger.ping(data); }
                catch (Exception e) {
                    data.pingToServer = -1L;
                    data.serverMOTD = "\u00a74Não foi possível conectar";
                }
            }
        });
    }

    private ResourceLocation icon(ServerData data) {
        String encoded = data.getBase64EncodedIconData();
        Icon icon = icons.get(data);
        if (icon == null) {
            icon = new Icon();
            icon.stored = encoded;
            icons.put(data, icon);
        }
        if (encoded != null && !encoded.equals(icon.data)) {
            // A new icon arrived with the ping: keep it in servers.dat, as vanilla does.
            boolean changed = !encoded.equals(icon.stored);
            icon.stored = encoded;
            release(icon);
            icon.data = encoded;
            try {
                icon.texture = mc.getTextureManager().getDynamicTextureLocation("monsterclient_list",
                        new DynamicTexture(TextureUtil.readBufferedImage(
                                new ByteArrayInputStream(DatatypeConverter.parseBase64Binary(encoded)))));
            } catch (Exception e) {
                System.err.println("[MONSTERCLIENT] Icone de servidor invalido: " + e);
            }
            if (changed) servers.saveServerList();
        }
        return icon.texture == null ? UNKNOWN : icon.texture;
    }

    private float maxScroll() { return Math.max(0, entries() * (CARD + GAP) - GAP - listH); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawGradientRect(0, 0, width, height, 0xFF0A0712, 0xFF17092A);
        drawGradientRect(0, height / 2, width, height, 0x00000000, 0x307E22CE);
        MenuFont.draw("MULTIPLAYER", listX + 2, 7, 13, 0xFFFFFFFF);
        String count = servers.countServers() + (servers.countServers() == 1 ? " servidor" : " servidores");
        MenuFont.draw(count, listX + listW - MenuFont.width(count, 8) - 2, 11, 8, 0xFFA59DB3);
        RenderUtils.rect(listX, HEADER - 1, listW, 1, 0x66A855F7);

        scroll = Math.max(0, Math.min(maxScroll(), scroll));
        shownScroll = dragging ? scroll : shownScroll + (scroll - shownScroll) * 0.45F;
        tooltip = null;
        int scale = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(listX * scale, mc.displayHeight - (listY + listH) * scale, listW * scale, listH * scale);
        for (int i = 0; i < entries(); i++) {
            int y = Math.round(listY + i * (CARD + GAP) - shownScroll);
            if (y + CARD < listY || y > listY + listH) continue;
            boolean hover = mouseX >= listX && mouseX < listX + listW && mouseY >= Math.max(y, listY)
                    && mouseY < Math.min(y + CARD, listY + listH);
            RenderUtils.roundedRect(listX, y, listW, CARD, 7, i == selected ? 0xF0291642 : hover ? 0xD91D1629 : 0xC8141020);
            if (i == selected) RenderUtils.roundedRect(listX, y + 8, 3, CARD - 16, 1.5F, 0xFFA855F7);
            if (i < servers.countServers()) savedCard(servers.getServerData(i), y, mouseX, mouseY, hover);
            else lanCard(lanServers.get(i - servers.countServers()), y);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (entries() == 0) {
            drawCenteredString(fontRendererObj, "Nenhum servidor salvo. Toque em Adicionar.", width / 2, listY + 20, 0xFFA59DB3);
        }
        updateButtons();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (tooltip != null) drawHoveringText(Arrays.asList(tooltip.split("\n")), mouseX, mouseY);
    }

    private void savedCard(ServerData data, int y, int mouseX, int mouseY, boolean hover) {
        ping(data);
        MenuRender.texture(icon(data), listX + 7, y + 7, 32, 32, 0, 0, 1, 1, 0xFFFFFFFF);
        boolean waiting = data.pingToServer == -2L;
        boolean offline = data.pingToServer == -1L;
        boolean otherVersion = !waiting && !offline && data.version != 47;

        // Right column: players and signal bars.
        int right = listX + listW - 9;
        int bars = waiting || offline ? 0 : data.pingToServer < 80 ? 5 : data.pingToServer < 150 ? 4
                : data.pingToServer < 300 ? 3 : data.pingToServer < 600 ? 2 : 1;
        int barColor = bars >= 4 ? 0xFF4ADE80 : bars == 3 ? 0xFFFACC15 : 0xFFF87171;
        for (int i = 0; i < 5; i++) {
            RenderUtils.rect(right - 19 + i * 4, y + 14 - (3 + i * 2), 3, 3 + i * 2, i < bars ? barColor : 0x40FFFFFF);
        }
        String state = waiting ? "Verificando..." : offline ? "Offline"
                : otherVersion ? "Versão diferente" : data.pingToServer + " ms";
        MenuFont.draw(state, right - MenuFont.width(state, 7), y + 18, 7,
                offline ? 0xFFF87171 : waiting ? 0xFFA59DB3 : 0xFFD8B4FE);
        String players = waiting || offline || data.populationInfo == null ? "" : data.populationInfo;
        if (!players.isEmpty()) {
            players = MenuFont.trim(players, 8, 90);
            float w = MenuFont.width(players, 8);
            MenuFont.draw(players, right - w, y + 30, 8, 0xFFFFFFFF);
            if (hover && data.playerList != null && !data.playerList.isEmpty()
                    && mouseX >= right - w && mouseY >= y + 28) tooltip = data.playerList;
        }

        float textWidth = listW - 47 - 100;
        String name = MenuFont.trim(data.serverName, 10, textWidth);
        MenuFont.draw(name, listX + 46, y + 4, 10, 0xFFFFFFFF);
        float used = MenuFont.width(name, 10) + 6;
        if (!data.isOnLAN() && textWidth - used > 40) {
            MenuFont.draw(MenuFont.trim(data.serverIP, 7, textWidth - used), listX + 46 + used, y + 7, 7, 0xFF8F869E);
        }
        // The description keeps the server's colors, so it uses the game font.
        List<?> lines = data.serverMOTD == null ? new ArrayList<String>()
                : fontRendererObj.listFormattedStringToWidth(data.serverMOTD, (int) textWidth);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            fontRendererObj.drawString((String) lines.get(i), listX + 46, y + 22 + i * 10, 0xFF9E97AB);
        }
    }

    private void lanCard(LanServerDetector.LanServer server, int y) {
        MenuRender.texture(UNKNOWN, listX + 7, y + 7, 32, 32, 0, 0, 1, 1, 0xFFFFFFFF);
        MenuFont.draw("Mundo na rede local", listX + 46, y + 5, 10, 0xFFFFFFFF);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(server.getServerMotd(), listW - 60),
                listX + 46, y + 22, 0xFF9E97AB);
        if (!mc.gameSettings.hideServerAddress) {
            fontRendererObj.drawString(server.getServerIpPort(), listX + 46, y + 32, 0xFF6F687A);
        }
    }

    private void connect(ServerData data) { FMLClientHandler.instance().connectToServer(this, data); }

    private void join() {
        if (selected < 0 || selected >= entries()) return;
        if (selected < servers.countServers()) connect(servers.getServerData(selected));
        else {
            LanServerDetector.LanServer server = lanServers.get(selected - servers.countServers());
            connect(new ServerData(server.getServerMotd(), server.getServerIpPort(), true));
        }
    }

    private void move(int step) {
        int target = selected + step;
        if (!savedSelected() || target < 0 || target >= servers.countServers()) return;
        servers.swapServers(selected, target);
        servers.saveServerList();
        selected = target;
        reveal();
    }

    private void reveal() {
        float top = selected * (CARD + GAP);
        if (top < scroll) scroll = top;
        else if (top + CARD > scroll + listH) scroll = top + CARD - listH;
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case JOIN: join(); break;
            case ADD:
                pending = Pending.ADD;
                editing = new ServerData("Minecraft Server", "", false);
                mc.displayGuiScreen(new GuiScreenAddServer(this, editing));
                break;
            case EDIT:
                if (!savedSelected()) break;
                pending = Pending.EDIT;
                ServerData current = servers.getServerData(selected);
                editing = new ServerData(current.serverName, current.serverIP, false);
                editing.copyFrom(current);
                mc.displayGuiScreen(new GuiScreenAddServer(this, editing));
                break;
            case DELETE:
                if (!savedSelected()) break;
                pending = Pending.DELETE;
                mc.displayGuiScreen(new GuiYesNo(this, "Excluir este servidor?",
                        "'" + servers.getServerData(selected).serverName + "' será removido da lista.",
                        "Excluir", "Cancelar", selected));
                break;
            case UP: move(-1); break;
            case DOWN: move(1); break;
            case DIRECT:
                pending = Pending.DIRECT;
                editing = new ServerData("Minecraft Server", "", false);
                mc.displayGuiScreen(new GuiScreenServerList(this, editing));
                break;
            case REFRESH: mc.displayGuiScreen(new GuiMonsterServers(parent)); break;
            case BACK: mc.displayGuiScreen(parent); break;
            default: break;
        }
    }

    @Override
    public void confirmClicked(boolean result, int id) {
        Pending action = pending;
        pending = Pending.NONE;
        if (result) {
            if (action == Pending.DIRECT) {
                connect(editing);
                return;
            }
            if (action == Pending.ADD) {
                servers.addServerData(editing);
                selected = servers.countServers() - 1;
            } else if (action == Pending.EDIT && savedSelected()) {
                ServerData target = servers.getServerData(selected);
                target.serverName = editing.serverName;
                target.serverIP = editing.serverIP;
                target.copyFrom(editing);
                target.field_78841_f = false;
            } else if (action == Pending.DELETE && savedSelected()) {
                servers.removeServerData(selected);
                selected = -1;
            }
            if (action != Pending.NONE) servers.saveServerList();
        }
        mc.displayGuiScreen(this);
    }

    private int cardAt(int x, int y) {
        if (x < listX || x >= listX + listW || y < listY || y >= listY + listH) return -1;
        float position = y - listY + shownScroll;
        int index = (int) (position / (CARD + GAP));
        return index < entries() && position - index * (CARD + GAP) < CARD ? index : -1;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button == 0 && mouseY >= listY && mouseY < listY + listH) {
            pressed = true;
            dragging = false;
            pressX = mouseX;
            pressY = mouseY;
            pressScroll = scroll;
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long elapsed) {
        if (!pressed) return;
        if (Math.abs(mouseY - pressY) > 5) dragging = true;
        if (dragging) scroll = Math.max(0, Math.min(maxScroll(), pressScroll + pressY - mouseY));
    }

    /** A tap selects; tapping the selected card again joins. Dragging only scrolls. */
    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0 && pressed) {
            pressed = false;
            int index = dragging ? -1 : cardAt(pressX, pressY);
            dragging = false;
            if (index >= 0) {
                if (index == selected) join();
                else selected = index;
            }
            return;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll = Math.max(0, Math.min(maxScroll(), scroll + (wheel > 0 ? -CARD : CARD)));
    }

    @Override
    protected void keyTyped(char typed, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
        else if (key == Keyboard.KEY_F5) mc.displayGuiScreen(new GuiMonsterServers(parent));
        else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) join();
        else if (key == Keyboard.KEY_DELETE) {
            for (GuiButton button : buttonList) if (button.id == DELETE && button.enabled) actionPerformed(button);
        } else if ((key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN) && entries() > 0) {
            if (isShiftKeyDown()) move(key == Keyboard.KEY_UP ? -1 : 1);
            else {
                selected = Math.max(0, Math.min(entries() - 1, selected + (key == Keyboard.KEY_UP ? -1 : 1)));
                reveal();
            }
        }
    }
}
