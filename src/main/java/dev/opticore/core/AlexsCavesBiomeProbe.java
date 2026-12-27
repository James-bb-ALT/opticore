package dev.opticore.core;

import dev.opticore.config.OptiCoreConfig;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;

/**
 * Probes a small 7-point quart-coordinate neighborhood around an entity so Alex's Caves'
 * 6x6x6 Gaussian biome sampler can be skipped when the player is nowhere near an Alex's Caves biome.
 */
public final class AlexsCavesBiomeProbe {
    public static final Vec3 DEFAULT_LIGHT_COLOR = new Vec3(1.0, 1.0, 1.0);
    private static final int PROBE_RADIUS_QUARTS = 3;

    private static WeakReference<Level> lastLevelRef = new WeakReference<>(null);
    private static int lastQx = Integer.MIN_VALUE;
    private static int lastQy = Integer.MIN_VALUE;
    private static int lastQz = Integer.MIN_VALUE;
    private static long lastTick = Long.MIN_VALUE;
    private static boolean lastOutside;

    private AlexsCavesBiomeProbe() {}

    public static boolean isOutsideAlexsCaves(Entity entity) {
        if (entity == null || !OptiCoreConfig.ENABLE_ALEXS_CAVES_BIOME_FAST_PATH.get()) {
            return false;
        }
        Level level = entity.level();
        if (level == null) {
            return false;
        }
        int qx = Mth.floor(entity.getX()) >> 2;
        int qy = Mth.floor(entity.getY()) >> 2;
        int qz = Mth.floor(entity.getZ()) >> 2;
        long tick = level.getGameTime();

        if (lastLevelRef.get() == level
                && qx == lastQx && qy == lastQy && qz == lastQz
                && tick >= lastTick && (tick - lastTick) <= 2L) {
            if (lastOutside) {
                OptiCoreMetrics.ALEXSCAVES_BIOME_FAST_SKIPS.increment();
            }
            return lastOutside;
        }

        BiomeManager bm = level.getBiomeManager();
        boolean outside = !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx, qy, qz))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx - PROBE_RADIUS_QUARTS, qy, qz))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx + PROBE_RADIUS_QUARTS, qy, qz))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx, qy - PROBE_RADIUS_QUARTS, qz))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx, qy + PROBE_RADIUS_QUARTS, qz))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx, qy, qz - PROBE_RADIUS_QUARTS))
                && !isAlexsCavesBiome(bm.getNoiseBiomeAtQuart(qx, qy, qz + PROBE_RADIUS_QUARTS));

        lastLevelRef = new WeakReference<>(level);
        lastQx = qx;
        lastQy = qy;
        lastQz = qz;
        lastTick = tick;
        lastOutside = outside;
        if (outside) {
            OptiCoreMetrics.ALEXSCAVES_BIOME_FAST_SKIPS.increment();
        }
        return outside;
    }

    static boolean isAlexsCavesBiome(Holder<Biome> holder) {
        return holder != null && holder.unwrapKey()
                .map(k -> "alexscaves".equals(k.location().getNamespace()))
                .orElse(false);
    }
}
