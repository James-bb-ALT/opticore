package dev.opticore.mixin.compat;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.Map;

/**
 * Wraps ForgeZetaEventBus.convertedHandlers in Collections.synchronizedMap so concurrent
 * Forge CONSTRUCT initialization of Quark and Supplementaries cannot race on Object2ObjectOpenHashMap.
 */
@Pseudo
@Mixin(targets = "org.violetmoon.zetaimplforge.event.ForgeZetaEventBus", remap = false)
public abstract class ZetaEventBusThreadSafetyMixin {
    @Shadow(remap = false)
    @Final
    @Mutable
    private Map<Object, Object> convertedHandlers;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void opticore$synchronizeConvertedHandlers(CallbackInfo ci) {
        if (this.convertedHandlers != null) {
            this.convertedHandlers = Collections.synchronizedMap(this.convertedHandlers);
        }
    }
}
