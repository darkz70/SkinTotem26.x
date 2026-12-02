package com.darkz.skintotem.paper;

import com.darkz.skintotem.paper.command.SkinTotemCommand;
import com.darkz.skintotem.paper.config.PluginSettings;
import com.darkz.skintotem.paper.pack.PackHttpServer;
import com.darkz.skintotem.paper.pack.ResourcePackBuilder;
import com.darkz.skintotem.paper.skin.SkinCache;
import com.darkz.skintotem.paper.skin.SkinService;
import com.darkz.skintotem.paper.totem.ProfileStamper;
import com.darkz.skintotem.paper.totem.TotemListener;
import com.darkz.skintotem.paper.util.Messages;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * [VDS]Skin Totem — серверная (Paper) реализация SkinTotem.
 *
 * <p>Клиент решает, как рисовать предмет, поэтому серверный плагин не может
 * повторить полноценную 3D-модель с руками и плащом. Зато он может то, чего
 * мод не умеет: работать без клиентских модификаций у всех игроков.</p>
 *
 * <p>Как это работает:</p>
 * <ol>
 *   <li>Плагин генерирует маленький ресурспак, который подменяет модель
 *       тотема на {@code minecraft:player_head} — она берёт скин из компонента
 *       {@code minecraft:profile} предмета.</li>
 *   <li>Плагин проставляет этот компонент тотемам в инвентарях игроков:
 *       свой скин владельца либо скин игрока из названия предмета.</li>
 *   <li>Ресурспак раздаётся встроенным HTTP-сервером и отправляется клиентам
 *       при входе.</li>
 * </ol>
 */
public final class VdsSkinTotemPlugin extends JavaPlugin {

    private PluginSettings settings;
    private Messages messages;
    private SkinCache skinCache;
    private SkinService skinService;
    private ProfileStamper stamper;
    private ResourcePackBuilder packBuilder;
    private PackHttpServer packServer;
    private BukkitTask stampTask;
    private volatile int lastSweepCount;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.settings = PluginSettings.load(this);
        this.messages = new Messages(this.settings.language);

        this.skinCache = new SkinCache(this);
        this.skinCache.load();

        this.skinService = new SkinService(this, this.skinCache);
        this.stamper = new ProfileStamper(this, this.skinService);
        this.packBuilder = new ResourcePackBuilder(this);
        rebuildPack();

        if (this.settings.packEnabled && this.settings.packBuiltinServer) {
            this.packServer = new PackHttpServer(this);
            this.packServer.start();
        }

        Bukkit.getPluginManager().registerEvents(new TotemListener(this), this);

        SkinTotemCommand command = new SkinTotemCommand(this);
        PluginCommand pluginCommand = getCommand("skintotem");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        } else {
            getLogger().warning("Команда skintotem не зарегистрирована (plugin.yml повреждён?)");
        }

        restartStampTask();

        for (Player player : Bukkit.getOnlinePlayers()) {
            sendPack(player);
            this.stamper.applyTo(player, false);
        }

        getLogger().info("[VDS]Skin Totem включён. Ресурспак: " + packUrl());
    }

    @Override
    public void onDisable() {
        stopStampTask();
        if (this.packServer != null) {
            this.packServer.stop();
            this.packServer = null;
        }
        if (this.skinService != null) {
            this.skinService.shutdown();
        }
        if (this.skinCache != null) {
            this.skinCache.save();
        }
    }

    public PluginSettings settings() {
        return this.settings;
    }

    public Messages messages() {
        return this.messages;
    }

    public SkinCache skinCache() {
        return this.skinCache;
    }

    public SkinService skinService() {
        return this.skinService;
    }

    public ProfileStamper stamper() {
        return this.stamper;
    }

    public ResourcePackBuilder packBuilder() {
        return this.packBuilder;
    }

    public int lastSweepCount() {
        return this.lastSweepCount;
    }

    public boolean rebuildPack() {
        return this.packBuilder.build();
    }

    /** Публичная ссылка на zip-ресурспак. */
    public String packUrl() {
        String override = this.settings.packUrlOverride;
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String host = this.settings.packPublicAddress;
        if (host == null || host.isBlank()) {
            host = defaultPublicHost();
        }
        return "http://" + host + ":" + this.settings.packPort + PackHttpServer.PATH;
    }

    private String defaultPublicHost() {
        String ip;
        try {
            ip = Bukkit.getIp();
        } catch (RuntimeException exception) {
            ip = null;
        }
        if (ip == null || ip.isBlank() || "0.0.0.0".equals(ip) || "::".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }

    public void sendPack(Player player) {
        if (player == null || !player.isOnline() || !this.settings.packEnabled) {
            return;
        }
        String url = packUrl();
        byte[] hash = this.packBuilder.hash();
        // SILENT: без текста-подсказки и без требования — клиенты с включённым
        // автоприёмом применяют пак молча. REQUIRED: отказаться нельзя.
        Component prompt = this.settings.packMode.withPromptText()
            ? Component.text(this.settings.packPrompt())
            : null;
        try {
            player.setResourcePack(
                this.settings.packId,
                url,
                hash.length == 0 ? null : hash,
                prompt,
                this.settings.packMode.required()
            );
        } catch (RuntimeException exception) {
            getLogger().log(Level.WARNING, "Не удалось отправить ресурспак игроку " + player.getName(), exception);
        }
    }

    public void restartStampTask() {
        stopStampTask();
        int interval = this.settings.updateIntervalTicks;
        if (interval <= 0) {
            getLogger().info("[VDS]Skin Totem: автообновление тотемов отключено (update-interval-ticks: 0)");
            return;
        }
        this.stampTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            try {
                this.lastSweepCount = this.stamper.sweep(false);
            } catch (RuntimeException exception) {
                getLogger().log(Level.WARNING, "Ошибка обновления тотемов", exception);
            }
        }, 20L, interval);
    }

    private void stopStampTask() {
        if (this.stampTask != null) {
            this.stampTask.cancel();
            this.stampTask = null;
        }
    }

    /** Полная перезагрузка: config.yml, ресурспак, HTTP-сервер, скины. */
    public void reloadEverything() {
        this.settings = PluginSettings.load(this);
        this.messages = new Messages(this.settings.language);

        rebuildPack();

        if (this.packServer != null) {
            this.packServer.stop();
            this.packServer = null;
        }
        if (this.settings.packEnabled && this.settings.packBuiltinServer) {
            this.packServer = new PackHttpServer(this);
            this.packServer.start();
        }

        restartStampTask();

        for (Player player : Bukkit.getOnlinePlayers()) {
            sendPack(player);
            this.stamper.applyTo(player, true);
        }
    }
}
