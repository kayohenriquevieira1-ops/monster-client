package com.monsterclient.client.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/** Async in-memory membership lookup. Never performs network work on the render thread. */
public final class ClientUserManager {
    // Vazio = consulta desligada. Coloque aqui a URL do SEU projeto, terminando em "?username=".
    private static final String API_URL = "";
    private static final long OK_TTL_MS = 5 * 60 * 1000L;
    private static final long ERROR_TTL_MS = 60 * 1000L;
    private static final Pattern VALID_NAME = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");
    private static final Map<String, Entry> CACHE = new ConcurrentHashMap<String, Entry>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private ClientUserManager() {}

    private static final class Entry {
        final boolean active;
        final long expiresAt;
        Entry(boolean active, long ttl) {
            this.active = active;
            this.expiresAt = System.currentTimeMillis() + ttl;
        }
    }

    public static boolean isActive(EntityPlayer player) {
        if (player == null) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && player == mc.thePlayer) return true;
        return isActive(player.getName());
    }

    public static boolean isActive(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && username.equalsIgnoreCase(mc.thePlayer.getName())) return true;
        String key = username.toLowerCase(Locale.ROOT);
        // NPCs and fake TAB entries do not have real Minecraft names.
        if (API_URL.isEmpty() || !VALID_NAME.matcher(username).matches()) return false;
        Entry cached = CACHE.get(key);
        if (cached == null || cached.expiresAt < System.currentTimeMillis()) fetchAsync(username);
        return cached != null && cached.active;
    }

    private static void fetchAsync(final String username) {
        final String key = username.toLowerCase(Locale.ROOT);
        if (!LOADING.add(key)) return;
        EXECUTOR.submit(new Runnable() {
            @Override public void run() {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(API_URL + URLEncoder.encode(username, "UTF-8"));
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(3500);
                    connection.setReadTimeout(3500);
                    connection.setRequestProperty("User-Agent", "MonsterClient-1.8.9");
                    int status = connection.getResponseCode();
                    boolean active = false;
                    if (status == HttpURLConnection.HTTP_OK) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                        StringBuilder body = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) body.append(line);
                        reader.close();
                        JsonObject json = new JsonParser().parse(body.toString()).getAsJsonObject();
                        active = readTrue(json, "active") || readTrue(json, "recognized")
                                || readTrue(json, "clientUser") || readTrue(json, "clientBadge");
                        if (json.has("user") && json.get("user").isJsonObject()) {
                            JsonObject user = json.getAsJsonObject("user");
                            active = active || readTrue(user, "active") || readTrue(user, "recognized")
                                    || readTrue(user, "clientUser") || readTrue(user, "clientBadge");
                        }
                    }
                    CACHE.put(key, new Entry(active,
                            status == HttpURLConnection.HTTP_OK ? OK_TTL_MS : ERROR_TTL_MS));
                } catch (Exception ignored) {
                    // A failed/unknown endpoint must never falsely grant a badge.
                    CACHE.put(key, new Entry(false, ERROR_TTL_MS));
                } finally {
                    if (connection != null) connection.disconnect();
                    LOADING.remove(key);
                }
            }
        });
    }

    private static boolean readTrue(JsonObject object, String name) {
        return object.has(name) && !object.get(name).isJsonNull()
                && object.get(name).isJsonPrimitive() && object.get(name).getAsBoolean();
    }

    public static void clearCache() { CACHE.clear(); }
}
