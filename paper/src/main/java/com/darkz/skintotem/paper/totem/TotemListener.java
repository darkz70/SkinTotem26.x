package com.darkz.skintotem.paper.totem;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.darkz.skintotem.paper.config.ResourcePackMode;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

/**
 * Держит скины в тотемах актуальными: вход, смена слота, клики в инвентаре,
 * закрытие инвентаря и звук в момент спасения тотемом.
 */
public final class TotemListener implements Listener {

    private final VdsSkinTotemPlugin plugin;
    private final Set<UUID> declinedNotified = ConcurrentHashMap.newKeySet();

    public TotemListener(VdsSkinTotemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.declinedNotified.remove(player.getUniqueId());
        this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            this.plugin.sendPack(player);
            this.plugin.stamper().applyTo(player, false);
        }, Math.max(1L, this.plugin.settings().packJoinDelayTicks));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.declinedNotified.remove(event.getPlayer().getUniqueId());
    }

    /**
     * Игрок отказался от пака: один раз за сессию подсказываем, как включить
     * фигурки. В режиме REQUIRED клиента отключит сама игра — там не мешаем.
     */
    @EventHandler
    public void onResourcePackStatus(PlayerResourcePackStatusEvent event) {
        if (event.getStatus() != PlayerResourcePackStatusEvent.Status.DECLINED) {
            return;
        }
        if (!this.plugin.settings().packRemindOnDecline
            || this.plugin.settings().packMode == ResourcePackMode.REQUIRED) {
            return;
        }
        Player player = event.getPlayer();
        if (!this.declinedNotified.add(player.getUniqueId())) {
            return;
        }
        player.sendMessage(this.plugin.messages().get("pack.declined", this.plugin.packUrl()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        this.plugin.getServer().getScheduler().runTask(this.plugin,
            () -> this.plugin.stamper().applyTo(player, false));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryAction action = event.getAction();
        if (action == InventoryAction.NOTHING || action == InventoryAction.UNKNOWN) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        this.plugin.getServer().getScheduler().runTask(this.plugin,
            () -> this.plugin.stamper().applyTo(player, false));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        this.plugin.getServer().getScheduler().runTask(this.plugin,
            () -> this.plugin.stamper().applyTo(player, false));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (!this.plugin.settings().soundsEnabled) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        try {
            player.getWorld().playSound(
                player.getLocation(),
                this.plugin.settings().soundActivation,
                this.plugin.settings().soundVolume,
                this.plugin.settings().soundPitch
            );
        } catch (RuntimeException ignored) {
            // некорректный ключ звука в config.yml — не роняем обработчик события
        }
    }
}
