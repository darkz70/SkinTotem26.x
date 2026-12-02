package com.darkz.skintotem.paper.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Сообщения плагина на русском и английском.
 * Цвета пишутся как {@code &a}, {@code &l} и т.п.
 */
public final class Messages {

    private static final Pattern COLOR = Pattern.compile("&([0-9a-fk-orA-FK-OR])");

    private final Map<String, String> ru = new HashMap<>();
    private final Map<String, String> en = new HashMap<>();
    private final boolean russian;

    public Messages(String language) {
        this.russian = !"en".equalsIgnoreCase(language);
        fillRu();
        fillEn();
    }

    public String get(String key, Object... args) {
        String template = (this.russian ? this.ru : this.en).getOrDefault(key, key);
        if (args.length > 0) {
            template = String.format(template, args);
        }
        return colorize(template);
    }

    /** Строка без цветовых кодов — для Component/ресурспака. */
    public String plain(String key) {
        String template = (this.russian ? this.ru : this.en).getOrDefault(key, key);
        return COLOR.matcher(template).replaceAll("");
    }

    public static String colorize(String text) {
        Matcher matcher = COLOR.matcher(text);
        return matcher.replaceAll("\u00a7$1");
    }

    private void fillRu() {
        this.ru.put("prefix", "&8[&6[VDS]Skin Totem&8] &f");
        this.ru.put("no-permission", "&cНедостаточно прав.");
        this.ru.put("unknown-command", "&cНеизвестная подкоманда. &7/skintotem help");
        this.ru.put("reload.done", "&aКонфигурация перезагружена, ресурспак пересобран.");
        this.ru.put("pack.sent", "&aРесурспак отправлен.");
        this.ru.put("pack.all", "&aРесурспак отправлен всем игрокам: &e%s&a.");
        this.ru.put("pack.disabled", "&cОтправка ресурспака отключена в config.yml.");
        this.ru.put("pack.url", "&7Ссылка на ресурспак: &b%s");
        this.ru.put("refresh.done", "&aКэш скинов очищен, обновлено предметов: &e%s&a.");
        this.ru.put("skin.only-players", "&cКоманда доступна только игрокам.");
        this.ru.put("skin.no-totem", "&cВозьмите тотем бессмертия в основную руку.");
        this.ru.put("skin.loading", "&7Загружаю скин &e%s&7...");
        this.ru.put("skin.applied", "&aТотему в руке назначен скин &e%s&a.");
        this.ru.put("skin.unknown", "&cСкин игрока &e%s&c не найден.");
        this.ru.put("skin.cleared", "&aСкин убран с тотема в руке.");
        this.ru.put("info.header", "&6[VDS]Skin Totem &7— Paper 26.2");
        this.ru.put("info.model", "&7Модель фигурки: &e%s");
        this.ru.put("info.players", "&7Игроков онлайн: &e%s&7, тотемов обновлено за проход: &e%s");
        this.ru.put("info.cache", "&7Скинов в кэше: &e%s&7, задач в очереди: &e%s");
        this.ru.put("info.pack", "&7Ресурспак: &e%s &7(%s)");
        this.ru.put("info.enabled", "&aвключён");
        this.ru.put("info.disabled", "&cвыключен");
        this.ru.put("help.header", "&6&l[VDS]Skin Totem &7— команды:");
        this.ru.put("help.1", "&e/skintotem help &7— эта справка");
        this.ru.put("help.2", "&e/skintotem info &7— состояние плагина");
        this.ru.put("help.3", "&e/skintotem pack [player|all] &7— отправить ресурспак");
        this.ru.put("help.4", "&e/skintotem skin <ник> &7— скин на тотем в руке");
        this.ru.put("help.5", "&e/skintotem skin clear &7— убрать скин с тотема в руке");
        this.ru.put("help.6", "&e/skintotem refresh [ник] &7— сбросить кэш скинов");
        this.ru.put("help.7", "&e/skintotem reload &7— перечитать config.yml");
        this.ru.put("help.tip", "&7Переименуйте тотем в наковальне на ник игрока, чтобы взять его скин.");
        this.ru.put("pack.declined",
            "&eВы отклонили ресурспак [VDS]Skin Totem &7— тотемы останутся обычными. "
                + "Включите пак командой &f/skintotem pack &7или в настройках сервера (Server Resource Packs: Enabled). Ссылка: &b%s");
        this.ru.put("pack.prompt", "Примите ресурспак, чтобы видеть фигурки игроков вместо тотемов");
    }

    private void fillEn() {
        this.en.put("prefix", "&8[&6[VDS]Skin Totem&8] &f");
        this.en.put("no-permission", "&cYou do not have permission to do that.");
        this.en.put("unknown-command", "&cUnknown subcommand. &7/skintotem help");
        this.en.put("reload.done", "&aConfiguration reloaded, resource pack rebuilt.");
        this.en.put("pack.sent", "&aResource pack sent.");
        this.en.put("pack.all", "&aResource pack sent to every player: &e%s&a.");
        this.en.put("pack.disabled", "&cResource pack sending is disabled in config.yml.");
        this.en.put("pack.url", "&7Resource pack URL: &b%s");
        this.en.put("refresh.done", "&aSkin cache cleared, items updated: &e%s&a.");
        this.en.put("skin.only-players", "&cThis command is for players only.");
        this.en.put("skin.no-totem", "&cHold a totem of undying in your main hand.");
        this.en.put("skin.loading", "&7Loading skin &e%s&7...");
        this.en.put("skin.applied", "&aSkin of &e%s&a applied to the totem in your hand.");
        this.en.put("skin.unknown", "&cSkin of &e%s&c was not found.");
        this.en.put("skin.cleared", "&aSkin removed from the totem in your hand.");
        this.en.put("info.header", "&6[VDS]Skin Totem &7— Paper 26.2");
        this.en.put("info.model", "&7Doll model: &e%s");
        this.en.put("info.players", "&7Players online: &e%s&7, items updated last pass: &e%s");
        this.en.put("info.cache", "&7Cached skins: &e%s&7, pending requests: &e%s");
        this.en.put("info.pack", "&7Resource pack: &e%s &7(%s)");
        this.en.put("info.enabled", "&aenabled");
        this.en.put("info.disabled", "&cdisabled");
        this.en.put("help.header", "&6&l[VDS]Skin Totem &7— commands:");
        this.en.put("help.1", "&e/skintotem help &7— this help");
        this.en.put("help.2", "&e/skintotem info &7— plugin status");
        this.en.put("help.3", "&e/skintotem pack [player|all] &7— send the resource pack");
        this.en.put("help.4", "&e/skintotem skin <name> &7— apply a skin to the held totem");
        this.en.put("help.5", "&e/skintotem skin clear &7— remove the skin from the held totem");
        this.en.put("help.6", "&e/skintotem refresh [name] &7— drop the skin cache");
        this.en.put("help.7", "&e/skintotem reload &7— reload config.yml");
        this.en.put("help.tip", "&7Rename a totem to a player name in an anvil to use that player's skin.");
        this.en.put("pack.declined",
            "&eYou declined the [VDS]Skin Totem resource pack &7— totems stay vanilla. "
                + "Enable it with &f/skintotem pack &7or set Server Resource Packs to Enabled. URL: &b%s");
        this.en.put("pack.prompt", "Accept the resource pack to see player dolls instead of totems");
    }
}
