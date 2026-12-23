package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Merged from SpawnControl & Ambient Optimizer (MIT, authors="OptimizedFPS").
 * Throttles AmbientSounds air-pocket BFS size and scan interval to eliminate heavy int[] GC churn.
 */
@Pseudo
@Mixin(targets = "team.creative.ambientsounds.engine.AmbientEngine", remap = false)
public abstract class AmbientEngineOptimizationMixin {
    @Shadow(remap = false)
    public int environmentTickTime;

    @Shadow(remap = false)
    public int airPocketCount;

    @Shadow(remap = false)
    public int airDistance;

    @Shadow(remap = false)
    public int blockScanDistance;

    @Shadow(remap = false)
    public int biomeScanDistance;

    @Inject(method = "init()V", at = @At("HEAD"), remap = false, require = 0)
    private void opticore$throttleAirPocketScanner(CallbackInfo ci) {
        try {
            if (OptiCoreConfig.COMMON_SPEC.isLoaded()
                    && !OptiCoreConfig.ENABLE_AMBIENT_SOUNDS_OPTIMIZATION.get()) {
                return;
            }
        } catch (Throwable ignored) {
            // Config may not yet be loaded during early AmbientSounds initialization; default to enabled.
        }
        if (this.environmentTickTime < 120) {
            this.environmentTickTime = 120;
        }
        if (this.airPocketCount > 2500) {
            this.airPocketCount = 2500;
        }
        if (this.airDistance > 16) {
            this.airDistance = 16;
        }
        if (this.blockScanDistance > 16) {
            this.blockScanDistance = 16;
        }
        if (this.biomeScanDistance > 4) {
            this.biomeScanDistance = 4;
        }
        OptiCoreMetrics.AMBIENT_ENGINE_THROTTLED.increment();
    }
}
