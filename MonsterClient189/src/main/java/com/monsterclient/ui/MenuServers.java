package com.monsterclient.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;

import javax.xml.bind.DatatypeConverter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/** Saved servers from servers.dat, the one shown on the menu and its real ping. */
public final class MenuServers {
    private static final ResourceLocation UNKNOWN_ICON = new ResourceLocation("textures/misc/unknown_server.png");

    private final OldServerPinger pinger = new OldServerPinger();
    private ServerList list;
    private int index;
    private ServerData shown;
    private String iconData;
    private ResourceLocation icon;

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/monsterclient-menu.txt");
    }

    private static Properties read() {
        Properties properties = new Properties();
        if (file().isFile()) {
            try {
                InputStream in = new FileInputStream(file());
                try { properties.load(in); } finally { in.close(); }
            } catch (IOException e) {
                System.err.println("[MONSTERCLIENT] Nao foi possivel ler o estado do menu: " + e);
            }
        }
        return properties;
    }

    private static void write(String key, String value) {
        Properties properties = read();
        properties.setProperty(key, value);
        try {
            file().getParentFile().mkdirs();
            OutputStream out = new FileOutputStream(file());
            try { properties.store(out, "Monster Client main menu"); } finally { out.close(); }
        } catch (IOException e) {
            System.err.println("[MONSTERCLIENT] Nao foi possivel salvar o estado do menu: " + e);
        }
    }

    public static void remember(String address) { write("server", address); }
    static boolean multiplayerMode() { return !"single".equals(read().getProperty("mode")); }
    static void saveMode(boolean multiplayer) { write("mode", multiplayer ? "multi" : "single"); }

    /** Reloads the list, so edits made in the multiplayer screen show up. */
    void load() {
        list = new ServerList(Minecraft.getMinecraft());
        String last = read().getProperty("server", "");
        index = 0;
        for (int i = 0; i < list.countServers(); i++) {
            if (list.getServerData(i).serverIP.equalsIgnoreCase(last)) index = i;
        }
        refresh();
    }

    int count() { return list == null ? 0 : list.countServers(); }
    ServerData selected() { return shown; }

    void cycle(int step) {
        if (count() < 2) return;
        index = (index + step + count()) % count();
        remember(list.getServerData(index).serverIP);
        refresh();
    }

    private void refresh() {
        releaseIcon();
        shown = null;
        if (count() == 0) return;
        ServerData saved = list.getServerData(index);
        // A copy: the ping writes into it and must not touch the saved entry.
        final ServerData data = new ServerData(saved.serverName, saved.serverIP, false);
        if (saved.getBase64EncodedIconData() != null) data.setBase64EncodedIconData(saved.getBase64EncodedIconData());
        data.pingToServer = -2L;
        data.populationInfo = "";
        shown = data;
        Thread thread = new Thread("Monster Client menu ping") {
            @Override public void run() {
                try { pinger.ping(data); }
                catch (Exception e) { data.pingToServer = -1L; }
            }
        };
        thread.setDaemon(true);
        thread.start();
    }

    String status() {
        if (shown == null) return "";
        if (shown.pingToServer == -1L) return "Sem resposta";
        if (shown.pingToServer < 0L || shown.populationInfo == null || shown.populationInfo.isEmpty()) return "Verificando...";
        return net.minecraft.util.EnumChatFormatting.getTextWithoutFormattingCodes(shown.populationInfo)
                + " online  \u00b7  " + shown.pingToServer + " ms";
    }

    ResourceLocation icon() {
        String data = shown == null ? null : shown.getBase64EncodedIconData();
        if (data != null && !data.equals(iconData)) {
            releaseIcon();
            iconData = data;
            try {
                BufferedImage image = TextureUtil.readBufferedImage(
                        new ByteArrayInputStream(DatatypeConverter.parseBase64Binary(data)));
                if (image.getWidth() == 64 && image.getHeight() == 64) {
                    icon = Minecraft.getMinecraft().getTextureManager()
                            .getDynamicTextureLocation("monsterclient_server", new DynamicTexture(image));
                }
            } catch (Exception e) {
                System.err.println("[MONSTERCLIENT] Icone de servidor invalido: " + e);
            }
        }
        return icon == null ? UNKNOWN_ICON : icon;
    }

    void tick() { pinger.pingPendingNetworks(); }

    private void releaseIcon() {
        if (icon != null) Minecraft.getMinecraft().getTextureManager().deleteTexture(icon);
        icon = null;
        iconData = null;
    }

    void close() {
        pinger.clearPendingNetworks();
        releaseIcon();
    }
}
