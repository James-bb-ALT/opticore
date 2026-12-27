package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Merged from architectury-biome-sync-fix (MIT).
 * Replaces Architectury's BiomeModificationsImpl backing lists with CopyOnWriteArrayList
 * to prevent ConcurrentModificationException during parallel Forge mod loading.
 */
@Pseudo
@Mixin(targets = "dev.architectury.registry.level.biome.forge.BiomeModificationsImpl", remap = false)
public abstract class BiomeModificationsImplMixin {
    private static final Logger OPTICORE_LOG = LoggerFactory.getLogger("opticore");

    @Shadow(remap = false)
    @Final
    @Mutable
    private static List<Object> ADDITIONS;

    @Shadow(remap = false)
    @Final
    @Mutable
    private static List<Object> POST_PROCESSING;

    @Shadow(remap = false)
    @Final
    @Mutable
    private static List<Object> REMOVALS;

    @Shadow(remap = false)
    @Final
    @Mutable
    private static List<Object> REPLACEMENTS;

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 0)
    private static void opticore$makeBiomeListsThreadSafe(CallbackInfo ci) {
        try {
            if (OptiCoreConfig.COMMON_SPEC.isLoaded()
                    && !OptiCoreConfig.ENABLE_ARCHITECTURY_BIOME_SYNC_FIX.get()) {
                return;
            }
        } catch (Throwable ignored) {
            // Config may not yet be loaded during early class initialization; default to enabled.
        }
        if (ADDITIONS != null && !(ADDITIONS instanceof CopyOnWriteArrayList)) {
            ADDITIONS = new CopyOnWriteArrayList<>(ADDITIONS);
        }
        if (POST_PROCESSING != null && !(POST_PROCESSING instanceof CopyOnWriteArrayList)) {
            POST_PROCESSING = new CopyOnWriteArrayList<>(POST_PROCESSING);
        }
        if (REMOVALS != null && !(REMOVALS instanceof CopyOnWriteArrayList)) {
            REMOVALS = new CopyOnWriteArrayList<>(REMOVALS);
        }
        if (REPLACEMENTS != null && !(REPLACEMENTS instanceof CopyOnWriteArrayList)) {
            REPLACEMENTS = new CopyOnWriteArrayList<>(REPLACEMENTS);
        }
        OptiCoreMetrics.BIOME_SYNC_LISTS_WRAPPED.incrementAndGet();
        OPTICORE_LOG.info("[OptiCore] Wrapped Architectury BiomeModificationsImpl lists with CopyOnWriteArrayList.");
    }
}
