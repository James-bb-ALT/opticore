package dev.opticore.mixin.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.BufferGrowth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.nio.ByteBuffer;

@Mixin(BufferBuilder.class)
public abstract class BufferBuilderGrowthMixin {
    @Shadow
    private ByteBuffer buffer;

    @ModifyArg(
            method = "ensureCapacity(I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/MemoryTracker;resize(Ljava/nio/ByteBuffer;I)Ljava/nio/ByteBuffer;"
            ),
            index = 1
    )
    private int opticore$geometricGrowth(int requestedCapacity) {
        try {
            if (!OptiCoreConfig.ENABLE_BUFFER_GEOMETRIC_GROWTH.get()) {
                return requestedCapacity;
            }
        } catch (IllegalStateException ignored) {
            return requestedCapacity;
        }
        return BufferGrowth.geometricCapacity(this.buffer.capacity(), requestedCapacity);
    }
}
