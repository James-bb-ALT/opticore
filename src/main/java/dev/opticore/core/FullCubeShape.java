package dev.opticore.core;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Canonicalizes empty and full-cube face VoxelShapes during BlockState cache
 * initialization so thousands of modded blocks share singleton instances.
 * Ported from Polyfrost/Polydium (FullCubeShape).
 */
public final class FullCubeShape {
    private FullCubeShape() {}

    public static VoxelShape canonical(VoxelShape face) {
        if (face == null || face == Shapes.empty() || face == Shapes.block()) {
            return face;
        }
        if (face.isEmpty()) {
            OptiCoreMetrics.FULL_CUBE_SHAPES_CANONICALIZED.increment();
            return Shapes.empty();
        }
        if (Block.isShapeFullBlock(face)) {
            OptiCoreMetrics.FULL_CUBE_SHAPES_CANONICALIZED.increment();
            return Shapes.block();
        }
        return face;
    }
}
