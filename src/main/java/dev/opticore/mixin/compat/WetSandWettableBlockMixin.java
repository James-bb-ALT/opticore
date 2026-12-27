package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.WetSandFastCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Short-circuits WettableBlock and WettableFallingBlock randomTick when no water,
 * puddle, wetter wettable neighbor, or rain is present.
 */
@Pseudo
@Mixin(
        targets = {
                "net.hearthian.wetsand.blocks.WettableBlock",
                "net.hearthian.wetsand.blocks.WettableFallingBlock"
        },
        remap = false
)
public abstract class WetSandWettableBlockMixin {
    @Inject(
            method = {
                    "m_213898_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
                    "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"
            },
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void opticore$skipDryWettableTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {
        if (OptiCoreConfig.ENABLE_WETSAND_FAST_WATER_CHECK.get()
                && WetSandFastCheck.canSkipHumidityTick(state, level, pos)) {
            ci.cancel();
        }
    }
}
