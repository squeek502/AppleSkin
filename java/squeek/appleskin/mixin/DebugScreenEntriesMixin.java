package squeek.appleskin.mixin;

import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squeek.appleskin.client.DebugInfoHudEntry;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesMixin {
    @Inject(at = @At("TAIL"), method = "bootstrap")
    private static void appleskin$registerDebugHudEntry(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci) {
        Registry.register(registry, DebugInfoHudEntry.ENTRY_KEY, new DebugInfoHudEntry());
    }
}
