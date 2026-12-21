package com.darkz.skintotem.model.bb;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.*;
import java.util.Map.Entry;
import java.util.function.Supplier;
import lombok.*;
import com.darkz.skintotem.config.other.vector.Vec3f;
import com.darkz.skintotem.utils.easing.EasingInterpolation;
import static com.mojang.serialization.Codec.*;
import static com.mojang.serialization.codecs.RecordCodecBuilder.create;
import static com.darkz.skintotem.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class BBAnimation {

	public static final Codec<BBAnimation> CODEC = create(instance -> instance.group(
			option("format_version", "", STRING, BBAnimation::getFormatVersion),
			option("animations", new HashMap<>(), Codec.unboundedMap(STRING, BBAnimationEntry.CODEC), BBAnimation::getAnimations)
	).apply(instance, BBAnimation::new));

	private String formatVersion;
	private Map<String, BBAnimationEntry> animations;

	@Getter
	@Setter
	@AllArgsConstructor
	public static class BBAnimationEntry {

		public static final Codec<Boolean> LOOP_CODEC = Codec.either(BOOL, STRING).xmap(
				either -> either.map(value -> value, value -> value.equalsIgnoreCase("loop")),
				Either::left
		);
		public static final Codec<BBAnimationEntry> CODEC = create(instance -> instance.group(
				option("loop", false, LOOP_CODEC, BBAnimationEntry::isLoop),
				option("animation_length", 0F, FLOAT, BBAnimationEntry::getAnimationLength),
				option("bones", new HashMap<>(), Codec.unboundedMap(STRING, BBAnimationBone.CODEC), BBAnimationEntry::getBones)
		).apply(instance, BBAnimationEntry::new));

		private boolean loop;
		private float animationLength;
		private Map<String, BBAnimationBone> bones;
	}

	@Getter
	@Setter
	@AllArgsConstructor
	public static class BBAnimationBone {
		public static final Codec<BBAnimationBone> CODEC = create(instance -> instance.group(
				option("rotation", (Supplier<BBKeyframes>) BBKeyframes::newEmpty, BBKeyframes.CODEC, BBAnimationBone::getRotation),
				option("position", (Supplier<BBKeyframes>) BBKeyframes::newEmpty, BBKeyframes.CODEC, BBAnimationBone::getPosition),
				option("scale", (Supplier<BBKeyframes>) BBKeyframes::newEmpty, BBKeyframes.CODEC, BBAnimationBone::getScale)
		).apply(instance, BBAnimationBone::new));

		private BBKeyframes rotation;
		private BBKeyframes position;
		private BBKeyframes scale;
	}

	@Getter
	@Setter
	@AllArgsConstructor
	public static class BBKeyframes {
		public static final Codec<BBKeyframes> CODEC = Codec.unboundedMap(STRING, BBKeyframeEntry.CODEC).xmap(BBKeyframes::new, BBKeyframes::getMap);

		private Map<String, BBKeyframeEntry> map;
		private NavigableMap<Integer, BBKeyframeEntry> compiledMap;

		public BBKeyframes(Map<String, BBKeyframeEntry> map) {
			this.map = map;
		}

		public static BBKeyframes newEmpty() {
			return new BBKeyframes(new HashMap<>());
		}

		public NavigableMap<Integer, BBKeyframeEntry> getCompiledMap() {
			if (this.compiledMap == null) {
				this.compiledMap = new TreeMap<>();
				for (Entry<String, BBKeyframeEntry> entry : this.map.entrySet()) {
					try {
						int tick = Math.max(0, Math.round(Float.parseFloat(entry.getKey()) * 20F));
						this.compiledMap.put(tick, entry.getValue());
					} catch (NumberFormatException ignored) {
						// Ignore malformed Blockbench keyframe timestamps instead of rejecting the animation.
					}
				}
			}
			return this.compiledMap;
		}
	}

	@Getter
	@Setter
	@AllArgsConstructor
	public static class BBKeyframeEntry {
		public static final Codec<BBKeyframeEntry> CODEC = create(instance -> instance.group(
				option("vector", (Supplier<Vec3f>) () -> new Vec3f(0F, 0F, 0F), Vec3f.CODEC, BBKeyframeEntry::getVector),
				option("easing", EasingInterpolation.LINEAR_INTERPOLATION, EasingInterpolation.CODEC, BBKeyframeEntry::getEasing)
		).apply(instance, BBKeyframeEntry::new));

		private Vec3f vector;
		private EasingInterpolation easing;
	}
}
