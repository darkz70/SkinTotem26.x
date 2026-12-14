package com.darkz.skintotem.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import lombok.experimental.ExtensionMethod;
import com.darkz.skintotem.client.SkinTotemClient;
import com.darkz.skintotem.extension.ItemStackExtension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
@ExtensionMethod(ItemStackExtension.class)
public class AnvilMenuMixin {

	//? if fabric {
	@WrapOperation(
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"),
			method = "createResult"
	)
	//?} elif neoforge {
	/*@WrapOperation(
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"),
			method = "createResultInternal"
	)
	*///?}
	private Component swapItemName(ItemStack stack, Operation<Component> original) {
		if (!SkinTotemClient.canProcess(stack)) {
			return original.call(stack);
		}
		Component customName = stack.getRealCustomName();
		if (customName == null) {
			return original.call(stack);
		}
		return customName;
	}

}
