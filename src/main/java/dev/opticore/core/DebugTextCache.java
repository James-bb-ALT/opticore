package dev.opticore.core;

import java.util.List;

/**
 * Short-interval cache for F3 debug overlay string lists so formatting/allocation
 * is amortized over multiple frames instead of running every frame.
 * Ported from Polyfrost/Polydium (DebugTextCache).
 */
public final class DebugTextCache {
    private static List<String> cachedGameInfo;
    private static long gameInfoTimestampMs;
    private static List<String> cachedSystemInfo;
    private static long systemInfoTimestampMs;

    private DebugTextCache() {}

    public static List<String> getGameInfoIfFresh(long nowMs, int intervalMs) {
        List<String> cached = cachedGameInfo;
        if (cached != null && (nowMs - gameInfoTimestampMs) < intervalMs) {
            OptiCoreMetrics.DEBUG_TEXT_CACHE_HITS.increment();
            return cached;
        }
        return null;
    }

    public static void putGameInfo(long nowMs, List<String> lines) {
        cachedGameInfo = List.copyOf(lines);
        gameInfoTimestampMs = nowMs;
    }

    public static List<String> getSystemInfoIfFresh(long nowMs, int intervalMs) {
        List<String> cached = cachedSystemInfo;
        if (cached != null && (nowMs - systemInfoTimestampMs) < intervalMs) {
            OptiCoreMetrics.DEBUG_TEXT_CACHE_HITS.increment();
            return cached;
        }
        return null;
    }

    public static void putSystemInfo(long nowMs, List<String> lines) {
        cachedSystemInfo = List.copyOf(lines);
        systemInfoTimestampMs = nowMs;
    }

    public static void clear() {
        cachedGameInfo = null;
        cachedSystemInfo = null;
        gameInfoTimestampMs = 0L;
        systemInfoTimestampMs = 0L;
    }
}
