package dev.opticore.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BaseSpawner.class)
public interface BaseSpawnerAccessor {
    @Accessor("spin")
    double opticore$spin();

    @Accessor("oSpin")
    double opticore$oSpin();

    @Invoker("isNearPlayer")
    boolean opticore$isNearPlayer(Level level, BlockPos pos);
}
