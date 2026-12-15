package squeek.appleskin.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import squeek.appleskin.ModConfig;
import squeek.appleskin.api.event.TooltipOverlayEvent;
import squeek.appleskin.helpers.FoodHelper;
import squeek.appleskin.helpers.KeyHelper;
import squeek.appleskin.helpers.TextureHelper;
import squeek.appleskin.helpers.TextureHelper.FoodType;

import java.util.List;
import java.util.function.IntFunction;

public class TooltipOverlayHandler
{
	public static TooltipOverlayHandler INSTANCE;

	private static final Style ICON = Style.EMPTY.withoutShadow();
	private static final Component[] SATURATION = saturationIcons(false);
	private static final Component[] NEGATIVE_SATURATION = saturationIcons(true);

	public static void init()
	{
		INSTANCE = new TooltipOverlayHandler();
	}

	public void onItemTooltip(ItemStack stack, Player player, Item.TooltipContext context, TooltipFlag type, List<Component> tooltip)
	{
		if (ModConfig.INSTANCE == null || stack.isEmpty())
			return;
		if (!type.isCreative() && stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).hideTooltip())
			return;
		if (!ModConfig.INSTANCE.showFoodValuesInTooltipAlways && !(ModConfig.INSTANCE.showFoodValuesInTooltip && KeyHelper.isShiftKeyDown()))
			return;

		var food = FoodHelper.query(stack, player);
		if (food == null)
			return;

		FoodProperties base = food.defaultFoodComponent;
		FoodProperties modified = food.modifiedFoodComponent;
		var pre = new TooltipOverlayEvent.Pre(stack, base, modified);
		TooltipOverlayEvent.Pre.EVENT.invoker().interact(pre);
		int hunger = Math.max(base.nutrition(), modified.nutrition());
		if (pre.isCanceled || hunger == 0)
			return;

		boolean rotten = FoodHelper.isRotten(food.consumableComponent);
		var event = new TooltipOverlayEvent.Render(stack, base, modified,
			iconLine(hunger, i -> hungerIcon(base.nutrition() - i, modified.nutrition() - i, rotten)),
			iconLine(Math.max(base.saturation(), modified.saturation()), i -> saturationIcon(modified.saturation(), i)));
		TooltipOverlayEvent.Render.EVENT.invoker().interact(event);
		try
		{
			tooltip.add(event.isCanceled ? CommonComponents.SPACE : event.hunger);
			tooltip.add(event.isCanceled ? CommonComponents.SPACE : event.saturation);
		}
		catch (UnsupportedOperationException ignored)
		{
			// Some items return immutable tooltip lists e.g. the item has the HIDE_TOOLTIP component.
			// In addition to checking for that component, we catch this exception
			// just in case there are other reasons the list could be immutable.
		}
	}

	private static MutableComponent icon(Identifier sprite)
	{
		return Component.object(new AtlasSprite(AtlasIds.GUI, sprite), CommonComponents.EMPTY).setStyle(ICON);
	}

	private static Component[] saturationIcons(boolean negative)
	{
		Component[] icons = new Component[5];
		for (int i = 0; i < icons.length; i++)
			icons[i] = icon(TextureHelper.getSaturationTexture(negative, i));
		return icons;
	}

	private static Component hungerIcon(int base, int modified, boolean rotten)
	{
		FoodType type = modified <= 0 ? FoodType.EMPTY : modified == 1 ? FoodType.HALF : FoodType.FULL;
		MutableComponent cell = icon(TextureHelper.getTooltipFoodTexture(rotten, type));
		if (type == FoodType.EMPTY)
			return cell.withColor(0x9E3030);
		if (base != modified && Math.min(base, modified) < 2)
			cell.withColor(modified > base ? 0x80FF80 : 0xFF8080);
		return cell;
	}

	private static Component saturationIcon(float saturation, int offset)
	{
		float remaining = Math.abs(saturation) - offset;
		int fill = remaining >= 2 ? 4 : remaining > 1 ? 3 : remaining > 0.5f ? 2 : remaining > 0 ? 1 : 0;
		return saturation < 0 ? NEGATIVE_SATURATION[fill] : SATURATION[fill];
	}

	private static Component iconLine(float points, IntFunction<Component> iconAt)
	{
		int bars = (int) Math.ceil(Math.abs(points) / 2f);
		int count = bars > 10 || bars == 0 ? 1 : bars;
		MutableComponent line = Component.empty();
		for (int i = count - 1; i >= 0; i--)
			line.append(iconAt.apply(i * 2));
		if (count != bars)
			line.append(Component.literal(" x" + (points < 0 ? -bars : bars)).withColor(0xAAAAAA));
		return line;
	}
}
