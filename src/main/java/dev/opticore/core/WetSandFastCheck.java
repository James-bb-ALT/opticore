package dev.opticore.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Cached block lookups and non-creating chunk neighbor checks to short-circuit
 * Wet Sand's 343-block withinManhattan scan when no water, puddle, wetter block,
 * or rain is present.
 */
public final class WetSandFastCheck {
    private static final ResourceLocation PUDDLE_ID = new ResourceLocation("puddleflood", "puddle");
    private static final ResourceLocation SHORESTONE_ID = new ResourceLocation("hybrid_aquatic", "shorestone");
    private static final ResourceLocation BARNACLE_SHORESTONE_ID =
            new ResourceLocation("hybrid_aquatic", "barnacle_shorestone");
    private static final TagKey<Block> WETTABLE_TAG =
            TagKey.create(Registries.BLOCK, new ResourceLocation("wet-sand", "wettable"));
    private static final Direction[] DIRECTIONS = Direction.values();

    private static volatile boolean resolved;
    private static Block puddleBlock;
    private static Block shorestoneBlock;
    private static Block barnacleShorestoneBlock;

    private WetSandFastCheck() {}

    private static void ensureResolved() {
        if (resolved) {
            return;
        }
        puddleBlock = resolveOptional(PUDDLE_ID);
        shorestoneBlock = resolveOptional(SHORESTONE_ID);
        barnacleShorestoneBlock = resolveOptional(BARNACLE_SHORESTONE_ID);
        resolved = true;
    }

    private static Block resolveOptional(ResourceLocation id) {
        Block b = ForgeRegistries.BLOCKS.getValue(id);
        return (b != null && b != Blocks.AIR) ? b : null;
    }

    public static boolean isPuddleBlock(BlockState state) {
        ensureResolved();
        Block pb = puddleBlock;
        return pb != null && state.getBlock() == pb;
    }

    public static boolean isUnaffectedWettableBlock(Block block) {
        if (block == Blocks.SAND || block == Blocks.RED_SAND) {
            return true;
        }
        ensureResolved();
        return (shorestoneBlock != null && block == shorestoneBlock)
                || (barnacleShorestoneBlock != null && block == barnacleShorestoneBlock);
    }

    public static boolean canSkipHumidityTick(BlockState state, ServerLevel level, BlockPos pos) {
        if (level.isRaining() && level.isRainingAt(pos.above())) {
            return false;
        }
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Block selfBlock = state.getBlock();
        for (Direction dir : DIRECTIONS) {
            mutable.setWithOffset(pos, dir);
            LevelChunk chunk = level.getChunkSource().getChunkNow(mutable.getX() >> 4, mutable.getZ() >> 4);
            if (chunk == null) {
                continue;
            }
            BlockState ns = chunk.getBlockState(mutable);
            FluidState nf = ns.getFluidState();
            if (nf.is(Fluids.WATER) || nf.is(Fluids.FLOWING_WATER) || isPuddleBlock(ns)) {
                return false;
            }
            Block nb = ns.getBlock();
            if (nb != selfBlock && ns.is(WETTABLE_TAG) && !isUnaffectedWettableBlock(nb)) {
                return false;
            }
        }
        OptiCoreMetrics.WETSAND_FAST_CHECKS.increment();
        return true;
    }
}
