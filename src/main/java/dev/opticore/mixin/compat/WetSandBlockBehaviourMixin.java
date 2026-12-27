package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.WetSandFastCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs before Wet Sand's BlockBehaviourMixin (default priority 1000) to skip its
 * 343-block scan on unaffected sand/shorestone when no water, puddle, wetter block,
 * or rain is present.
 */
@Mixin(value = BlockBehaviour.class, priority = 900)
public abstract class WetSandBlockBehaviourMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void opticore$skipDrySandWetTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {
        if (OptiCoreConfig.ENABLE_WETSAND_FAST_WATER_CHECK.get()
                && WetSandFastCheck.isUnaffectedWettableBlock(state.getBlock())
                && WetSandFastCheck.canSkipHumidityTick(state, level, pos)) {
            ci.cancel();
        }
    }
}
