package dev.opticore.mixin.client;

import dev.opticore.core.BlockEntityLightCache;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
public abstract class BlockEntityLightCacheMixin implements BlockEntityLightCache.Access {
    @Unique
    private int opticore$lightGeneration = -1;
    @Unique
    private BlockState opticore$lightState;
    @Unique
    private int opticore$cachedLight;

    @Override
    public int opticore$cachedLight(int generation, BlockState state) {
        if (this.opticore$lightGeneration == generation && this.opticore$lightState == state) {
            return this.opticore$cachedLight;
        }
        return -1;
    }

    @Override
    public void opticore$cacheLight(int generation, BlockState state, int light) {
        this.opticore$lightGeneration = generation;
        this.opticore$lightState = state;
        this.opticore$cachedLight = light;
    }
}
