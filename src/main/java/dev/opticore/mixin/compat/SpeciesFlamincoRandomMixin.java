package dev.opticore.mixin.compat;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fixes Species' Flaminco constructor reading {@code Level.random} during off-thread
 * chunk generation (C2ME worker threads), which triggers CheckedThreadLocalRandom
 * ConcurrentModificationException and aborts Flaminco spawning.
 */
@Pseudo
@Mixin(targets = "com.ninni.species.server.entity.mob.update_4.Flaminco", remap = false)
public abstract class SpeciesFlamincoRandomMixin {
    @Redirect(
            method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/Level;random:Lnet/minecraft/util/RandomSource;",
                    remap = true
            ),
            require = 0
    )
    private RandomSource opticore$useEntityRandom(Level level) {
        return ((LivingEntity) (Object) this).getRandom();
    }
}
