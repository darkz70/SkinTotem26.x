package com.darkz.skintotem.model.bb.manager;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.darkz.skintotem.SkinTotem;
import com.darkz.skintotem.model.bb.BBAnimation;
import com.darkz.skintotem.utils.CodecUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public final class BlockBenchAnimationsManager {
	private static final String FOLDER = "dolls/animations";
	private static final Map<Identifier, BBAnimation> REGISTERED_CONFIGS = new ConcurrentHashMap<>();
	private BlockBenchAnimationsManager() {}

	public static Map<Identifier, BBAnimation> getRegisteredConfigs() {
		return Collections.unmodifiableMap(REGISTERED_CONFIGS);
	}

	public static void reload(ResourceManager resourceManager) {
		REGISTERED_CONFIGS.clear();
		Map<Identifier, net.minecraft.server.packs.resources.Resource> resources = resourceManager.listResources(FOLDER,
				id -> id.getPath().endsWith(".json") || id.getPath().endsWith(".json5"));
		resources.forEach((id, resource) -> {
			try (InputStream stream = resource.open(); InputStreamReader input = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				JsonReader reader = new JsonReader(input);
				reader.setLenient(true);
				JsonElement element = JsonParser.parseReader(reader);
				CodecUtils.decode(BBAnimation.CODEC, element, animation -> REGISTERED_CONFIGS.put(id, animation));
			} catch (Exception exception) {
				SkinTotem.LOGGER.warn("Failed to load Blockbench animation file {}", id, exception);
			}
		});
		SkinTotem.LOGGER.info("Loaded {} Blockbench animation file(s)", REGISTERED_CONFIGS.size());
	}
}
