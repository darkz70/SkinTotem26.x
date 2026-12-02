package com.darkz.skintotem.paper.command;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.darkz.skintotem.paper.skin.SkinData;
import com.darkz.skintotem.paper.util.Messages;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * /skintotem — справка, состояние, ресурспак, скины, перезагрузка.
 */
public final class SkinTotemCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS =
        List.of("help", "info", "pack", "skin", "refresh", "reload");

    private final VdsSkinTotemPlugin plugin;

    public SkinTotemCommand(VdsSkinTotemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = this.plugin.messages();
        if (!sender.hasPermission("vdsskintotem.use")) {
            sender.sendMessage(messages.get("no-permission"));
            return true;
        }
        if (args.length == 0) {
            help(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> help(sender);
            case "info" -> info(sender);
            case "pack" -> pack(sender, args);
            case "skin" -> skin(sender, args);
            case "refresh" -> refresh(sender, args);
            case "reload" -> reload(sender);
            default -> sender.sendMessage(messages.get("unknown-command"));
        }
        return true;
    }

    private void help(CommandSender sender) {
        Messages messages = this.plugin.messages();
        sender.sendMessage(messages.get("help.header"));
        for (int i = 1; i <= 7; i++) {
            sender.sendMessage(messages.get("help." + i));
        }
        sender.sendMessage(messages.get("help.tip"));
    }

    private void info(CommandSender sender) {
        Messages messages = this.plugin.messages();
        sender.sendMessage(messages.get("info.header"));
        sender.sendMessage(messages.get("info.model", this.plugin.settings().replaceModel
            ? (this.plugin.settings().russian() ? "голова игрока (ресурспак)" : "player head (resource pack)")
            : (this.plugin.settings().russian() ? "без замены модели" : "model not replaced")));
        sender.sendMessage(messages.get("info.players",
            Bukkit.getOnlinePlayers().size(), this.plugin.lastSweepCount()));
        sender.sendMessage(messages.get("info.cache",
            this.plugin.skinCache().size(), this.plugin.skinService().pendingCount()));
        sender.sendMessage(messages.get("info.pack",
            this.plugin.packUrl(),
            this.plugin.settings().packEnabled ? messages.plain("info.enabled") : messages.plain("info.disabled")));
    }

    private void pack(CommandSender sender, String[] args) {
        Messages messages = this.plugin.messages();
        if (!this.plugin.settings().packEnabled) {
            sender.sendMessage(messages.get("pack.disabled"));
            return;
        }
        if (args.length >= 2) {
            String target = args[1];
            if ("all".equalsIgnoreCase(target)) {
                if (!sender.hasPermission("vdsskintotem.admin")) {
                    sender.sendMessage(messages.get("no-permission"));
                    return;
                }
                for (Player player : Bukkit.getOnlinePlayers()) {
                    this.plugin.sendPack(player);
                }
                sender.sendMessage(messages.get("pack.all", Bukkit.getOnlinePlayers().size()));
                return;
            }
            Player player = Bukkit.getPlayerExact(target);
            if (player == null) {
                sender.sendMessage(messages.get("skin.unknown", target));
                return;
            }
            this.plugin.sendPack(player);
            sender.sendMessage(messages.get("pack.sent"));
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.get("pack.url", this.plugin.packUrl()));
            return;
        }
        this.plugin.sendPack(player);
        player.sendMessage(messages.get("pack.sent"));
        player.sendMessage(messages.get("pack.url", this.plugin.packUrl()));
    }

    private void skin(CommandSender sender, String[] args) {
        Messages messages = this.plugin.messages();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.get("skin.only-players"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(messages.get("help.4"));
            return;
        }
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.getType() != Material.TOTEM_OF_UNDYING) {
            sender.sendMessage(messages.get("skin.no-totem"));
            return;
        }

        String raw = args[1];
        if ("clear".equalsIgnoreCase(raw) || "reset".equalsIgnoreCase(raw)) {
            held.unsetData(DataComponentTypes.PROFILE);
            player.getInventory().setItemInMainHand(held);
            sender.sendMessage(messages.get("skin.cleared"));
            return;
        }

        String nickname = com.darkz.skintotem.paper.skin.SkinNameParser.normalize(raw);
        if (nickname == null) {
            sender.sendMessage(messages.get("skin.unknown", raw));
            return;
        }

        SkinData cached = this.plugin.skinService().cachedByName(nickname);
        if (cached != null) {
            applyHeld(player, cached);
            sender.sendMessage(messages.get("skin.applied", cached.name()));
            return;
        }

        sender.sendMessage(messages.get("skin.loading", nickname));
        this.plugin.skinService().fetch(nickname).thenAccept(data -> Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (data == null) {
                sender.sendMessage(messages.get("skin.unknown", nickname));
                return;
            }
            applyHeld(player, data);
            sender.sendMessage(messages.get("skin.applied", data.name()));
        }));
    }

    private void applyHeld(Player player, SkinData data) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (this.plugin.stamper().applySkin(held, data)) {
            player.getInventory().setItemInMainHand(held);
        }
    }

    private void refresh(CommandSender sender, String[] args) {
        Messages messages = this.plugin.messages();
        if (!sender.hasPermission("vdsskintotem.admin")) {
            sender.sendMessage(messages.get("no-permission"));
            return;
        }
        this.plugin.skinCache().clear();
        this.plugin.skinCache().save();
        int updated = this.plugin.stamper().sweep(true);
        sender.sendMessage(messages.get("refresh.done", updated));
    }

    private void reload(CommandSender sender) {
        Messages messages = this.plugin.messages();
        if (!sender.hasPermission("vdsskintotem.admin")) {
            sender.sendMessage(messages.get("no-permission"));
            return;
        }
        this.plugin.reloadEverything();
        sender.sendMessage(messages.get("reload.done"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if ("pack".equals(sub)) {
                List<String> names = new ArrayList<>();
                names.add("all");
                Bukkit.getOnlinePlayers().forEach(player -> names.add(player.getName()));
                return filter(names, args[1]);
            }
            if ("skin".equals(sub)) {
                List<String> names = new ArrayList<>();
                names.add("clear");
                Bukkit.getOnlinePlayers().forEach(player -> names.add(player.getName()));
                return filter(names, args[1]);
            }
            if ("refresh".equals(sub)) {
                return filter(List.of(), args[1]);
            }
        }
        return List.of();
    }

    private static List<String> filter(List<String> source, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : source) {
            if (value.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(value);
            }
        }
        return result;
    }
}
