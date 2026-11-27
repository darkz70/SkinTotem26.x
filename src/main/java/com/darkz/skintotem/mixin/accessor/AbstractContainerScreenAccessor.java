package com.darkz.skintotem.mixin.accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Доступ к {@code imageWidth} экрана-контейнера.
 * <p>
 * В Minecraft 26.2 поле {@code imageWidth} объявлено в {@link AbstractContainerScreen}, а не
 * в {@code AnvilScreen}. {@code @Shadow} ищет поле только в самом целевом классе и не смотрит
 * в суперклассы, поэтому объявлять его шимом в миксине наковальни нельзя — игра падала с ошибкой
 * {@code @Shadow field imageWidth was not located in the target class ... AnvilScreen}.
 * <p>
 * Поле при этом {@code final}, поэтому присваивать его напрямую по наследству тоже нельзя.
 * Отдельный {@code @Accessor} на родительский класс читает и пишет поле корректно в обоих случаях.
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

	@Accessor("imageWidth")
	int skintotem$getImageWidth();

	@Mutable
	@Accessor("imageWidth")
	void skintotem$setImageWidth(int width);
}
