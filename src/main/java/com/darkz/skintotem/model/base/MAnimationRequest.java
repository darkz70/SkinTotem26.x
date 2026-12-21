package com.darkz.skintotem.model.base;

import com.darkz.skintotem.model.bb.BBAnimation.BBAnimationEntry;
import org.jetbrains.annotations.NotNull;

public record MAnimationRequest(
		@NotNull String bakeKey,
		@NotNull String animationName,
		@NotNull BBAnimationEntry entry,
		float ticks
) {}
