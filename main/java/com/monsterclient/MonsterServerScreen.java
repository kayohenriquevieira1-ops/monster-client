package com.monsterclient;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenAddServer;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.OldServerPinger;
import net.minecraftforge.fml.client.FMLClientHandler;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/** Lobby de servidores: cartões grandes, rolagem por toque, ping automático. */
public class MonsterServerScreen extends MonsterScrollScreen {

    private static final int CARD_H = 46;
    private static final int GAP = 6;

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3, new ThreadFactory() {
        private int n = 0;
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Monster Pinger #" + (n++));
            t.setDaemon(true);
            return t;
        }
    });

    private final GuiScreen parent;
    private final OldServerPinger pinger = new OldServerPinger();
    private ServerList servers;
    private int[] state = new int[0]; // 0 = nada, 1 = pingando, 2 = ok, 3 = falhou
    private boolean editMode;
    private ServerData pending;

    public MonsterServerScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        if (servers == null) {
            servers = new ServerList(this.mc);
            servers.loadServerList();
            try {
                FMLClientHandler.instance().setupServerList();
            } catch (Throwable ignored) { }
            state = new int[servers.countServers()];
        }
        this.listTop = 34;
        this.listBottom = this.height - 34;

        int bw = Math.min(this.width - 16, 300);
        int x = (this.width - bw) / 2;
        int y = this.height - 28;
        int third = (bw - 2 * 6) / 3;
        this.buttonList.add(new MonsterButton(0, x, y, third, 22, "Voltar"));
        this.buttonList.add(new MonsterButton(1, x + third + 6, y, third, 22, "Adicionar"));
        this.buttonList.add(new MonsterButton(2, x + 2 * (third + 6), y, third, 22, editMode ? "Concluir" : "Editar"));
        pingAll();
    }

    private void pingAll() {
        for (int i = 0; i < servers.countServers(); i++) {
            if (state[i] == 0) startPing(i);
        }
    }

    private void startPing(final int index) {
        final ServerData data = servers.getServerData(index);
        state[index] = 1;
        data.serverMOTD = "";
        data.populationInfo = "";
        data.pingToServer = -2L;
        POOL.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    pinger.ping(data);
                    if (index < state.length) state[index] = 2;
                } catch (UnknownHostException e) {
                    data.pingToServer = -1L;
                    data.serverMOTD = "Endereço não encontrado";
                    if (index < state.length) state[index] = 3;
                } catch (Exception e) {
                    data.pingToServer = -1L;
                    data.serverMOTD = "Não foi possível conectar";
                    if (index < state.length) state[index] = 3;
                }
            }
        });
    }

    @Override
    public void updateScreen() {
        pinger.pingPendingNetworks();
    }

    @Override
    public void onGuiClosed() {
        pinger.clearPendingNetworks();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            this.mc.displayGuiScreen(parent != null ? parent : new MonsterMainMenu());
        } else if (button.id == 1) {
            pending = new ServerData("Servidor", "", false);
            this.mc.displayGuiScreen(new GuiScreenAddServer(this, pending));
        } else if (button.id == 2) {
            editMode = !editMode;
            button.displayString = editMode ? "Concluir" : "Editar";
        }
    }

    /** Chamado pela tela de adicionar servidor. */
    @Override
    public void confirmClicked(boolean result, int id) {
        if (result && pending != null && pending.serverIP != null && !pending.serverIP.trim().isEmpty()) {
            servers.addServerData(pending);
            servers.saveServerList();
            int[] n = new int[servers.countServers()];
            System.arraycopy(state, 0, n, 0, Math.min(state.length, n.length));
            state = n;
        }
        pending = null;
        this.mc.displayGuiScreen(this);
    }

    @Override
    protected int contentHeight() {
        int n = servers == null ? 0 : servers.countServers();
        return n * (CARD_H + GAP) + 6;
    }

    @Override
    protected void drawHeader(int mouseX, int mouseY) {
        UiUtil.drawCenteredScaled("SERVIDORES", this.width / 2f, 12, 1.5f, UiUtil.PURPLE_LIGHT);
    }

    private int cardX() {
        return (this.width - cardW()) / 2;
    }

    private int cardW() {
        return Math.min(this.width - 16, 300);
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, int top) {
        FontRenderer fr = this.mc.fontRendererObj;
        int n = servers.countServers();
        if (n == 0) {
            UiUtil.drawCenteredScaled("Nenhum servidor ainda.", this.width / 2f, listTop + 20, 1f, UiUtil.GRAY);
            UiUtil.drawCenteredScaled("Toque em Adicionar para começar.", this.width / 2f, listTop + 34, 1f, UiUtil.GRAY);
            return;
        }
        int x = cardX();
        int w = cardW();
        for (int i = 0; i < n; i++) {
            int y = top + 3 + i * (CARD_H + GAP);
            if (y + CARD_H < listTop || y > listBottom) continue; // não desenha o que está fora da tela
            ServerData d = servers.getServerData(i);
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + CARD_H
                    && mouseY >= listTop && mouseY < listBottom;
            UiUtil.panel(x, y, w, CARD_H, 6, hover ? UiUtil.PURPLE_LIGHT : 0xFF3F2F66, hover ? 0xEE2A1850 : 0xEE170D2C);

            int right = x + w - 8;
            if (editMode) {
                UiUtil.roundedRect(right - 22, y + 12, 22, 22, 5, 0xFFB91C1C);
                UiUtil.drawCenteredScaled("X", right - 11, y + 19, 1f, UiUtil.WHITE);
                right -= 28;
            }

            String name = fr.trimStringToWidth(d.serverName, right - x - 70);
            fr.drawStringWithShadow(name, x + 8, y + 7, UiUtil.WHITE);

            String sub;
            int subColor = UiUtil.GRAY;
            if (state[i] == 1) {
                sub = "Conectando...";
            } else {
                sub = d.serverMOTD == null ? "" : d.serverMOTD.replace("\n", " ");
            }
            fr.drawStringWithShadow(fr.trimStringToWidth(sub, right - x - 16), x + 8, y + 20, subColor);

            String ip = fr.trimStringToWidth(d.serverIP, right - x - 16);
            fr.drawStringWithShadow(ip, x + 8, y + 33, 0xFF7B6FA0);

            if (state[i] == 2) {
                String pop = d.populationInfo == null ? "" : d.populationInfo;
                fr.drawStringWithShadow(pop, right - fr.getStringWidth(pop), y + 7, UiUtil.PURPLE_LIGHT);
                long p = d.pingToServer;
                int pc = p < 80 ? 0xFF4ADE80 : p < 160 ? 0xFFFACC15 : 0xFFF87171;
                String ps = p + " ms";
                fr.drawStringWithShadow(ps, right - fr.getStringWidth(ps), y + 33, pc);
            } else if (state[i] == 3) {
                String s = "offline";
                fr.drawStringWithShadow(s, right - fr.getStringWidth(s), y + 33, 0xFFF87171);
            }
        }
    }

    @Override
    protected void contentClicked(int mouseX, int mouseY, int top) {
        int x = cardX();
        int w = cardW();
        if (mouseX < x || mouseX >= x + w) return;
        int rel = mouseY - top - 3;
        if (rel < 0) return;
        int i = rel / (CARD_H + GAP);
        if (rel % (CARD_H + GAP) >= CARD_H) return;
        if (i >= servers.countServers()) return;

        if (editMode) {
            if (mouseX >= x + w - 8 - 22 - 4) { // área do X, um pouco generosa para o dedo
                servers.removeServerData(i);
                servers.saveServerList();
                int[] n = new int[servers.countServers()];
                for (int k = 0, j = 0; k < state.length; k++) {
                    if (k == i) continue;
                    if (j < n.length) n[j++] = state[k];
                }
                state = n;
            }
            return;
        }
        ServerData target = servers.getServerData(i);
        try {
            FMLClientHandler.instance().connectToServer(this, target);
        } catch (Throwable t) {
            this.mc.displayGuiScreen(new GuiConnecting(this, this.mc, target));
        }
    }
}
