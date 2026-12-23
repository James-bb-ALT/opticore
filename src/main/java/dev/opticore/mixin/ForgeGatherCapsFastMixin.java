package dev.opticore.mixin;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.ForgeEventBusHelper;
import dev.opticore.core.OptiCoreMetrics;
import java.util.Collections;
import net.minecraftforge.common.capabilities.CapabilityDispatcher;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Avoids allocating AttachCapabilitiesEvent and posting to Forge's EventBus when zero
 * listeners are registered for AttachCapabilitiesEvent.
 */
@Mixin(value = ForgeEventFactory.class, remap = false)
public abstract class ForgeGatherCapsFastMixin {
    @Inject(method = "gatherCapabilities(Ljava/lang/Class;Lnet/minecraftforge/common/capabilities/ICapabilityProvider;Lnet/minecraftforge/common/capabilities/ICapabilityProvider;)Lnet/minecraftforge/common/capabilities/CapabilityDispatcher;",
            at = @At("HEAD"), cancellable = true)
    private static <T extends ICapabilityProvider> void opticore$skipEmptyGatherCaps(
            Class<? extends T> type,
            T provider,
            ICapabilityProvider parent,
            CallbackInfoReturnable<CapabilityDispatcher> cir) {
        if (OptiCoreConfig.ENABLE_FORGE_GATHER_CAPS_FAST_PATH.get()
                && !ForgeEventBusHelper.hasListeners(AttachCapabilitiesEvent.class)) {
            OptiCoreMetrics.GATHER_CAPS_SKIPS.increment();
            cir.setReturnValue(parent != null
                    ? new CapabilityDispatcher(Collections.emptyMap(), Collections.emptyList(), parent)
                    : null);
        }
    }
}
