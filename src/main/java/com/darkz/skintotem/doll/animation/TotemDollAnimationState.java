package com.darkz.skintotem.doll.animation;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Getter
public final class TotemDollAnimationState {
	@NotNull private final String animationId;
	private final boolean loop;
	private final int length;
	private int ticks;
	private boolean finished;
	@Setter private long lastSeenTick;

	public TotemDollAnimationState(String animationId, boolean loop, int length, long tick) {
		this.animationId = animationId;
		this.loop = loop;
		this.length = Math.max(length, 1);
		this.lastSeenTick = tick;
	}

	public void advance(long elapsedTicks) {
		if (this.finished || elapsedTicks <= 0) return;
		long next = (long) this.ticks + elapsedTicks;
		if (this.loop) {
			this.ticks = (int) (next % this.length);
		} else if (next >= this.length) {
			this.ticks = this.length;
			this.finished = true;
		} else {
			this.ticks = (int) next;
		}
	}

	public float getAnimationTicks(float partialTick) {
		if (this.finished) return this.length;
		float value = this.ticks + partialTick;
		return this.loop ? value % this.length : Math.min(value, this.length);
	}

	public void restart() {
		this.ticks = 0;
		this.finished = false;
	}
}
