package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caches MCAClient.isPlayerRendererAllowed() to avoid rebuilding a blacklist Stream on every render check.
 */
@Pseudo
@Mixin(targets = "forge.net.conczin.mca.MCAClient", remap = false)
public abstract class MCAClientRendererCacheMixin {
    @Unique
    private static int opticore$cachedAllowed = -1;

    @Unique
    private static int opticore$callCount = 0;

    @Inject(method = "isPlayerRendererAllowed()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void opticore$returnCachedAllowed(CallbackInfoReturnable<Boolean> cir) {
        if (!OptiCoreConfig.ENABLE_MCA_PLAYER_RENDERER_CACHE.get() || opticore$cachedAllowed == -1) {
            return;
        }
        if ((++opticore$callCount & 4095) != 0) {
            OptiCoreMetrics.MCA_RENDERER_CACHE_HITS.increment();
            cir.setReturnValue(opticore$cachedAllowed == 1);
        }
    }

    @Inject(method = "isPlayerRendererAllowed()Z", at = @At("RETURN"), require = 0)
    private static void opticore$storeCachedAllowed(CallbackInfoReturnable<Boolean> cir) {
        opticore$cachedAllowed = cir.getReturnValueZ() ? 1 : 0;
    }
}
