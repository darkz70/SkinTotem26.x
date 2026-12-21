package com.darkz.skintotem.pack;

import java.util.concurrent.*;
import com.darkz.skintotem.SkinTotem;
import com.darkz.skintotem.atlas.manager.*;
import com.darkz.skintotem.loader.SkinTotemLoader;
import com.darkz.skintotem.doll.animation.TotemDollAnimationTickManager;
import com.darkz.skintotem.model.bb.manager.AnimatedDollConfigsManager;
import com.darkz.skintotem.model.bb.manager.BlockBenchAnimationsManager;
import com.darkz.skintotem.model.bb.manager.BlockBenchModelManager;
import com.darkz.skintotem.tag.manager.TagsManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.*;

public class SkinTotemReloadListener implements PreparableReloadListener {

	public static void register() {
		SkinTotemLoader.registerReloadListener();
	}

	public static Identifier getListenerId() {
		return SkinTotem.id("%s-reload-listener".formatted(SkinTotem.MOD_ID));
	}

	@Override
	public CompletableFuture<Void> reload(SharedState store, Executor prepareExecutor, PreparationBarrier synchronizer, Executor applyExecutor) {
		return synchronizer.wait(Unit.INSTANCE).thenRunAsync(() -> {
			ProfilerFiller profiler = Profiler.get();
			profiler.push("listener");
			this.reloadStuff(synchronizer, store.resourceManager(), prepareExecutor, applyExecutor);
			profiler.pop();
		}, applyExecutor);
	}

	private void reloadStuff(PreparationBarrier synchronizer, ResourceManager resourceManager, Executor prepareExecutor, Executor applyExecutor) {
		this.reloadAtlas(synchronizer, prepareExecutor, applyExecutor);
		BlockBenchAnimationsManager.reload(resourceManager);
		AnimatedDollConfigsManager.reload(resourceManager);
		TotemDollAnimationTickManager.getInstance().clear();
		BlockBenchModelManager.reload();
		SkinTotemModelFinder.reload(resourceManager);
		TagsManager.reloadCustomModelIdsTags();
	}

	private void reloadAtlas(PreparationBarrier synchronizer, Executor prepareExecutor, Executor applyExecutor) {
		SkinTotemAtlasSpriteManager.reload();
		SkinTotemAtlasManager.stitchAndUpdate(SkinTotemAtlasSpriteManager.getSprites(), synchronizer, prepareExecutor, applyExecutor, null);
	}
}
