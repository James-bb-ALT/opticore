package dev.opticore.mixin.client;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.DebugTextCache;
import net.minecraft.Util;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayCacheMixin {
    @Inject(method = "getGameInformation", at = @At("HEAD"), cancellable = true)
    private void opticore$getCachedGameInfo(CallbackInfoReturnable<List<String>> cir) {
        if (!OptiCoreConfig.ENABLE_DEBUG_TEXT_CACHE.get()) {
            return;
        }
        List<String> cached = DebugTextCache.getGameInfoIfFresh(
                Util.getMillis(), OptiCoreConfig.DEBUG_TEXT_CACHE_INTERVAL_MS.get());
        if (cached != null) {
            cir.setReturnValue(new ArrayList<>(cached));
        }
    }

    @Inject(method = "getGameInformation", at = @At("RETURN"))
    private void opticore$putCachedGameInfo(CallbackInfoReturnable<List<String>> cir) {
        if (OptiCoreConfig.ENABLE_DEBUG_TEXT_CACHE.get() && cir.getReturnValue() != null) {
            DebugTextCache.putGameInfo(Util.getMillis(), cir.getReturnValue());
        }
    }

    @Inject(method = "getSystemInformation", at = @At("HEAD"), cancellable = true)
    private void opticore$getCachedSystemInfo(CallbackInfoReturnable<List<String>> cir) {
        if (!OptiCoreConfig.ENABLE_DEBUG_TEXT_CACHE.get()) {
            return;
        }
        List<String> cached = DebugTextCache.getSystemInfoIfFresh(
                Util.getMillis(), OptiCoreConfig.DEBUG_TEXT_CACHE_INTERVAL_MS.get());
        if (cached != null) {
            cir.setReturnValue(new ArrayList<>(cached));
        }
    }

    @Inject(method = "getSystemInformation", at = @At("RETURN"))
    private void opticore$putCachedSystemInfo(CallbackInfoReturnable<List<String>> cir) {
        if (OptiCoreConfig.ENABLE_DEBUG_TEXT_CACHE.get() && cir.getReturnValue() != null) {
            DebugTextCache.putSystemInfo(Util.getMillis(), cir.getReturnValue());
        }
    }
}
