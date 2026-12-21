package com.darkz.skintotem.model.base;

import java.util.*;
import java.util.Map.Entry;
import com.darkz.skintotem.model.bb.BBAnimation.*;
import com.darkz.skintotem.utils.easing.EasingInterpolation;
import net.minecraft.client.model.geom.PartPose;
import org.jetbrains.annotations.*;
import org.joml.Vector3f;

public final class MAnimation {
	private final int lengthInTicks;
	private final boolean loop;
	private final List<MAnimationBone> bones;

	private MAnimation(int lengthInTicks, boolean loop, List<MAnimationBone> bones) {
		this.lengthInTicks = lengthInTicks;
		this.loop = loop;
		this.bones = bones;
	}

	@Nullable
	public static MAnimation bake(@NotNull BBAnimationEntry entry, @NotNull MModel root) {
		List<MAnimationBone> bones = new ArrayList<>();
		for (Entry<String, BBAnimationBone> boneEntry : entry.getBones().entrySet()) {
			MModel part = root.findModelByName(boneEntry.getKey());
			if (part == null) continue;
			BBAnimationBone source = boneEntry.getValue();
			List<MAnimationChannel> channels = new ArrayList<>();
			addChannel(channels, MAnimationTarget.POSITION, source.getPosition());
			addChannel(channels, MAnimationTarget.ROTATION, source.getRotation());
			addChannel(channels, MAnimationTarget.SCALE, source.getScale());
			if (!channels.isEmpty()) bones.add(new MAnimationBone(part, List.copyOf(channels)));
		}
		return bones.isEmpty() ? null : new MAnimation(getLengthInTicks(entry), entry.isLoop(), List.copyOf(bones));
	}

	public static int getLengthInTicks(@NotNull BBAnimationEntry entry) {
		return Math.max(Math.round(entry.getAnimationLength() * 20F), 1);
	}

	private static void addChannel(List<MAnimationChannel> channels, MAnimationTarget target, @Nullable BBKeyframes keyframes) {
		if (keyframes == null) return;
		NavigableMap<Integer, BBKeyframeEntry> compiled = keyframes.getCompiledMap();
		if (compiled.isEmpty()) return;
		MAnimationKeyframe[] frames = new MAnimationKeyframe[compiled.size()];
		int index = 0;
		for (Entry<Integer, BBKeyframeEntry> entry : compiled.entrySet()) {
			frames[index++] = MAnimationKeyframe.bake(entry.getKey(), entry.getValue());
		}
		channels.add(new MAnimationChannel(target, frames));
	}

	public void apply(float ticks) {
		float time = this.loop ? ticks % this.lengthInTicks : Math.min(ticks, this.lengthInTicks);
		for (MAnimationBone bone : this.bones) bone.apply(time);
	}

	public void reset() {
		for (MAnimationBone bone : this.bones) bone.reset();
	}

	private enum MAnimationTarget {
		POSITION {
			@Override void apply(MModel part, Vector3f vector) {
				PartPose pose = part.getAnimationBasePose();
				part.getModelPart().x = pose.x() + vector.x;
				part.getModelPart().y = pose.y() - vector.y;
				part.getModelPart().z = pose.z() + vector.z;
			}
		},
		ROTATION {
			@Override void apply(MModel part, Vector3f vector) {
				PartPose pose = part.getAnimationBasePose();
				part.getModelPart().xRot = pose.xRot() + (float) Math.toRadians(vector.x);
				part.getModelPart().yRot = pose.yRot() + (float) Math.toRadians(vector.y);
				part.getModelPart().zRot = pose.zRot() + (float) Math.toRadians(vector.z);
			}
		},
		SCALE {
			@Override void apply(MModel part, Vector3f vector) {
				part.setXScale(vector.x);
				part.setYScale(vector.y);
				part.setZScale(vector.z);
			}
		};
		abstract void apply(MModel part, Vector3f vector);
	}

	private static final class MAnimationBone {
		private final MModel part;
		private final List<MAnimationChannel> channels;
		private final Vector3f transformation = new Vector3f();
		private final PartPose basePose;
		private final float baseXScale, baseYScale, baseZScale;

		private MAnimationBone(MModel part, List<MAnimationChannel> channels) {
			this.part = part;
			this.channels = channels;
			this.basePose = part.getAnimationBasePose();
			this.baseXScale = part.getXScale();
			this.baseYScale = part.getYScale();
			this.baseZScale = part.getZScale();
		}

		private void apply(float ticks) {
			this.reset();
			for (MAnimationChannel channel : this.channels) channel.apply(this.part, ticks, this.transformation);
		}

		private void reset() {
			this.part.loadPose(this.basePose);
			this.part.setXScale(this.baseXScale);
			this.part.setYScale(this.baseYScale);
			this.part.setZScale(this.baseZScale);
		}
	}

	private record MAnimationChannel(MAnimationTarget target, MAnimationKeyframe[] keyframes) {
		private void apply(MModel part, float ticks, Vector3f transformation) {
			if (this.keyframes[0].time() > ticks) return;
			int index = 0;
			for (int i = 1; i < this.keyframes.length && this.keyframes[i].time() <= ticks; i++) index = i;
			MAnimationKeyframe current = this.keyframes[index];
			if (index == this.keyframes.length - 1) {
				this.target.apply(part, transformation.set(current.vector()));
				return;
			}
			MAnimationKeyframe next = this.keyframes[index + 1];
			int duration = next.time() - current.time();
			if (duration <= 0) {
				this.target.apply(part, transformation.set(next.vector()));
				return;
			}
			float progress = (ticks - current.time()) / duration;
			this.target.apply(part, next.interpolateFrom(current, progress, transformation));
		}
	}

	private record MAnimationKeyframe(int time, Vector3f vector, EasingInterpolation easing) {
		private static MAnimationKeyframe bake(int time, BBKeyframeEntry entry) {
			return new MAnimationKeyframe(time, new Vector3f(entry.getVector()), entry.getEasing() == null ? EasingInterpolation.LINEAR_INTERPOLATION : entry.getEasing());
		}
		private Vector3f interpolateFrom(MAnimationKeyframe previous, float progress, Vector3f out) {
			return out.set(
					(float) this.easing.getInterpolated(previous.vector.x, this.vector.x, progress),
					(float) this.easing.getInterpolated(previous.vector.y, this.vector.y, progress),
					(float) this.easing.getInterpolated(previous.vector.z, this.vector.z, progress)
			);
		}
	}
}
