package squeek.appleskin.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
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

import java.util.List;

public class TooltipOverlayHandler
{
	public static TooltipOverlayHandler INSTANCE;

	private static final Style ICON = Style.EMPTY.withoutShadow().withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("appleskin", "tooltip")));
	private static final String TRIM = "\ue020";
	private static final String OVERLAP = "\ue021"; // Back up one 9px hunger cell.
	private static final Component EMPTY_HUNGER = icon("\ue000" + TRIM);
	private static final String OUTLINE = OVERLAP + "\ue001" + TRIM;
	private static final Component[] SATURATION = saturationIcons('\ue010');
	private static final Component[] NEGATIVE_SATURATION = saturationIcons('\ue015');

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
		if (pre.isCanceled || Math.max(base.nutrition(), modified.nutrition()) == 0)
			return;

		var event = new TooltipOverlayEvent.Render(stack, base, modified,
			hungerLine(base.nutrition(), modified.nutrition(), FoodHelper.isRotten(food.consumableComponent)),
			saturationLine(base.saturation(), modified.saturation()));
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

	private static MutableComponent icon(String glyphs)
	{
		return Component.literal(glyphs).setStyle(ICON);
	}

	private static Component hungerLine(int base, int modified, boolean rotten)
	{
		int points = Math.max(base, modified);
		int bars = (int) Math.ceil(Math.abs(points) / 2f);
		MutableComponent line = Component.empty();
		for (int i = bars > 10 ? 0 : (bars - 1) * 2; i >= 0; i -= 2)
		{
			line.append(EMPTY_HUNGER);
			int outline = outlineColor(base, modified, i);
			if (outline != 0)
				line.append(icon(OUTLINE).withColor(outline));
			if (base > modified && base > i && modified <= i + 1)
				line.append(hungerFill(rotten, base - i).withColor(0x555555));
			if (modified > i)
				line.append(hungerFill(rotten, modified - i));
		}
		return finishLine(line, bars, points);
	}

	private static MutableComponent hungerFill(boolean rotten, int remaining)
	{
		if (rotten)
			return icon(remaining == 1 ? OVERLAP + "\ue005" : OVERLAP + "\ue004");
		return icon(remaining == 1 ? OVERLAP + "\ue003" : OVERLAP + "\ue002");
	}

	private static int outlineColor(int base, int modified, int i)
	{
		if (modified < 0)
			return 0xFFFFFF;
		if (modified > base && base <= i)
			return 0x0F5205;
		if (modified == base || modified > i + 1)
			return 0;
		return modified == i + 1 ? 0x873614 : 0x500000;
	}

	private static Component[] saturationIcons(char empty)
	{
		Component[] icons = new Component[5];
		for (int i = 0; i < icons.length; i++)
		{
			MutableComponent glyph = icon((char) (empty + i) + TRIM);
			icons[i] = i == 0 ? glyph.withColor(0x808080) : glyph;
		}
		return icons;
	}

	private static Component saturationLine(float base, float modified)
	{
		float points = Math.max(base, modified);
		int bars = (int) Math.ceil(Math.abs(points) / 2f);
		Component[] icons = modified < 0 ? NEGATIVE_SATURATION : SATURATION;
		MutableComponent line = Component.empty();
		for (int i = bars > 10 || bars == 0 ? 0 : (bars - 1) * 2; i >= 0; i -= 2)
		{
			float remaining = Math.abs(modified) - i;
			int fill = remaining >= 2 ? 4 : remaining > 1 ? 3 : remaining > 0.5f ? 2 : remaining > 0 ? 1 : 0;
			line.append(icons[fill]);
		}
		return finishLine(line, bars, points);
	}

	private static Component finishLine(MutableComponent line, int bars, float points)
	{
		if (bars > 10 || bars == 0)
			line.append(Component.literal(" x" + (points < 0 ? -bars : bars)).withColor(0xAAAAAA));
		return line;
	}
}
