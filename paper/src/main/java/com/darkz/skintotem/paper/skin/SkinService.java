package com.darkz.skintotem.paper.skin;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.darkz.skintotem.paper.util.Json;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.bukkit.entity.Player;

/**
 * Загрузка скинов: быстрый путь — профиль уже зашедшего игрока (без HTTP),
 * медленный — запрос к Mojang API для ников из наковальни.
 */
public final class SkinService {

    private static final String USER_AGENT = "VDSSkinTotem/1.0 (Paper 26.2)";
    private static final long FAILURE_BACKOFF_MILLIS = 60_000L;

    private final VdsSkinTotemPlugin plugin;
    private final SkinCache cache;
    private final HttpClient http;
    private final ExecutorService executor;
    private final Set<String> pending = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> failedUntil = new ConcurrentHashMap<>();

    public SkinService(VdsSkinTotemPlugin plugin, SkinCache cache) {
        this.plugin = plugin;
        this.cache = cache;
        this.http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
        this.executor = Executors.newFixedThreadPool(2, runnable -> {
            Thread thread = new Thread(runnable, "VDS-SkinTotem-HTTP");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Скин зашедшего игрока: берём свойство textures прямо из его профиля,
     * без единого HTTP-запроса. Если текстуры нет — идём в кэш/сеть.
     */
    public SkinData skinOf(Player player) {
        try {
            for (ProfileProperty property : player.getPlayerProfile().getProperties()) {
                if ("textures".equals(property.getName()) && property.getValue() != null) {
                    SkinData data = new SkinData(
                        player.getUniqueId(),
                        player.getName(),
                        property.getValue(),
                        property.getSignature(),
                        System.currentTimeMillis()
                    );
                    this.cache.put(data);
                    return data;
                }
            }
        } catch (RuntimeException exception) {
            this.plugin.getLogger().log(Level.FINE, "Не удалось прочитать профиль " + player.getName(), exception);
        }

        SkinData cached = this.cache.byUuid(player.getUniqueId()).orElse(null);
        if (cached != null) {
            if (!cached.fresh(ttlMillis())) {
                request(player.getName());
            }
            return cached;
        }

        SkinData byName = this.cache.byName(player.getName()).orElse(null);
        if (byName != null) {
            this.cache.put(byName);
            return byName;
        }

        request(player.getName());
        return null;
    }

    /** Скин по нику: свежий кэш сразу, устаревший — сразу и обновляем в фоне. */
    public SkinData cachedByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        Optional<SkinData> cached = this.cache.byName(name);
        if (cached.isPresent()) {
            SkinData data = cached.get();
            if (!data.fresh(ttlMillis())) {
                request(name);
            }
            return data;
        }
        request(name);
        return null;
    }

    /** Асинхронно загружает скин, если он ещё не запрошен и не «в бане» после ошибки. */
    public void request(String name) {
        if (name == null || name.isBlank() || !this.plugin.settings().mojangApiEnabled) {
            return;
        }
        String key = name.toLowerCase(Locale.ROOT);
        Long until = this.failedUntil.get(key);
        if (until != null && until > System.currentTimeMillis()) {
            return;
        }
        if (!this.pending.add(key)) {
            return;
        }
        this.executor.submit(() -> {
            try {
                fetchBlocking(name);
                this.failedUntil.remove(key);
            } catch (RuntimeException exception) {
                this.failedUntil.put(key, System.currentTimeMillis() + FAILURE_BACKOFF_MILLIS);
                this.plugin.getLogger().log(Level.FINE, "Не удалось загрузить скин " + name, exception);
            } finally {
                this.pending.remove(key);
            }
        });
    }

    /** Принудительная загрузка (используется командой /skintotem skin). */
    public CompletableFuture<SkinData> fetch(String name) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return fetchBlocking(name);
            } catch (RuntimeException exception) {
                return null;
            }
        }, this.executor);
    }

    private SkinData fetchBlocking(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        SkinData cached = this.cache.byName(trimmed).orElse(null);
        if (cached != null && cached.fresh(ttlMillis())) {
            return cached;
        }

        String encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8);
        String lookupBody = get("https://api.mojang.com/users/profiles/minecraft/" + encoded);
        String id = Json.string(lookupBody, "id");
        if (id == null || id.length() != 32) {
            this.failedUntil.put(trimmed.toLowerCase(Locale.ROOT), System.currentTimeMillis() + FAILURE_BACKOFF_MILLIS);
            return null;
        }

        String profileBody = get("https://sessionserver.mojang.com/session/minecraft/profile/" + id);
        int texturesIndex = Json.indexOfKey(profileBody, "textures");
        String value = Json.string(profileBody, "value", Math.max(0, texturesIndex));
        String signature = Json.string(profileBody, "signature", Math.max(0, texturesIndex));
        String profileName = Json.string(profileBody, "name");
        if (value == null) {
            this.failedUntil.put(trimmed.toLowerCase(Locale.ROOT), System.currentTimeMillis() + FAILURE_BACKOFF_MILLIS);
            return null;
        }

        SkinData data = new SkinData(
            uuidFromDashless(id),
            profileName == null ? trimmed : profileName,
            value,
            signature,
            System.currentTimeMillis()
        );
        this.cache.put(data);
        return data;
    }

    private String get(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET()
                .build();
            HttpResponse<String> response = this.http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                return null;
            }
            return response.body();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception exception) {
            return null;
        }
    }

    private long ttlMillis() {
        return TimeUnit.MINUTES.toMillis(this.plugin.settings().skinCacheMinutes);
    }

    public void shutdown() {
        this.executor.shutdownNow();
    }

    public int pendingCount() {
        return this.pending.size();
    }

    static UUID uuidFromDashless(String raw) {
        if (raw == null || raw.length() != 32) {
            return null;
        }
        String dashed = raw.substring(0, 8) + "-" + raw.substring(8, 12) + "-" + raw.substring(12, 16)
            + "-" + raw.substring(16, 20) + "-" + raw.substring(20, 32);
        try {
            return UUID.fromString(dashed);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
