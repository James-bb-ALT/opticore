package dev.opticore.mixin.compat;

import dev.opticore.core.AlexsCavesBiomeProbe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Short-circuits Alex's Caves per-tick 6x6x6 Gaussian biome sampling when no Alex's Caves biome is nearby.
 */
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.client.event.ClientEvents", remap = false)
public abstract class AlexsCavesClientEventsMixin {
    @Inject(
            method = "calculateBiomeAmbientLight(Lnet/minecraft/world/entity/Entity;)F",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void opticore$skipAmbientLightOutsideAC(Entity entity, CallbackInfoReturnable<Float> cir) {
        if (AlexsCavesBiomeProbe.isOutsideAlexsCaves(entity)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(
            method = "calculateBiomeFogNearness(Lnet/minecraft/world/entity/Entity;)F",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void opticore$skipFogNearnessOutsideAC(Entity entity, CallbackInfoReturnable<Float> cir) {
        if (AlexsCavesBiomeProbe.isOutsideAlexsCaves(entity)) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(
            method = "calculateBiomeWaterFogFarness(Lnet/minecraft/world/entity/Entity;)F",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void opticore$skipWaterFogFarnessOutsideAC(Entity entity, CallbackInfoReturnable<Float> cir) {
        if (AlexsCavesBiomeProbe.isOutsideAlexsCaves(entity)) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(
            method = "calculateBiomeLightColor(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void opticore$skipLightColorOutsideAC(Entity entity, CallbackInfoReturnable<Vec3> cir) {
        if (AlexsCavesBiomeProbe.isOutsideAlexsCaves(entity)) {
            cir.setReturnValue(AlexsCavesBiomeProbe.DEFAULT_LIGHT_COLOR);
        }
    }
}
