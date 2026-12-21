package com.darkz.skintotem.gui.widget.info;

import java.util.List;
import lombok.*;
import com.darkz.skintotem.utils.DrawUtils;
import com.darkz.skintotem.utils.tooltip.IRequestableTooltipScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;

@Setter
@Getter
public class InfoWidget extends AbstractWidget {

	private boolean tooltipHovered;

	private Identifier texture;

	@Nullable
	private TooltipComponent tooltipData;

	public InfoWidget(int x, int y, int width, int height, @Nullable TooltipComponent tooltipData, Identifier texture) {
		super(x, y, width, height, Component.empty());
		this.texture     = texture;
		this.tooltipData = tooltipData;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor context
//? if <26.4 {
		, int mouseX, int mouseY, float delta
//?}
	) {
//? if >=26.4 {
		int mouseX = context.mouseX();
		int mouseY = context.mouseY();
//?}
		if (!this.isVisible()) {
			return;
		}

		this.tooltipHovered = context.containsPointInScissor(mouseX, mouseY) && mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.getWidth() && mouseY < this.getY() + this.getHeight();

		DrawUtils.drawTexture(context, this.texture, this.getX(), this.getY(), 0, 0, this.getWidth(), this.getHeight(), this.getWidth(), this.getHeight());

		this.requestTooltip();
	}

	public void requestTooltip() {
		Minecraft client = Minecraft.getInstance();
		Screen screen = client.gui.screen();
		if (!(screen instanceof IRequestableTooltipScreen tooltipScreen)) {
			return;
		}

		if (!this.tooltipHovered) {
			return;
		}

		if (this.tooltipData == null) {
			return;
		}

		ClientTooltipComponent component = ClientTooltipComponent.create(this.tooltipData);
		tooltipScreen.mySkinTotem$requestTooltip(((c, x, y, d) -> {
			DrawUtils.drawTooltip(c, List.of(component), x, y);
		}));
	}

	public void setPosition(int x, int y) {
		this.setX(x);
		this.setY(y);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
	}
}
