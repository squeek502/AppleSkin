package squeek.appleskin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;
import squeek.appleskin.helpers.HungerHelper;

import java.text.DecimalFormat;

public class DebugInfoHandler {
  private static final DecimalFormat saturationDF = new DecimalFormat("#.##");
  private static final DecimalFormat exhaustionValDF = new DecimalFormat("0.00");
  private static final DecimalFormat exhaustionMaxDF = new DecimalFormat("#.##");

  public static final DebugGroup SECTION = DebugGroup.Builder.titled("AppleSkin").build();

  public static void register(RegisterEvent event) {
    event.register(ClientRegistries.DEBUG_SCREEN_ENTRY, registry -> {
      registry.register(FoodStatsDebugEntry.ENTRY_ID, new FoodStatsDebugEntry());
    });
  }

  public static class FoodStatsDebugEntry implements DebugScreenEntry {
    public static final Identifier ENTRY_ID = Identifier.fromNamespaceAndPath("appleskin", "food_stats");

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk,
        @Nullable LevelChunk serverChunk) {
      if (level != null) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
          return;
        }

        FoodData stats = mc.player.getFoodData();
        float curExhaustion = stats.exhaustionLevel;
        float maxExhaustion = HungerHelper.getMaxExhaustion(mc.player);
        displayer.addToGroup(SECTION,
            "hunger: " + stats.getFoodLevel() + ", sat: " + saturationDF.format(stats.getSaturationLevel()) + ", exh: "
                + exhaustionValDF.format(curExhaustion) + "/" + exhaustionMaxDF.format(maxExhaustion));
      }
    }
  }
}
