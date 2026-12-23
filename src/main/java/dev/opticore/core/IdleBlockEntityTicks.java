package dev.opticore.core;

import dev.opticore.config.OptiCoreConfig;
import dev.opticore.mixin.client.BaseSpawnerAccessor;
import dev.opticore.mixin.client.ChestLidControllerAccessor;
import dev.opticore.mixin.client.ChestLidHolderAccessor;
import dev.opticore.mixin.client.EnderChestLidHolderAccessor;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraftforge.fml.ModList;

/**
 * Skips redundant client-side BlockEntity ticks for completely idle vanilla
 * chests, ender chests, and out-of-range spawners.
 * Ported from Polyfrost/Polydium (IdleBlockEntityTicks).
 */
public final class IdleBlockEntityTicks {
    private static final boolean SKIP_CHESTS = !ModList.get().isLoaded("obe");

    private IdleBlockEntityTicks() {}

    public static boolean isIdle(BlockEntity entity) {
        if (entity == null || !OptiCoreConfig.ENABLE_IDLE_BLOCK_ENTITY_TICKS.get()) {
            return false;
        }
        Level level = entity.getLevel();
        if (level == null || !level.isClientSide()) {
            return false;
        }

        Class<?> type = entity.getClass();
        if (type == SpawnerBlockEntity.class) {
            if (isStillAndAlone(level, entity, ((SpawnerBlockEntity) entity).getSpawner())) {
                OptiCoreMetrics.IDLE_BE_TICKS_SKIPPED.increment();
                return true;
            }
            return false;
        }
        if (!SKIP_CHESTS) {
            return false;
        }
        ChestLidController controller = null;
        if (type == ChestBlockEntity.class || type == TrappedChestBlockEntity.class) {
            controller = ((ChestLidHolderAccessor) entity).opticore$chestLidController();
        } else if (type == EnderChestBlockEntity.class) {
            controller = ((EnderChestLidHolderAccessor) entity).opticore$chestLidController();
        }
        if (controller != null && isResting((ChestLidControllerAccessor) controller)) {
            OptiCoreMetrics.IDLE_BE_TICKS_SKIPPED.increment();
            return true;
        }
        return false;
    }

    private static boolean isResting(ChestLidControllerAccessor lid) {
        float openness = lid.opticore$openness();
        boolean moving = lid.opticore$shouldBeOpen() ? openness < 1.0F : openness > 0.0F;
        return !moving && Float.floatToRawIntBits(lid.opticore$oOpenness()) == Float.floatToRawIntBits(openness);
    }

    private static boolean isStillAndAlone(Level level, BlockEntity entity, BaseSpawner spawner) {
        BaseSpawnerAccessor acc = (BaseSpawnerAccessor) spawner;
        return Double.doubleToRawLongBits(acc.opticore$oSpin()) == Double.doubleToRawLongBits(acc.opticore$spin())
                && !acc.opticore$isNearPlayer(level, entity.getBlockPos());
    }
}
