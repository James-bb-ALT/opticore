package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents FaunaEngine's SpawnCondition$NearRoost from calling ServerLevel.getBlockEntity()
 * on unloaded chunks, which otherwise blocks the server thread on synchronous chunk loads.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.spawn.SpawnCondition$NearRoost", remap = false)
public abstract class FaunaEngineNearRoostMixin {
    @Redirect(
            method = "test(Lnet/magister/liberanimalium/spawn/SpawnContext;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;m_7702_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private BlockEntity opticore$guardNearRoostBlockEntity(ServerLevel level, BlockPos pos) {
        if (!OptiCoreConfig.ENABLE_FAUNA_ENGINE_CHUNK_GUARD.get()) {
            return level.getBlockEntity(pos);
        }
        if (level.isOutsideBuildHeight(pos)) {
            return null;
        }
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            OptiCoreMetrics.FAUNA_UNLOADED_SKIPS.increment();
            return null;
        }
        return chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
    }
}
