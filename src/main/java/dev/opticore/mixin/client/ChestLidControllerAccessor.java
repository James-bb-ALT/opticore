package dev.opticore.mixin.client;

import net.minecraft.world.level.block.entity.ChestLidController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChestLidController.class)
public interface ChestLidControllerAccessor {
    @Accessor("shouldBeOpen")
    boolean opticore$shouldBeOpen();

    @Accessor("openness")
    float opticore$openness();

    @Accessor("oOpenness")
    float opticore$oOpenness();
}
