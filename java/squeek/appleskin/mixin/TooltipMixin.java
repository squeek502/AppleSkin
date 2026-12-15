package squeek.appleskin.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import squeek.appleskin.client.TooltipOverlayHandler.FoodOverlayTextComponent;

import java.util.ArrayList;
import java.util.List;

@Mixin(Tooltip.class)
public class TooltipMixin
{
	@Shadow @Final private List<Component> messages;

	@WrapOperation(method = "toCharSequence", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/gui/components/Tooltip;splitTooltip(Lnet/minecraft/client/Minecraft;Lnet/minecraft/network/chat/Component;)Ljava/util/List;"))
	private List<FormattedCharSequence> appleskin$wrapTooltipBody(Minecraft minecraft, Component message, Operation<List<FormattedCharSequence>> original)
	{
		List<FormattedCharSequence> lines = null;
		int start = 0;
		for (int i = 0; i < messages.size(); i++)
		{
			if (!(messages.get(i) instanceof FoodOverlayTextComponent overlay))
				continue;

			if (lines == null)
				lines = new ArrayList<>(messages.size());
			appleskin$wrapText(minecraft, original, lines, start, i);
			lines.add(overlay);
			start = i + 1;
		}

		if (lines == null)
			return original.call(minecraft, message);
		appleskin$wrapText(minecraft, original, lines, start, messages.size());
		return lines;
	}

	private void appleskin$wrapText(Minecraft minecraft, Operation<List<FormattedCharSequence>> original, List<FormattedCharSequence> lines, int start, int end)
	{
		if (start == end)
			return;

		Component text = CommonComponents.joinLines(messages.subList(start, end));
		List<FormattedCharSequence> wrapped = original.call(minecraft, text);
		if (wrapped.isEmpty())
			lines.add(FormattedCharSequence.EMPTY);
		else
			lines.addAll(wrapped);
	}
}
