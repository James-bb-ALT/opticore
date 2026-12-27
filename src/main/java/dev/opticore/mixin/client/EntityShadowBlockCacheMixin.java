package dev.opticore.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.EntityShadowBlockCache;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityShadowBlockCacheMixin {
    @Shadow
    private static void shadowVertex(PoseStack.Pose pose, VertexConsumer consumer, float alpha, float x, float y, float z, float u, float v) {
        throw new AssertionError();
    }

    @Inject(method = "renderBlockShadow", at = @At("HEAD"), cancellable = true)
    private static void opticore$renderCachedBlockShadow(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            ChunkAccess chunk,
            LevelReader level,
            BlockPos pos,
            double x,
            double y,
            double z,
            float radius,
            float weight,
            CallbackInfo ci) {
        if (!OptiCoreConfig.ENABLE_ENTITY_SHADOW_BLOCK_CACHE.get() || !RenderSystem.isOnRenderThread()) {
            return;
        }
        EntityShadowBlockCache.Entry entry = EntityShadowBlockCache.getOrCompute(chunk, level, pos);
        if (!entry.hasShadow()) {
            ci.cancel();
            return;
        }
        float alpha = weight * 0.5F * entry.brightness();
        if (alpha < 0.0F) {
            ci.cancel();
            return;
        }
        if (alpha > 1.0F) {
            alpha = 1.0F;
        }
        AABB bounds = entry.bounds();
        double minX = pos.getX() + bounds.minX;
        double maxX = pos.getX() + bounds.maxX;
        double minY = pos.getY() + bounds.minY;
        double minZ = pos.getZ() + bounds.minZ;
        double maxZ = pos.getZ() + bounds.maxZ;

        float x0 = (float) (minX - x);
        float x1 = (float) (maxX - x);
        float y0 = (float) (minY - y);
        float z0 = (float) (minZ - z);
        float z1 = (float) (maxZ - z);

        float u0 = -x0 / 2.0F / radius + 0.5F;
        float u1 = -x1 / 2.0F / radius + 0.5F;
        float v0 = -z0 / 2.0F / radius + 0.5F;
        float v1 = -z1 / 2.0F / radius + 0.5F;

        shadowVertex(pose, consumer, alpha, x0, y0, z0, u0, v0);
        shadowVertex(pose, consumer, alpha, x0, y0, z1, u0, v1);
        shadowVertex(pose, consumer, alpha, x1, y0, z1, u1, v1);
        shadowVertex(pose, consumer, alpha, x1, y0, z0, u1, v0);
        ci.cancel();
    }
}
