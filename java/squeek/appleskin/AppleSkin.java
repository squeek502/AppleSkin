package squeek.appleskin;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.ResourceKey;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import squeek.appleskin.api.AppleSkinApi;
import squeek.appleskin.client.DebugInfoHudEntry;
import squeek.appleskin.client.HUDOverlayHandler;
import squeek.appleskin.client.TooltipOverlayHandler;
import squeek.appleskin.network.ClientSyncHandler;

public class AppleSkin implements ClientModInitializer {
	public static final Logger LOGGER = LogManager.getLogger();
	public static final ResourceKey<DebugScreenEntry> ENTRY_KEY = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, DebugInfoHudEntry.ENTRY_ID);

	@Override
	public void onInitializeClient() {
		ClientSyncHandler.init();
		ModConfig.init();
		HUDOverlayHandler.init();
		TooltipOverlayHandler.init();
		FabricLoader.getInstance().getEntrypointContainers("appleskin", AppleSkinApi.class).forEach(entrypoint -> {
			try {
				entrypoint.getEntrypoint().registerEvents();
			} catch (Throwable e) {
				LOGGER.error("Failed to load entrypoint for mod {}", entrypoint.getProvider().getMetadata().getId(), e);
			}
		});
		// TODO: Find where the DEBUG_SCREEN_ENTRY registry is located
		// Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, ENTRY_KEY, new DebugInfoHudEntry());
	}
}