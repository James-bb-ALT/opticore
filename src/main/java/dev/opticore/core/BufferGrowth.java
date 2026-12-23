package dev.opticore.core;

/**
 * Computes geometric growth sizes for ByteBuffer allocations in BufferBuilder
 * to avoid repeated linear reallocations during large UI/entity/particle batches.
 * Ported from Polyfrost/Polydium (BufferGrowth).
 */
public final class BufferGrowth {
    private static final int MAX_GEOMETRIC_STEP = 1 << 24; // 16 MiB cap per doubling

    private BufferGrowth() {}

    public static int geometricCapacity(int currentCapacity, int requestedCapacity) {
        if (requestedCapacity <= currentCapacity) {
            return requestedCapacity;
        }
        int doubled = currentCapacity <= 0
                ? requestedCapacity
                : (currentCapacity > (Integer.MAX_VALUE >> 1) ? Integer.MAX_VALUE : currentCapacity << 1);
        int cappedGrowth = currentCapacity + Math.min(Math.max(currentCapacity, 4096), MAX_GEOMETRIC_STEP);
        int target = Math.max(requestedCapacity, Math.min(doubled, cappedGrowth));
        OptiCoreMetrics.BUFFER_GEOMETRIC_GROWTHS.increment();
        return target;
    }
}
