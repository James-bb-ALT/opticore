package dev.opticore.mixin.compat;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Throttles AstikorCartsRedux AvoidCartGoal.canUse() scans so mobs do not query entity lists every tick.
 */
@Pseudo
@Mixin(targets = "com.jusipat.astikorcartsredux.entity.ai.goal.AvoidCartGoal", remap = false)
public abstract class AstikorAvoidCartGoalMixin {
    @Shadow
    protected PathfinderMob mob;

    @Unique
    private int opticore$nextCheckTick;

    @Inject(method = {"m_8036_()Z", "canUse()Z"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void opticore$throttleAvoidCart(CallbackInfoReturnable<Boolean> cir) {
        if (!OptiCoreConfig.ENABLE_ASTIKOR_AVOID_CART_THROTTLE.get() || this.mob == null) {
            return;
        }
        int tick = this.mob.tickCount;
        if (tick < this.opticore$nextCheckTick) {
            OptiCoreMetrics.ASTIKOR_CART_THROTTLED.increment();
            cir.setReturnValue(false);
            return;
        }
        this.opticore$nextCheckTick = tick + 10 + (this.mob.getId() & 3);
    }
}
