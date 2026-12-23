package dev.opticore.core;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Render-thread direct-mapped cache for EntityRenderDispatcher.renderBlockShadow.
 * Keyed by packed BlockPos and invalidated via BlockEntityLightCache section generations.
 * Ported from Polyfrost/Polydium (EntityShadowBlockCache).
 */
public final class EntityShadowBlockCache {
    public static final Entry NO_SHADOW = new Entry(null, 0.0F, 0L, 0);

    public record Entry(AABB bounds, float brightness, long posKey, int generation) {
        public boolean hasShadow() {
            return bounds != null;
        }
    }

    private static final int SIZE = 2048;
    private static final int MASK = SIZE - 1;
    private static final Entry[] TABLE = new Entry[SIZE];
    private static LevelReader lastLevel;

    private EntityShadowBlockCache() {}

    public static Entry getOrCompute(ChunkAccess chunk, LevelReader level, BlockPos pos) {
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }
        long posKey = pos.asLong();
        int gen = BlockEntityLightCache.generation(pos.getX(), pos.getY(), pos.getZ());
        int slot = mix(posKey) & MASK;
        Entry cached = TABLE[slot];
        if (cached != null && cached.posKey() == posKey && cached.generation() == gen) {
            OptiCoreMetrics.SHADOW_CACHE_HITS.increment();
            return cached;
        }

        OptiCoreMetrics.SHADOW_CACHE_MISSES.increment();
        BlockPos below = pos.below();
        BlockState state = chunk.getBlockState(below);
        if (state.getRenderShape() == RenderShape.INVISIBLE) {
            Entry miss = new Entry(null, 0.0F, posKey, gen);
            TABLE[slot] = miss;
            return miss;
        }
        int rawLight = level.getMaxLocalRawBrightness(pos);
        if (rawLight <= 3 || !state.isCollisionShapeFullBlock(chunk, below)) {
            Entry miss = new Entry(null, 0.0F, posKey, gen);
            TABLE[slot] = miss;
            return miss;
        }
        VoxelShape shape = state.getShape(chunk, below);
        if (shape.isEmpty()) {
            Entry miss = new Entry(null, 0.0F, posKey, gen);
            TABLE[slot] = miss;
            return miss;
        }
        float brightness = LightTexture.getBrightness(level.dimensionType(), rawLight);
        Entry entry = new Entry(shape.bounds(), brightness, posKey, gen);
        TABLE[slot] = entry;
        return entry;
    }

    public static void clear() {
        for (int i = 0; i < SIZE; i++) {
            TABLE[i] = null;
        }
    }

    private static int mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return (int) (z ^ (z >>> 31));
    }
}
