package com.darkz.skintotem.doll.animation;

import com.darkz.skintotem.doll.renderer.DollRenderContext;
import org.jetbrains.annotations.NotNull;

public record TotemDollAnimationKey(@NotNull String sourceId, @NotNull DollRenderContext renderContext, @NotNull String animationId) {
	public static TotemDollAnimationKey of(String sourceId, DollRenderContext renderContext, String animationId) {
		return new TotemDollAnimationKey(sourceId, renderContext, animationId);
	}

	public static String context(DollRenderContext context) {
		return "context:" + context.getId();
	}
}
