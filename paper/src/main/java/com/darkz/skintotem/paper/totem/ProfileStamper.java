package com.darkz.skintotem.paper.totem;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.darkz.skintotem.paper.skin.SkinData;
import com.darkz.skintotem.paper.skin.SkinNameParser;
import com.darkz.skintotem.paper.skin.SkinService;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Записывает компонент {@code minecraft:profile} в тотемы бессмертия.
 * Именно этот компонент заставляет клиент рисовать голову игрока
 * (см. модель тотема из ресурспака плагина).
 */
public final class ProfileStamper {

    private final VdsSkinTotemPlugin plugin;
    private final SkinService skins;

    public ProfileStamper(VdsSkinTotemPlugin plugin, SkinService skins) {
        this.plugin = plugin;
        this.skins = skins;
    }

    /** Обновляет тотемы у всех онлайн-игроков. Возвращает число изменённых предметов. */
    public int sweep(boolean force) {
        int changed = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            changed += applyTo(player, force);
        }
        return changed;
    }

    public int applyTo(Player player, boolean force) {
        PlayerInventory inventory = player.getInventory();
        int size = inventory.getSize();
        int changed = 0;
        for (int slot = 0; slot < size; slot++) {
            ItemStack item;
            try {
                item = inventory.getItem(slot);
            } catch (RuntimeException exception) {
                continue;
            }
            if (item == null || item.getType() != Material.TOTEM_OF_UNDYING) {
                continue;
            }
            if (stamp(player, item, force)) {
                inventory.setItem(slot, item);
                changed++;
            }
        }
        return changed;
    }

    /** Пытается проставить скин на конкретный предмет. true — предмет изменён. */
    public boolean stamp(Player holder, ItemStack item, boolean force) {
        SkinData desired = desiredSkin(holder, item, force);
        if (desired == null) {
            return false;
        }
        ResolvableProfile current = item.getData(DataComponentTypes.PROFILE);
        if (current != null && hasTexture(current, desired.value())) {
            return false;
        }
        item.setData(DataComponentTypes.PROFILE, toResolvable(desired));
        return true;
    }

    /** Ставит скин конкретного игрока на предмет в руке (команда /skintotem skin). */
    public boolean applySkin(ItemStack item, SkinData data) {
        if (item == null || item.getType() != Material.TOTEM_OF_UNDYING || data == null) {
            return false;
        }
        item.setData(DataComponentTypes.PROFILE, toResolvable(data));
        return true;
    }

    private SkinData desiredSkin(Player holder, ItemStack item, boolean force) {
        if (plugin.settings().useCustomNames) {
            String nickname = SkinNameParser.fromItem(item);
            if (nickname != null) {
                SkinData named = skins.cachedByName(nickname);
                if (named != null) {
                    return named;
                }
                // Скин ещё грузится — проставим его на следующем проходе.
                return null;
            }
        }

        if (!force && plugin.settings().keepExistingProfile) {
            ResolvableProfile current = item.getData(DataComponentTypes.PROFILE);
            if (current != null && firstTexture(current) != null && !belongsTo(current, holder)) {
                // Чужой скин (выдан командой или другим плагином) не трогаем.
                return null;
            }
            // Свой скин обновляем, если игрок его сменил: stamp() сравнит текстуры.
        }

        SkinData own = skins.skinOf(holder);
        if (own != null) {
            return own;
        }

        String fallback = plugin.settings().defaultUsername;
        if (fallback != null && !fallback.isBlank()) {
            return skins.cachedByName(fallback);
        }
        return null;
    }

    private static boolean belongsTo(ResolvableProfile profile, Player holder) {
        String name = profile.name();
        return name != null && holder.getName() != null && name.equalsIgnoreCase(holder.getName());
    }

    private static String firstTexture(ResolvableProfile profile) {
        for (ProfileProperty property : profile.properties()) {
            if ("textures".equals(property.getName())) {
                return property.getValue();
            }
        }
        return null;
    }

    private static boolean hasTexture(ResolvableProfile profile, String value) {
        if (value == null) {
            return false;
        }
        for (ProfileProperty property : profile.properties()) {
            if ("textures".equals(property.getName()) && value.equals(property.getValue())) {
                return true;
            }
        }
        return false;
    }

    public static ResolvableProfile toResolvable(SkinData data) {
        PlayerProfile profile = Bukkit.createProfile(data.uuid(), data.name());
        profile.setProperty(new ProfileProperty("textures", data.value(), data.signature()));
        return ResolvableProfile.resolvableProfile(profile);
    }
}
