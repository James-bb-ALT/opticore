package dev.opticore.mixin.client;

import dev.opticore.core.BlockEntityLightCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelLightInvalidationMixin {
    @Inject(method = "setSectionDirtyWithNeighbors", at = @At("TAIL"))
    private void opticore$invalidateSectionLight(int sectionX, int sectionY, int sectionZ, CallbackInfo ci) {
        BlockEntityLightCache.invalidateAround(sectionX, sectionY, sectionZ);
    }

    @Inject(method = "unload", at = @At("TAIL"))
    private void opticore$forgetChunkLight(LevelChunk chunk, CallbackInfo ci) {
        if (chunk != null) {
            BlockEntityLightCache.forgetChunk(chunk.getPos().x, chunk.getPos().z);
        }
    }
}
