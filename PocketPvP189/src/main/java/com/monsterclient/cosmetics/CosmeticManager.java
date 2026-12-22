package com.monsterclient.cosmetics;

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
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CosmeticManager {

    private static final String API_URL = "";
    private static final Map<String, PlayerCosmetics> CACHE = new ConcurrentHashMap<String, PlayerCosmetics>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    private static PlayerCosmetics localOverride = null;

    public static class PlayerCosmetics {
        public String cape = "";
        public String wings = "";
        public String bandana = "";
        public String halo = "";
        public String horns = "";
        public String ears = "";

        public boolean hasAny() {
            return !cape.isEmpty() || !wings.isEmpty() || !bandana.isEmpty()
                    || !halo.isEmpty() || !horns.isEmpty() || !ears.isEmpty();
        }
    }

    /**
     * Chamado pelo LayerMonsterCosmetics a cada frame de renderizacao.
     * Nao trava o FPS porque busca em background e usa cache em memoria.
     */
    public static PlayerCosmetics getCosmetics(EntityPlayer player) {
        if (player == null) {
            return new PlayerCosmetics();
        }

        String username = player.getName();
        if (username == null || username.isEmpty()) {
            return new PlayerCosmetics();
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (localOverride != null && mc.thePlayer != null && username.equalsIgnoreCase(mc.thePlayer.getName())) {
            return localOverride;
        }

        String key = username.toLowerCase();
        PlayerCosmetics cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        fetchAsync(username);
        return new PlayerCosmetics();
    }

    /**
     * Faz a requisicao HTTP GET em uma thread separada para nao travar o jogo.
     */
    public static void fetchAsync(final String username) {
        if (API_URL.isEmpty()) return; // sem servidor de cosmeticos configurado
        final String key = username.toLowerCase();
        if (!LOADING.add(key)) {
            return;
        }

        EXECUTOR.submit(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    String encodedUser = URLEncoder.encode(username, "UTF-8");
                    URL url = new URL(API_URL + encodedUser);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setRequestProperty("User-Agent", "MonsterClient-1.8.9");

                    int status = conn.getResponseCode();
                    if (status == 200) {
                        BufferedReader reader = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                        );
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                        reader.close();

                        PlayerCosmetics parsed = parseJson(response.toString());
                        CACHE.put(key, parsed);
                        System.out.println("[MONSTER-COSMETICS] Carregados para " + username
                                + ": cape=" + parsed.cape + ", wings=" + parsed.wings
                                + ", bandana=" + parsed.bandana + ", halo=" + parsed.halo
                                + ", horns=" + parsed.horns + ", ears=" + parsed.ears);
                    } else {
                        System.out.println("[MONSTER-COSMETICS] API retornou HTTP " + status + " para " + username);
                        CACHE.put(key, new PlayerCosmetics());
                    }
                } catch (Exception e) {
                    System.out.println("[MONSTER-COSMETICS] Falha ao carregar " + username + ": " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    CACHE.put(key, new PlayerCosmetics());
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                    LOADING.remove(key);
                }
            }
        });
    }

    private static PlayerCosmetics parseJson(String jsonText) {
        PlayerCosmetics data = new PlayerCosmetics();
        try {
            JsonObject obj = new JsonParser().parse(jsonText).getAsJsonObject();
            data.cape = getString(obj, "cape");
            data.wings = getString(obj, "wings");
            data.bandana = getString(obj, "bandana");
            data.halo = getString(obj, "halo");
            data.horns = getString(obj, "horns");
            data.ears = getString(obj, "ears");
        } catch (Exception ignored) {
        }
        return data;
    }

    private static String getString(JsonObject obj, String member) {
        if (obj.has(member) && !obj.get(member).isJsonNull()) {
            return obj.get(member).getAsString().trim();
        }
        return "";
    }

    /**
     * Limpa o cache para recarregar os cosmeticos atualizados do site.
     */
    public static void clearCache() {
        CACHE.clear();
        LOADING.clear();
    }

    /**
     * Permite testar cosmeticos localmente no seu boneco sem depender da internet.
     */
    public static void setLocalOverride(PlayerCosmetics override) {
        localOverride = override;
    }
}
