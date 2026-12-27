package dev.opticore.mixin.compat;

import dev.opticore.core.AlexsCavesBiomeProbe;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Short-circuits ACBiomeRegistry.calculateBiomeSkyOverride when outside Alex's Caves biomes.
 */
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry", remap = false)
public abstract class AlexsCavesSkyOverrideMixin {
    @Inject(
            method = "calculateBiomeSkyOverride(Lnet/minecraft/world/entity/Entity;)F",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void opticore$skipSkyOverrideOutsideAC(Entity entity, CallbackInfoReturnable<Float> cir) {
        if (AlexsCavesBiomeProbe.isOutsideAlexsCaves(entity)) {
            cir.setReturnValue(0.0F);
        }
    }
}
