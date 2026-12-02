package com.darkz.skintotem.paper.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Все настройки плагина из config.yml. Пересоздаётся при /skintotem reload,
 * сервисы читают настройки через {@code plugin.settings()}.
 */
public final class PluginSettings {

    public final String language;

    public final int skinCacheMinutes;
    public final boolean mojangApiEnabled;
    public final String defaultUsername;
    public final boolean useCustomNames;
    public final boolean keepExistingProfile;
    public final int updateIntervalTicks;

    public final boolean replaceModel;
    public final double dollScale;
    public final double dollRotationY;
    public final double dollOffsetX;
    public final double dollOffsetY;
    public final double dollOffsetZ;

    public final boolean soundsEnabled;
    public final String soundActivation;
    public final float soundVolume;
    public final float soundPitch;

    public final boolean packEnabled;
    public final ResourcePackMode packMode;
    public final java.util.UUID packId;
    public final boolean packRemindOnDecline;
    public final int packJoinDelayTicks;
    public final boolean packBuiltinServer;
    public final String packBind;
    public final int packPort;
    public final String packPublicAddress;
    public final String packUrlOverride;
    public final String packPromptRu;
    public final String packPromptEn;
    public final int packMinFormat;
    public final int packMaxFormat;

    private PluginSettings(FileConfiguration config) {
        this.language = config.getString("general.language", "ru");

        this.skinCacheMinutes = clamp(config.getInt("skins.cache-minutes", 10), 1, 1440);
        this.mojangApiEnabled = config.getBoolean("skins.mojang-api", true);
        this.defaultUsername = config.getString("skins.default-username", "");
        this.useCustomNames = config.getBoolean("skins.use-custom-names", true);
        this.keepExistingProfile = config.getBoolean("skins.keep-existing-profile", true);
        this.updateIntervalTicks = clamp(config.getInt("skins.update-interval-ticks", 40), 0, 20 * 60);

        this.replaceModel = config.getBoolean("doll.replace-model", true);
        this.dollScale = clamp(config.getDouble("doll.scale", 1.0D), 0.1D, 4.0D);
        this.dollRotationY = config.getDouble("doll.rotation-y", 0.0D);
        this.dollOffsetX = clamp(config.getDouble("doll.offset-x", 0.0D), -0.5D, 0.5D);
        this.dollOffsetY = clamp(config.getDouble("doll.offset-y", 0.0D), -0.5D, 0.5D);
        this.dollOffsetZ = clamp(config.getDouble("doll.offset-z", 0.0D), -0.5D, 0.5D);

        this.soundsEnabled = config.getBoolean("sounds.enabled", false);
        this.soundActivation = config.getString("sounds.activation", "minecraft:item.totem.use");
        this.soundVolume = (float) clamp(config.getDouble("sounds.volume", 1.0D), 0.0D, 4.0D);
        this.soundPitch = (float) clamp(config.getDouble("sounds.pitch", 1.0D), 0.1D, 4.0D);

        this.packEnabled = config.getBoolean("resource-pack.enabled", true);
        this.packBuiltinServer = config.getBoolean("resource-pack.builtin-server", true);
        this.packBind = config.getString("resource-pack.bind", "0.0.0.0");
        this.packPort = clamp(config.getInt("resource-pack.port", 8080), 1, 65535);
        this.packPublicAddress = config.getString("resource-pack.public-address", "");
        this.packUrlOverride = config.getString("resource-pack.url", "");
        this.packMode = ResourcePackMode.parse(
            config.getString("resource-pack.mode", ""),
            config.getBoolean("resource-pack.force", false)
        );
        this.packId = parsePackId(config.getString("resource-pack.id", ""));
        this.packRemindOnDecline = config.getBoolean("resource-pack.remind-on-decline", true);
        this.packJoinDelayTicks = clamp(config.getInt("resource-pack.join-delay-ticks", 10), 0, 20 * 60);
        this.packPromptRu = config.getString("resource-pack.prompt-ru", "");
        this.packPromptEn = config.getString("resource-pack.prompt-en", "");
        this.packMinFormat = clamp(config.getInt("resource-pack.min-format", 84), 1, 9999);
        this.packMaxFormat = clamp(config.getInt("resource-pack.max-format", 97), 1, 9999);
    }

    public static PluginSettings load(JavaPlugin plugin) {
        plugin.reloadConfig();
        return new PluginSettings(plugin.getConfig());
    }

    public boolean russian() {
        return !"en".equalsIgnoreCase(this.language);
    }

    public String packPrompt() {
        String prompt = russian() ? this.packPromptRu : this.packPromptEn;
        if (prompt == null || prompt.isBlank()) {
            prompt = this.packPromptRu;
        }
        return prompt == null ? "" : prompt;
    }

    /** ID пака: клиент запоминает решение по нему и больше не спрашивает. */
    public static final java.util.UUID DEFAULT_PACK_ID =
        java.util.UUID.fromString("9f1c9b4e-3f7a-4c1d-8d2e-6b5a4c3d2e1f");

    private static java.util.UUID parsePackId(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT_PACK_ID;
        }
        try {
            return java.util.UUID.fromString(raw.trim());
        } catch (IllegalArgumentException exception) {
            return DEFAULT_PACK_ID;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
