package com.darkz.skintotem.doll.animation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.darkz.skintotem.config.resourcepack.AnimatedDollConfig;
import com.darkz.skintotem.config.resourcepack.AnimatedDollConfig.AnimationReference;
import com.darkz.skintotem.doll.data.SkinTotemData;
import com.darkz.skintotem.doll.renderer.DollRenderContext;
import com.darkz.skintotem.model.base.MAnimation;
import com.darkz.skintotem.model.base.MAnimationRequest;
import com.darkz.skintotem.model.bb.BBAnimation;
import com.darkz.skintotem.model.bb.BBAnimation.BBAnimationEntry;
import com.darkz.skintotem.model.bb.manager.AnimatedDollConfigsManager;
import com.darkz.skintotem.model.bb.manager.BlockBenchAnimationsManager;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TotemDollAnimationTickManager {
	private static final long TICK_NANOS = 50_000_000L;
	private static final long EXPIRE_TICKS = 20L;
	private static final long RESTART_GAP_TICKS = 2L;
	private static final TotemDollAnimationTickManager INSTANCE = new TotemDollAnimationTickManager();

	private final Map<TotemDollAnimationKey, TotemDollAnimationState> states = new ConcurrentHashMap<>();
	private long currentTick = -1L;

	private TotemDollAnimationTickManager() {}

	public static TotemDollAnimationTickManager getInstance() {
		return INSTANCE;
	}

	public void prepare(@NotNull SkinTotemData data, @NotNull DollRenderContext renderContext, @Nullable String sourceId) {
		this.updateClock();
		var properties = data.getRenderProperties();
		properties.setAnimation(null);

		Identifier modelId = data.getModelToRender().getMain().getLocation();
		AnimatedDollConfig config = AnimatedDollConfigsManager.getConfigForModel(modelId);
		if (config == null) return;

		AnimationReference reference = config.getAnimationReference(renderContext);
		if (reference == null) return;
		BBAnimation animation = BlockBenchAnimationsManager.getRegisteredConfigs().get(reference.fileId());
		if (animation == null) return;
		BBAnimationEntry entry = animation.getAnimations().get(reference.name());
		if (entry == null) return;

		String resolvedSource = sourceId == null ? TotemDollAnimationKey.context(renderContext) : sourceId;
		TotemDollAnimationKey key = TotemDollAnimationKey.of(resolvedSource, renderContext, reference.bakeKey());
		float ticks = this.getAnimationTicks(key, entry);
		properties.setAnimation(new MAnimationRequest(reference.bakeKey(), reference.name(), entry, ticks));
	}

	public float getAnimationTicks(@NotNull TotemDollAnimationKey key, @NotNull BBAnimationEntry entry) {
		long now = this.currentTick;
		TotemDollAnimationState state = this.states.computeIfAbsent(key, created -> new TotemDollAnimationState(
				created.animationId(), entry.isLoop(), MAnimation.getLengthInTicks(entry), now
		));
		if (now - state.getLastSeenTick() > RESTART_GAP_TICKS) state.restart();
		state.setLastSeenTick(now);
		float partialTick = Math.floorMod(System.nanoTime(), TICK_NANOS) / (float) TICK_NANOS;
		return state.getAnimationTicks(partialTick);
	}

	private synchronized void updateClock() {
		long nextTick = System.nanoTime() / TICK_NANOS;
		long elapsed = this.currentTick < 0 ? 0 : Math.max(0, nextTick - this.currentTick);
		this.currentTick = nextTick;
		if (elapsed > 0) this.states.values().forEach(state -> state.advance(elapsed));
		this.states.entrySet().removeIf(entry -> nextTick - entry.getValue().getLastSeenTick() > EXPIRE_TICKS);
	}

	public void restart(@NotNull TotemDollAnimationKey key) {
		TotemDollAnimationState state = this.states.get(key);
		if (state != null) state.restart();
	}

	public void remove(@NotNull TotemDollAnimationKey key) {
		this.states.remove(key);
	}

	public void removeBySource(@NotNull String sourceId) {
		this.states.keySet().removeIf(key -> key.sourceId().equals(sourceId));
	}

	public void clear() {
		this.states.clear();
		this.currentTick = -1L;
	}
}
