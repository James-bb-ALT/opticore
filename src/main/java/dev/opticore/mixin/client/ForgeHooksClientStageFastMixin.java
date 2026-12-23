package dev.opticore.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.ForgeEventBusHelper;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips RenderLevelStageEvent allocation, profiler push/pop, and EventBus dispatch when no
 * listeners are registered for RenderLevelStageEvent.
 */
@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class ForgeHooksClientStageFastMixin {
    @Inject(method = "dispatchRenderStage(Lnet/minecraftforge/client/event/RenderLevelStageEvent$Stage;Lnet/minecraft/client/renderer/LevelRenderer;Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;ILnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;)V",
            at = @At("HEAD"), cancellable = true)
    private static void opticore$skipEmptyRenderStage(
            RenderLevelStageEvent.Stage stage,
            LevelRenderer levelRenderer,
            PoseStack poseStack,
            Matrix4f projectionMatrix,
            int renderTick,
            Camera camera,
            Frustum frustum,
            CallbackInfo ci) {
        if (OptiCoreConfig.ENABLE_FORGE_RENDER_STAGE_FAST_PATH.get()
                && !ForgeEventBusHelper.hasListeners(RenderLevelStageEvent.class)) {
            OptiCoreMetrics.RENDER_STAGE_SKIPS.increment();
            ci.cancel();
        }
    }
}
