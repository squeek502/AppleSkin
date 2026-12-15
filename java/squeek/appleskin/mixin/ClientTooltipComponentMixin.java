package squeek.appleskin.mixin;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squeek.appleskin.client.TooltipOverlayHandler;

@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin extends ClientTooltipComponent
{
	@Inject(
		at = @At("HEAD"),
		method = "create(Lnet/minecraft/util/FormattedCharSequence;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
		cancellable = true
	)
	private static void AppleSkin_of(FormattedCharSequence text, CallbackInfoReturnable<ClientTooltipComponent> info)
	{
		var overlay = TooltipOverlayHandler.FoodOverlayTextComponent.fromLine(text);
		if (overlay != null)
			info.setReturnValue(overlay);
	}

	// Also allow for TooltipData conversion, needed for REI compatibility since we do
	// OrderedText -> TooltipData -> TooltipComponent for REI
	@Inject(
		at = @At("HEAD"),
		method = "create(Lnet/minecraft/world/inventory/tooltip/TooltipComponent;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
		cancellable = true
	)
	private static void AppleSkin_ofData(TooltipComponent data, CallbackInfoReturnable<ClientTooltipComponent> info)
	{
		if (data instanceof TooltipOverlayHandler.FoodOverlay)
		{
			info.setReturnValue((TooltipOverlayHandler.FoodOverlay) data);
		}
	}
}
