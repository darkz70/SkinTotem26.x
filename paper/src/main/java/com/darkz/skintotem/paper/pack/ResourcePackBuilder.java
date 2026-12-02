package com.darkz.skintotem.paper.pack;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.darkz.skintotem.paper.config.PluginSettings;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Собирает ресурспак: он подменяет модель тотема на модель головы игрока
 * ({@code minecraft:player_head}), которая берёт скин из компонента
 * {@code minecraft:profile}. Если компонента нет — тотем выглядит как обычно.
 */
public final class ResourcePackBuilder {

    private static final String PACK_FILE_NAME = "skintotem-pack.zip";

    private final VdsSkinTotemPlugin plugin;

    private Path zipPath;
    private byte[] hash = new byte[0];

    public ResourcePackBuilder(VdsSkinTotemPlugin plugin) {
        this.plugin = plugin;
    }

    public Path zipPath() {
        return this.zipPath;
    }

    public byte[] hash() {
        return this.hash;
    }

    public boolean build() {
        PluginSettings settings = this.plugin.settings();
        Path root = this.plugin.getDataFolder().toPath().resolve("pack");
        try {
            deleteRecursively(root);
            Path itemsDir = root.resolve("assets/minecraft/items");
            Path modelsDir = root.resolve("assets/skintotem/models/item");
            Files.createDirectories(itemsDir);
            Files.createDirectories(modelsDir);

            write(root.resolve("pack.mcmeta"), packMeta(settings));

            try (InputStream icon = this.plugin.getResource("pack/pack.png")) {
                if (icon != null) {
                    Files.copy(icon, root.resolve("pack.png"), StandardCopyOption.REPLACE_EXISTING);
                }
            }

            if (settings.replaceModel) {
                write(itemsDir.resolve("totem_of_undying.json"), itemModel(settings));
                write(modelsDir.resolve("totem_doll_base.json"), baseModel());
            }

            Path zip = this.plugin.getDataFolder().toPath().resolve(PACK_FILE_NAME);
            zip(root, zip);
            this.zipPath = zip;
            this.hash = sha1(Files.readAllBytes(zip));
            this.plugin.getLogger().info("[VDS]Skin Totem: ресурспак собран (" + (zip.toFile().length() / 1024) + " КБ)");
            return true;
        } catch (IOException exception) {
            this.plugin.getLogger().log(Level.SEVERE, "[VDS]Skin Totem: не удалось собрать ресурспак", exception);
            return false;
        }
    }

    private static String packMeta(PluginSettings settings) {
        String description = "[VDS]Skin Totem - player dolls instead of totems";
        return """
            {
              "pack": {
                "description": "%s",
                "min_format": [%d, 0],
                "max_format": %d
              }
            }
            """.formatted(description, settings.packMinFormat, settings.packMaxFormat);
    }

    private static String itemModel(PluginSettings settings) {
        double halfAngle = Math.toRadians(settings.dollRotationY) / 2.0D;
        double sin = Math.sin(halfAngle);
        double cos = Math.cos(halfAngle);
        double scale = settings.dollScale;
        double translationX = 0.5D + settings.dollOffsetX;
        double translationY = settings.dollOffsetY;
        double translationZ = 0.5D + settings.dollOffsetZ;

        return """
            {
              "model": {
                "type": "minecraft:condition",
                "property": "minecraft:has_component",
                "component": "minecraft:profile",
                "on_true": {
                  "type": "minecraft:special",
                  "base": "skintotem:item/totem_doll_base",
                  "model": {
                    "type": "minecraft:player_head"
                  },
                  "transformation": {
                    "left_rotation": [1.0, 0.0, 0.0, 0.0],
                    "right_rotation": [0.0, %s, 0.0, %s],
                    "scale": [%s, %s, %s],
                    "translation": [%s, %s, %s]
                  }
                },
                "on_false": {
                  "type": "minecraft:model",
                  "model": "minecraft:item/totem_of_undying"
                }
              }
            }
            """.formatted(
            number(sin), number(cos),
            number(scale), number(scale), number(scale),
            number(translationX), number(translationY), number(translationZ)
        );
    }

    /** Трансформации как у {@code minecraft:item/template_skull} — голова в руке как голова. */
    private static String baseModel() {
        return """
            {
              "textures": {
                "particle": "minecraft:item/totem_of_undying"
              },
              "display": {
                "gui": {
                  "rotation": [30, 45, 0],
                  "translation": [0, 3, 0],
                  "scale": [1, 1, 1]
                },
                "fixed": {
                  "rotation": [0, 180, 0],
                  "translation": [0, 4, 0],
                  "scale": [1, 1, 1]
                },
                "on_shelf": {
                  "rotation": [0, 0, 0],
                  "translation": [0, 8, 0],
                  "scale": [2, 2, 2]
                },
                "ground": {
                  "rotation": [0, 0, 0],
                  "translation": [0, 3, 0],
                  "scale": [0.5, 0.5, 0.5]
                },
                "thirdperson_righthand": {
                  "rotation": [45, 45, 0],
                  "translation": [0, 3, 0],
                  "scale": [0.5, 0.5, 0.5]
                },
                "firstperson_righthand": {
                  "rotation": [0, 45, 0],
                  "translation": [0, 2, 0],
                  "scale": [0.5, 0.5, 0.5]
                }
              }
            }
            """;
    }

    private static String number(double value) {
        if (Math.abs(value) < 0.00005D) {
            return "0.0";
        }
        return String.format(Locale.US, "%.6f", value).replaceAll("0+$", "").replaceAll("\\.$", ".0");
    }

    private static void write(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    private static void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> paths = walk.sorted(Comparator.reverseOrder()).toList();
            for (Path path : paths) {
                Files.deleteIfExists(path);
            }
        }
    }

    private static void zip(Path sourceRoot, Path destination) throws IOException {
        Files.createDirectories(destination.getParent());
        try (OutputStream raw = Files.newOutputStream(destination);
             ZipOutputStream zip = new ZipOutputStream(raw, StandardCharsets.UTF_8);
             Stream<Path> walk = Files.walk(sourceRoot)) {
            List<Path> files = walk.filter(Files::isRegularFile).sorted().toList();
            for (Path file : files) {
                String name = sourceRoot.relativize(file).toString().replace('\\', '/');
                ZipEntry entry = new ZipEntry(name);
                entry.setTime(Files.getLastModifiedTime(file).toMillis());
                zip.putNextEntry(entry);
                Files.copy(file, zip);
                zip.closeEntry();
            }
        }
    }

    private static byte[] sha1(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-1").digest(data);
        } catch (NoSuchAlgorithmException exception) {
            return new byte[0];
        }
    }
}
