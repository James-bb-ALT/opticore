package dev.opticore.core;

import dev.opticore.OptiCoreMod;

import java.lang.reflect.Field;

/**
 * Clears Snow! Real Magic!'s static cached snow and overlay BakedModels right after
 * ModelManager.apply() finishes swapping in the new model registry and block atlas.
 * Prevents stale UVs when RRLS or background chunk meshing fills the cache mid-reload.
 */
public final class SnowRealMagicCacheReset {
    private static volatile boolean resolved;
    private static Field cachedSnowField;
    private static Field cachedOverlayField;

    private SnowRealMagicCacheReset() {}

    private static void ensureResolved() {
        if (resolved) {
            return;
        }
        try {
            Class<?> snowClient = Class.forName(
                    "snownee.snow.client.SnowClient",
                    false,
                    SnowRealMagicCacheReset.class.getClassLoader()
            );
            cachedSnowField = findOptionalField(snowClient, "cachedSnowModel");
            cachedOverlayField = findOptionalField(snowClient, "cachedOverlayModel");
        } catch (Throwable ignored) {
            cachedSnowField = null;
            cachedOverlayField = null;
        } finally {
            resolved = true;
        }
    }

    private static Field findOptionalField(Class<?> owner, String name) {
        try {
            Field f = owner.getField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean resetCachedModels() {
        ensureResolved();
        if (resetFields(cachedSnowField, cachedOverlayField)) {
            OptiCoreMod.LOGGER.info(
                    "[OptiCore] Cleared Snow! Real Magic! cached snow/overlay models after ModelManager.apply()."
            );
            return true;
        }
        return false;
    }

    static boolean resetFields(Field snowField, Field overlayField) {
        if (snowField == null && overlayField == null) {
            return false;
        }
        boolean cleared = false;
        try {
            if (snowField != null) {
                snowField.set(null, null);
                cleared = true;
            }
            if (overlayField != null) {
                overlayField.set(null, null);
                cleared = true;
            }
        } catch (Throwable ignored) {
            return false;
        }
        if (cleared) {
            OptiCoreMetrics.SNOW_MODEL_CACHE_RESETS.increment();
        }
        return cleared;
    }
}
