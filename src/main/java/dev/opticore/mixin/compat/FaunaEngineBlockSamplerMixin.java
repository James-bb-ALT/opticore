package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Optimizes FaunaEngine's BlockSampler.gather() hot path:
 * 1) Treats only truly moving blocks (ShulkerBoxBlock, MovingPistonBlock) as volatile so static
 *    blocks with hasDynamicShape()=true do not invalidate GatherCache on every rendered frame.
 * 2) Rejects disjoint VoxelShape bounding boxes in O(1) before Shapes.joinIsNotEmpty().
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.anim.rig.BlockSampler", remap = false)
public abstract class FaunaEngineBlockSamplerMixin {
    @Redirect(
            method = "gather(Lnet/magister/liberanimalium/anim/core/math/Box;)Ljava/util/List;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;m_49967_()Z",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private boolean opticore$onlyTrulyMovingBlocksAreVolatile(Block block) {
        if (!OptiCoreConfig.ENABLE_FAUNA_ENGINE_BLOCK_SAMPLER_FAST_PATH.get()) {
            return block.hasDynamicShape();
        }
        if (block instanceof ShulkerBoxBlock || block instanceof MovingPistonBlock) {
            return true;
        }
        if (block.hasDynamicShape()) {
            OptiCoreMetrics.FAUNA_SAMPLER_FAST_HITS.increment();
        }
        return false;
    }

    @Redirect(
            method = "gather(Lnet/magister/liberanimalium/anim/core/math/Box;)Ljava/util/List;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/shapes/Shapes;m_83157_(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/BooleanOp;)Z",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private boolean opticore$fastBoundsRejectBeforeShapeJoin(VoxelShape a, VoxelShape b, BooleanOp op) {
        if (OptiCoreConfig.ENABLE_FAUNA_ENGINE_BLOCK_SAMPLER_FAST_PATH.get() && op == BooleanOp.AND) {
            if (a.isEmpty() || b.isEmpty()
                    || a.max(Direction.Axis.X) <= b.min(Direction.Axis.X) + 1.0E-7D
                    || a.min(Direction.Axis.X) >= b.max(Direction.Axis.X) - 1.0E-7D
                    || a.max(Direction.Axis.Y) <= b.min(Direction.Axis.Y) + 1.0E-7D
                    || a.min(Direction.Axis.Y) >= b.max(Direction.Axis.Y) - 1.0E-7D
                    || a.max(Direction.Axis.Z) <= b.min(Direction.Axis.Z) + 1.0E-7D
                    || a.min(Direction.Axis.Z) >= b.max(Direction.Axis.Z) - 1.0E-7D) {
                OptiCoreMetrics.FAUNA_SAMPLER_FAST_HITS.increment();
                return false;
            }
        }
        return Shapes.joinIsNotEmpty(a, b, op);
    }
}
