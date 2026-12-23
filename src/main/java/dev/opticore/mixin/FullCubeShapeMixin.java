package dev.opticore.mixin;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.FullCubeShape;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase$Cache")
public abstract class FullCubeShapeMixin {
    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/shapes/Shapes;getFaceShape(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
            )
    )
    private VoxelShape opticore$canonicalFullCubeFace(VoxelShape shape, Direction dir) {
        VoxelShape face = Shapes.getFaceShape(shape, dir);
        try {
            if (!OptiCoreConfig.ENABLE_CANONICAL_FULL_CUBE_SHAPES.get()) {
                return face;
            }
        } catch (IllegalStateException ignored) {
        }
        return FullCubeShape.canonical(face);
    }
}
