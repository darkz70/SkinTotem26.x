package com.darkz.skintotem.paper.skin;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Кэш скинов на диске (plugins/&lt;плагин&gt;/skins.yml) и в памяти.
 * Потокобезопасен: заполняется из HTTP-потоков, читается из основного.
 */
public final class SkinCache {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, SkinData> byName = new ConcurrentHashMap<>();
    private final Map<UUID, SkinData> byUuid = new ConcurrentHashMap<>();

    public SkinCache(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "skins.yml");
    }

    public void load() {
        this.byName.clear();
        this.byUuid.clear();
        if (!this.file.isFile()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.file);
        ConfigurationSection root = yaml.getConfigurationSection("skins");
        if (root == null) {
            return;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            String value = section.getString("value");
            String name = section.getString("name");
            if (value == null || name == null) {
                continue;
            }
            UUID uuid;
            try {
                String raw = section.getString("uuid", "");
                uuid = raw.isEmpty() ? offlineUuid(name) : UUID.fromString(raw);
            } catch (IllegalArgumentException exception) {
                uuid = offlineUuid(name);
            }
            SkinData data = new SkinData(
                uuid,
                name,
                value,
                section.getString("signature"),
                section.getLong("fetched", System.currentTimeMillis())
            );
            put(data);
        }
        this.plugin.getLogger().info("Кэш скинов загружен: " + this.byName.size());
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (SkinData data : this.byName.values()) {
            String path = "skins." + data.key();
            yaml.set(path + ".name", data.name());
            yaml.set(path + ".uuid", data.uuid() == null ? "" : data.uuid().toString());
            yaml.set(path + ".value", data.value());
            yaml.set(path + ".signature", data.signature());
            yaml.set(path + ".fetched", data.fetchedAt());
        }
        try {
            File parent = this.file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                this.plugin.getLogger().warning("Не удалось создать папку кэша скинов");
            }
            yaml.save(this.file);
        } catch (IOException exception) {
            this.plugin.getLogger().log(Level.WARNING, "Не удалось сохранить кэш скинов", exception);
        }
    }

    public Optional<SkinData> byName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.byName.get(name.toLowerCase(Locale.ROOT)));
    }

    public Optional<SkinData> byUuid(UUID uuid) {
        if (uuid == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.byUuid.get(uuid));
    }

    public void put(SkinData data) {
        if (data == null || data.value() == null) {
            return;
        }
        if (data.name() != null && !data.name().isBlank()) {
            this.byName.put(data.key(), data);
        }
        if (data.uuid() != null) {
            this.byUuid.put(data.uuid(), data);
        }
    }

    public int size() {
        return this.byName.size();
    }

    public Collection<SkinData> all() {
        return List.copyOf(this.byName.values());
    }

    public void clear() {
        this.byName.clear();
        this.byUuid.clear();
    }

    /** UUID офлайн-игрока (тот же алгоритм, что у офлайн-серверов). */
    public static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
