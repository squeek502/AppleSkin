package squeek.appleskin.client;


import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import squeek.appleskin.helpers.ExhaustionHelper;
import squeek.appleskin.helpers.FoodHelper;

import java.text.DecimalFormat;

public class DebugInfoHudEntry implements DebugScreenEntry
{
	public static final ResourceKey<DebugScreenEntry> ENTRY_KEY = key("food_stats");
	public static final DebugGroup GROUP = DebugGroup.Builder.titled("Food Stats").build();

	private static final DecimalFormat saturationDF = new DecimalFormat("#.##");
	private static final DecimalFormat exhaustionValDF = new DecimalFormat("0.00");
	private static final DecimalFormat exhaustionMaxDF = new DecimalFormat("#.##");

	private static ResourceKey<DebugScreenEntry> key(final String name) {
		return ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("appleskin", name));
	}

	@Override
	public void display(
		@NotNull DebugScreenDisplayer lines,
		@Nullable Level world,
		@Nullable LevelChunk clientChunk,
		@Nullable LevelChunk chunk
	)
	{
		if (world != null)
		{
			Minecraft mc = Minecraft.getInstance();
			if (mc == null || mc.player == null)
				return;

			FoodData stats = mc.player.getFoodData();
			if (stats == null)
			{
				return;
			}

			float curExhaustion = ExhaustionHelper.getExhaustion(mc.player);
			float maxExhaustion = FoodHelper.MAX_EXHAUSTION;
			lines.addFactToGroup(GROUP, "Hunger",
					fact -> fact.text(String.valueOf(stats.getFoodLevel()))
			);
			lines.addFactToGroup(GROUP, "Saturation",
					fact -> fact.text(saturationDF.format(stats.getSaturationLevel()))
			);
			lines.addFactToGroup(GROUP, "Exhaustion",
					fact -> fact.text(exhaustionValDF.format(curExhaustion) + "/" + exhaustionMaxDF.format(maxExhaustion))
			);
		}
	}
}
