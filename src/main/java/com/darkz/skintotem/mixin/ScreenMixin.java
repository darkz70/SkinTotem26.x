package com.darkz.skintotem.mixin;

import com.darkz.skintotem.utils.tooltip.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin extends AbstractContainerEventHandler implements Renderable, IRequestableTooltipScreen {

	@Final
	@Shadow
	public Font font;
	@Unique
	private TooltipRequest tooltipRequest;

	@Inject(at = @At("TAIL"), method = "extractRenderStateWithTooltipAndSubtitles")
	private void renderWithTooltip(GuiGraphicsExtractor context
//? if <26.4 {
		, int mouseX, int mouseY, float delta
//?}
		, CallbackInfo ci) {
//? if >=26.4 {
		int mouseX = context.mouseX();
		int mouseY = context.mouseY();
		float delta = context.partialTicks();
//?}
		if (this.tooltipRequest != null) {
			context.nextStratum();
			this.tooltipRequest.renderRenderState(context, mouseX, mouseY, delta);
			this.tooltipRequest = null;
		}
	}

	@Override
	public void mySkinTotem$requestTooltip(TooltipRequest tooltipRequest) {
		this.tooltipRequest = tooltipRequest;
	}

	@Override
	public TooltipRequest mySkinTotem$getCurrentRequest() {
		return this.tooltipRequest;
	}
}
