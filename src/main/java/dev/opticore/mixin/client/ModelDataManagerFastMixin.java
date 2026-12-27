package dev.opticore.mixin.client;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelDataManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Eliminates per-block ChunkPos allocations and redundant refreshAt/map lookups in Forge's
 * ModelDataManager when no custom ModelData or pending refreshes exist.
 */
@Mixin(value = ModelDataManager.class, remap = false)
public abstract class ModelDataManagerFastMixin {
    @Shadow @Final private Map<ChunkPos, Set<BlockPos>> needModelDataRefresh;
    @Shadow @Final private Map<ChunkPos, Map<BlockPos, ModelData>> modelDataCache;

    @Inject(method = "getAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraftforge/client/model/data/ModelData;",
            at = @At("HEAD"), cancellable = true)
    private void opticore$fastGetAtBlockPos(BlockPos pos, CallbackInfoReturnable<ModelData> cir) {
        if (OptiCoreConfig.ENABLE_FORGE_MODEL_DATA_FAST_PATH.get()
                && this.modelDataCache.isEmpty()
                && this.needModelDataRefresh.isEmpty()) {
            OptiCoreMetrics.MODEL_DATA_FAST_SKIPS.increment();
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getAt(Lnet/minecraft/world/level/ChunkPos;)Ljava/util/Map;",
            at = @At("HEAD"), cancellable = true)
    private void opticore$fastGetAtChunkPos(ChunkPos pos, CallbackInfoReturnable<Map<BlockPos, ModelData>> cir) {
        if (OptiCoreConfig.ENABLE_FORGE_MODEL_DATA_FAST_PATH.get()
                && this.modelDataCache.isEmpty()
                && this.needModelDataRefresh.isEmpty()) {
            OptiCoreMetrics.MODEL_DATA_FAST_SKIPS.increment();
            cir.setReturnValue(Collections.emptyMap());
        }
    }

    @Inject(method = "refreshAt", at = @At("HEAD"), cancellable = true)
    private void opticore$fastRefreshAt(ChunkPos pos, CallbackInfo ci) {
        if (OptiCoreConfig.ENABLE_FORGE_MODEL_DATA_FAST_PATH.get()
                && this.needModelDataRefresh.isEmpty()) {
            OptiCoreMetrics.MODEL_DATA_FAST_SKIPS.increment();
            ci.cancel();
        }
    }
}
