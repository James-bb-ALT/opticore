package dev.opticore.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.BlockEntityLightCache;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityLightRendererMixin {
    @Unique
    private static BlockEntity opticore$currentBlockEntity;

    @Inject(method = "setupAndRender", at = @At("HEAD"))
    private static <T extends BlockEntity> void opticore$captureBlockEntity(
            BlockEntityRenderer<T> renderer,
            T blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            CallbackInfo ci) {
        if (RenderSystem.isOnRenderThread()) {
            opticore$currentBlockEntity = blockEntity;
        }
    }

    @Inject(method = "setupAndRender", at = @At("RETURN"))
    private static void opticore$releaseBlockEntity(CallbackInfo ci) {
        if (RenderSystem.isOnRenderThread()) {
            opticore$currentBlockEntity = null;
        }
    }

    @Redirect(
            method = "setupAndRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I"
            )
    )
    private static int opticore$cachedGetLightColor(BlockAndTintGetter level, BlockPos pos) {
        if (!OptiCoreConfig.ENABLE_BLOCK_ENTITY_LIGHT_CACHE.get() || !RenderSystem.isOnRenderThread()) {
            return LevelRenderer.getLightColor(level, pos);
        }
        BlockEntity be = opticore$currentBlockEntity;
        if (be != null && be.getLevel() == level && be.getBlockPos().equals(pos)) {
            int generation = BlockEntityLightCache.generation(pos.getX(), pos.getY(), pos.getZ());
            BlockState state = be.getBlockState();
            BlockEntityLightCache.Access access = (BlockEntityLightCache.Access) be;
            int cached = access.opticore$cachedLight(generation, state);
            if (cached != -1) {
                OptiCoreMetrics.BE_LIGHT_CACHE_HITS.increment();
                return cached;
            }
            OptiCoreMetrics.BE_LIGHT_CACHE_MISSES.increment();
            int computed = LevelRenderer.getLightColor(level, pos);
            access.opticore$cacheLight(generation, state, computed);
            return computed;
        }
        return LevelRenderer.getLightColor(level, pos);
    }
}
