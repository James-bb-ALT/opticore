package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents FaunaEngine's SpawnCondition$CaveSize BFS from crossing into unloaded chunks.
 * Returns solid STONE for unloaded positions so the air flood-fill stops cleanly.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.spawn.SpawnCondition$CaveSize", remap = false)
public abstract class FaunaEngineCaveSizeMixin {
    @Redirect(
            method = "test(Lnet/magister/liberanimalium/spawn/SpawnContext;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;m_8055_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private BlockState opticore$guardCaveSizeBlockState(ServerLevel level, BlockPos pos) {
        if (!OptiCoreConfig.ENABLE_FAUNA_ENGINE_CHUNK_GUARD.get()) {
            return level.getBlockState(pos);
        }
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            OptiCoreMetrics.FAUNA_UNLOADED_SKIPS.increment();
            return Blocks.STONE.defaultBlockState();
        }
        return chunk.getBlockState(pos);
    }
}
