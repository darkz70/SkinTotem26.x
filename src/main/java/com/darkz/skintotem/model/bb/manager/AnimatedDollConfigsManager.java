package com.darkz.skintotem.model.bb.manager;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.mojang.serialization.JsonOps;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.darkz.skintotem.SkinTotem;
import com.darkz.skintotem.config.resourcepack.AnimatedDollConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

public final class AnimatedDollConfigsManager {
	private static final Map<Identifier, AnimatedDollConfig> REGISTERED_CONFIGS = new ConcurrentHashMap<>();
	private AnimatedDollConfigsManager() {}

	public static Map<Identifier, AnimatedDollConfig> getRegisteredConfigs() {
		return Collections.unmodifiableMap(REGISTERED_CONFIGS);
	}

	@Nullable
	public static AnimatedDollConfig getConfigForModel(@Nullable Identifier modelId) {
		if (modelId == null) return null;
		String path = modelId.getPath();
		if (!path.startsWith("dolls/")) return null;
		String relative = path.substring("dolls/".length());
		if (!relative.endsWith(".bbmodel")) return null;
		relative = relative.substring(0, relative.length() - ".bbmodel".length());
		Identifier id = Identifier.tryBuild(modelId.getNamespace(), AnimatedDollConfig.FOLDER + relative + ".json");
		AnimatedDollConfig config = id == null ? null : REGISTERED_CONFIGS.get(id);
		if (config == null) {
			id = Identifier.tryBuild(modelId.getNamespace(), AnimatedDollConfig.FOLDER + relative + ".json5");
			config = id == null ? null : REGISTERED_CONFIGS.get(id);
		}
		return config;
	}

	public static void reload(ResourceManager resourceManager) {
		REGISTERED_CONFIGS.clear();
		Map<Identifier, net.minecraft.server.packs.resources.Resource> resources = resourceManager.listResources("dolls/animated",
				id -> id.getPath().endsWith(".json") || id.getPath().endsWith(".json5"));
		resources.forEach((id, resource) -> {
			try (InputStream stream = resource.open(); InputStreamReader input = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				JsonReader reader = new JsonReader(input);
				reader.setLenient(true);
				AnimatedDollConfig config = AnimatedDollConfig.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
				config.bind(id);
				REGISTERED_CONFIGS.put(id, config);
			} catch (Exception exception) {
				SkinTotem.LOGGER.warn("Failed to load animated doll config {}", id, exception);
			}
		});
		SkinTotem.LOGGER.info("Loaded {} animated doll config(s)", REGISTERED_CONFIGS.size());
	}
}
