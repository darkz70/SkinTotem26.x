package com.darkz.skintotem.config.resourcepack;

import com.mojang.serialization.Codec;
import java.util.*;
import lombok.Getter;
import com.darkz.skintotem.SkinTotem;
import com.darkz.skintotem.doll.renderer.DollRenderContext;
import com.darkz.skintotem.model.bb.manager.BlockBenchAnimationsManager;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import static com.mojang.serialization.Codec.STRING;
import static com.mojang.serialization.codecs.RecordCodecBuilder.create;
import static com.darkz.skintotem.utils.CodecUtils.option;

@Getter
public class AnimatedDollConfig {
	public static final String FOLDER = "dolls/animated/";
	public static final String ANIMATIONS_FOLDER = "dolls/animations/";
	public static final Codec<AnimatedDollConfig> CODEC = create(instance -> instance.group(
			option("standard_animation", "", STRING, AnimatedDollConfig::getStandardAnimation),
			option("definition", (java.util.function.Supplier<DefinitionCollection>) () -> new DefinitionCollection(new HashMap<>()), DefinitionCollection.CODEC, AnimatedDollConfig::getDefinition)
	).apply(instance, AnimatedDollConfig::new));

	private String standardAnimation;
	private DefinitionCollection definition;
	@Nullable private AnimationReference standardAnimationReference;

	public AnimatedDollConfig(String standardAnimation, DefinitionCollection definition) {
		this.standardAnimation = standardAnimation;
		this.definition = definition;
	}

	public void bind(Identifier id) {
		this.standardAnimationReference = resolveAnimation(id, this.standardAnimation);
		for (Map.Entry<String, Definition> entry : this.definition.getMap().entrySet()) {
			String definitionName = entry.getKey();
			if (Arrays.stream(DollRenderContext.values()).noneMatch(context -> context.name().substring(2).equals(definitionName))) {
				SkinTotem.LOGGER.warn("Unknown animated-doll render context '{}' in config {}", definitionName, id);
			}
			entry.getValue().bind(id);
		}
	}

	@Nullable
	public AnimationReference getAnimationReference(DollRenderContext context) {
		Definition override = this.definition.getMap().get(context.name().substring(2));
		if (override != null) {
			if (override.isAnimationDisabled()) return null;
			if (override.getAnimationReference() != null) return override.getAnimationReference();
		}
		return this.standardAnimationReference;
	}

	@Nullable
	private static AnimationReference resolveAnimation(Identifier configId, @Nullable String reference) {
		if (reference == null || reference.isBlank()) return null;
		int split = reference.lastIndexOf('/');
		if (split <= 0 || split == reference.length() - 1) {
			SkinTotem.LOGGER.warn("Invalid animation reference '{}' in {}; expected '<file>/<animation name>'", reference, configId);
			return null;
		}
		String file = reference.substring(0, split);
		String name = reference.substring(split + 1);
		String resolvedPath = file;
		String namespace = configId.getNamespace();
		int namespaceSplit = file.indexOf(':');
		if (namespaceSplit >= 0) {
			namespace = file.substring(0, namespaceSplit);
			resolvedPath = file.substring(namespaceSplit + 1);
		}
		if (!resolvedPath.startsWith(ANIMATIONS_FOLDER)) resolvedPath = ANIMATIONS_FOLDER + resolvedPath;
		if (!resolvedPath.endsWith(".json") && !resolvedPath.endsWith(".json5")) resolvedPath += ".json";
		Identifier fileId = Identifier.tryBuild(namespace, resolvedPath);
		if (fileId == null || !BlockBenchAnimationsManager.getRegisteredConfigs().containsKey(fileId)) {
			if (fileId != null && !resolvedPath.endsWith(".json5")) {
				fileId = Identifier.tryBuild(namespace, resolvedPath.substring(0, resolvedPath.length() - 5) + ".json5");
			}
			if (fileId == null || !BlockBenchAnimationsManager.getRegisteredConfigs().containsKey(fileId)) {
				SkinTotem.LOGGER.warn("Animation file '{}' referenced by {} was not found", reference, configId);
				return null;
			}
		}
		return new AnimationReference(fileId, name, fileId + "/" + name);
	}

	public record AnimationReference(Identifier fileId, String name, String bakeKey) {}

	@Getter
	public static class DefinitionCollection {
		public static final Codec<DefinitionCollection> CODEC = Codec.unboundedMap(STRING, Definition.CODEC)
				.xmap(DefinitionCollection::new, DefinitionCollection::getMap);
		private final Map<String, Definition> map;
		public DefinitionCollection(Map<String, Definition> map) { this.map = map; }
	}

	@Getter
	public static class Definition {
		public static final Codec<Definition> CODEC = create(instance -> instance.group(
				option("animation", (String) null, STRING, Definition::getAnimation)
		).apply(instance, Definition::new));
		@Nullable private final String animation;
		@Nullable private AnimationReference animationReference;
		public Definition(@Nullable String animation) { this.animation = animation; }
		private void bind(Identifier configId) { this.animationReference = resolveAnimation(configId, this.animation); }
		public boolean isAnimationDisabled() { return this.animation != null && this.animation.isBlank(); }
	}
}
