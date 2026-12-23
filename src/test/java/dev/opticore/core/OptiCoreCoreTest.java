package dev.opticore.core;

import dev.opticore.platform.WindowsMmcssBoost;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OptiCoreCoreTest {
    @Test
    void stringInternPoolDeduplicatesStrings() {
        String a = new String("minecraft");
        String b = new String("minecraft");
        assertNotSame(a, b);
        String internedA = StringInternPool.intern(a);
        String internedB = StringInternPool.intern(b);
        assertSame(internedA, internedB);
        assertTrue(OptiCoreMetrics.INTERN_HITS.sum() >= 1);
    }

    @Test
    void stringInternPoolSkipsNullEmptyAndLongStrings() {
        assertNull(StringInternPool.intern(null));
        assertEquals("", StringInternPool.intern(""));
        String longStr = "a".repeat(200);
        assertSame(longStr, StringInternPool.intern(longStr));
    }

    @Test
    void bufferGrowthScalesGeometrically() {
        int grown = BufferGrowth.geometricCapacity(65536, 65540);
        assertEquals(131072, grown);
        assertEquals(4096, BufferGrowth.geometricCapacity(8192, 4096));
    }

    @Test
    void blockEntityLightCacheInvalidatesSectionNeighborhood() {
        BlockEntityLightCache.clear();
        int initialGen = BlockEntityLightCache.generation(16, 64, 16);
        BlockEntityLightCache.invalidateAround(1, 4, 1);
        int updatedGen = BlockEntityLightCache.generation(16, 64, 16);
        assertTrue(updatedGen > initialGen);

        int farGen = BlockEntityLightCache.generation(160, 64, 160);
        assertEquals(initialGen, farGen);
    }

    @Test
    void debugTextCacheRespectsInterval() {
        DebugTextCache.clear();
        DebugTextCache.putGameInfo(1000L, List.of("FPS: 120"));
        assertEquals(List.of("FPS: 120"), DebugTextCache.getGameInfoIfFresh(1100L, 250));
        assertNull(DebugTextCache.getGameInfoIfFresh(1300L, 250));
    }

    @Test
    void windowsMmcssBoostRegistersAndRevertsSafely() {
        if (WindowsMmcssBoost.isWindows()) {
            assertDoesNotThrow(() -> {
                WindowsMmcssBoost.registerCurrentThread("JUnit thread");
                WindowsMmcssBoost.revertCurrentThread();
            });
        }
    }

    @Test
    void alexsCavesBiomeProbeConstantsAndNullSafety() {
        assertEquals(1.0, AlexsCavesBiomeProbe.DEFAULT_LIGHT_COLOR.x);
        assertEquals(1.0, AlexsCavesBiomeProbe.DEFAULT_LIGHT_COLOR.y);
        assertEquals(1.0, AlexsCavesBiomeProbe.DEFAULT_LIGHT_COLOR.z);
        assertFalse(AlexsCavesBiomeProbe.isAlexsCavesBiome(null));
        assertFalse(AlexsCavesBiomeProbe.isOutsideAlexsCaves(null));
    }

    @Test
    void faunaUnloadedSkipsMetricIncrementsAndFormats() {
        long before = OptiCoreMetrics.FAUNA_UNLOADED_SKIPS.sum();
        OptiCoreMetrics.FAUNA_UNLOADED_SKIPS.increment();
        long after = OptiCoreMetrics.FAUNA_UNLOADED_SKIPS.sum();
        assertEquals(before + 1, after);
        assertTrue(OptiCoreMetrics.formatSummary().contains("FaunaUnloadedSkips=" + after));
    }

    static class DummySnowClient {
        public static Object cachedSnowModel = new Object();
        public static Object cachedOverlayModel = new Object();
    }

    @Test
    void snowRealMagicCacheResetClearsStaticFieldsAndHandlesAbsence() throws Exception {
        assertFalse(SnowRealMagicCacheReset.resetCachedModels());

        DummySnowClient.cachedSnowModel = new Object();
        DummySnowClient.cachedOverlayModel = new Object();
        long before = OptiCoreMetrics.SNOW_MODEL_CACHE_RESETS.sum();

        boolean cleared = SnowRealMagicCacheReset.resetFields(
                DummySnowClient.class.getField("cachedSnowModel"),
                DummySnowClient.class.getField("cachedOverlayModel")
        );

        assertTrue(cleared);
        assertNull(DummySnowClient.cachedSnowModel);
        assertNull(DummySnowClient.cachedOverlayModel);
        long after = OptiCoreMetrics.SNOW_MODEL_CACHE_RESETS.sum();
        assertEquals(before + 1, after);
        assertTrue(OptiCoreMetrics.formatSummary().contains("SnowCacheResets=" + after));
    }

    @Test
    void faunaSamplerFastHitsMetricIncrementsAndFormats() {
        long before = OptiCoreMetrics.FAUNA_SAMPLER_FAST_HITS.sum();
        OptiCoreMetrics.FAUNA_SAMPLER_FAST_HITS.increment();
        long after = OptiCoreMetrics.FAUNA_SAMPLER_FAST_HITS.sum();
        assertEquals(before + 1, after);
        assertTrue(OptiCoreMetrics.formatSummary().contains("FaunaSamplerFast=" + after));
    }

    @Test
    void mergedHelperMetricsIncrementAndFormat() {
        int wrappedBefore = OptiCoreMetrics.BIOME_SYNC_LISTS_WRAPPED.get();
        long beesBefore = OptiCoreMetrics.BEES_CAPPED.sum();
        long culledBefore = OptiCoreMetrics.CAVE_MONSTERS_CULLED.sum();
        long deniedBefore = OptiCoreMetrics.CAVE_SPAWNS_DENIED.sum();
        long ambientBefore = OptiCoreMetrics.AMBIENT_ENGINE_THROTTLED.sum();

        OptiCoreMetrics.BIOME_SYNC_LISTS_WRAPPED.incrementAndGet();
        OptiCoreMetrics.BEES_CAPPED.increment();
        OptiCoreMetrics.CAVE_MONSTERS_CULLED.increment();
        OptiCoreMetrics.CAVE_SPAWNS_DENIED.increment();
        OptiCoreMetrics.AMBIENT_ENGINE_THROTTLED.increment();

        String summary = OptiCoreMetrics.formatSummary();
        assertTrue(summary.contains("BiomeSyncWrapped=" + (wrappedBefore + 1)));
        assertTrue(summary.contains("BeesCapped=" + (beesBefore + 1)));
        assertTrue(summary.contains("CaveCulled=" + (culledBefore + 1)));
        assertTrue(summary.contains("CaveDenied=" + (deniedBefore + 1)));
        assertTrue(summary.contains("AmbientThrottled=" + (ambientBefore + 1)));
    }
}
