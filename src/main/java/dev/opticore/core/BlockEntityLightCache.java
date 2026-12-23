package dev.opticore.core;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Section-generation lightmap cache for BlockEntity rendering.
 * Ported from Polyfrost/Polydium (BlockEntityLight).
 */
public final class BlockEntityLightCache {
    public interface Access {
        int opticore$cachedLight(int generation, BlockState state);

        void opticore$cacheLight(int generation, BlockState state, int light);
    }

    private static final int LIMIT = 1 << 18;
    private static final Long2IntOpenHashMap GENERATIONS = new Long2IntOpenHashMap();
    private static int counter = 1;
    private static int floor = 1;

    private BlockEntityLightCache() {}

    public static synchronized int generation(int blockX, int blockY, int blockZ) {
        return Math.max(GENERATIONS.get(SectionPos.asLong(blockX >> 4, blockY >> 4, blockZ >> 4)), floor);
    }

    public static synchronized int currentFloor() {
        return floor;
    }

    public static void invalidateAround(int sectionX, int sectionY, int sectionZ) {
        invalidate(sectionX - 1, sectionY - 1, sectionZ - 1, sectionX + 1, sectionY + 1, sectionZ + 1);
    }

    public static synchronized void invalidate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (GENERATIONS.size() > LIMIT) {
            clear();
            return;
        }
        int generation = ++counter;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    GENERATIONS.put(SectionPos.asLong(x, y, z), generation);
                }
            }
        }
    }

    public static synchronized void forgetChunk(int chunkX, int chunkZ) {
        for (int y = -32; y < 32; y++) {
            GENERATIONS.remove(SectionPos.asLong(chunkX, y, chunkZ));
        }
    }

    public static synchronized void clear() {
        GENERATIONS.clear();
        GENERATIONS.trim();
        floor = ++counter;
    }
}
