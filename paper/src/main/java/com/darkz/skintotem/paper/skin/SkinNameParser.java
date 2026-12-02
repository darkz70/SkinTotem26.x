package com.darkz.skintotem.paper.skin;

import java.util.regex.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Достаёт ник из названия тотема — как в модификации:
 * {@code Notch}, {@code #Notch} (TLauncher), {@code @Notch} (Ely.by),
 * {@code NameMC|Notch}. Mojang API понимает только чистый ник, поэтому
 * префиксы просто отрезаются.
 */
public final class SkinNameParser {

    private static final Pattern COLOR_CODES = Pattern.compile("(?i)[\u00a7&][0-9A-FK-OR]");
    private static final Pattern NICKNAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    private SkinNameParser() {
    }

    public static String fromItem(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return null;
        }
        String raw;
        try {
            raw = meta.getDisplayName();
        } catch (RuntimeException exception) {
            return null;
        }
        return normalize(raw);
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String name = COLOR_CODES.matcher(raw).replaceAll("").trim();
        if (name.regionMatches(true, 0, "NameMC|", 0, 7)) {
            name = name.substring(7).trim();
        }
        if (name.startsWith("#") || name.startsWith("@")) {
            name = name.substring(1).trim();
        }
        return NICKNAME.matcher(name).matches() ? name : null;
    }
}
