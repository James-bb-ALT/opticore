package dev.opticore.platform;

import com.sun.jna.WString;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import dev.opticore.OptiCoreMod;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registers critical Minecraft threads (client Render thread and Server thread)
 * with Windows MMCSS under the "Games" profile to reduce scheduling stutters.
 */
public final class WindowsMmcssBoost {
    private static final List<WinNT.HANDLE> ACTIVE_HANDLES = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<WinNT.HANDLE> THREAD_HANDLE = new ThreadLocal<>();

    private WindowsMmcssBoost() {}

    public static boolean isWindows() {
        String os = System.getProperty("os.name", "");
        return os.toLowerCase(Locale.ROOT).contains("win");
    }

    public static void registerCurrentThread(String threadLabel) {
        if (!isWindows()) {
            return;
        }
        try {
            if (!OptiCoreConfig.ENABLE_WINDOWS_MMCSS_BOOST.get()) {
                return;
            }
        } catch (IllegalStateException ignored) {
            // Config not loaded yet (e.g. unit tests)
        }
        if (THREAD_HANDLE.get() != null) {
            return;
        }
        try {
            WinNT.HANDLE handle = Avrt.INSTANCE.AvSetMmThreadCharacteristicsW(
                    new WString("Games"),
                    new WinDef.DWORDByReference(new WinDef.DWORD(0)));
            if (handle != null) {
                THREAD_HANDLE.set(handle);
                ACTIVE_HANDLES.add(handle);
                OptiCoreMetrics.MMCSS_THREADS_BOOSTED.incrementAndGet();
                OptiCoreMod.LOGGER.info("[OptiCore] Registered {} with Windows MMCSS ('Games').", threadLabel);
            } else {
                OptiCoreMod.LOGGER.debug("[OptiCore] Windows MMCSS returned null handle for {}.", threadLabel);
            }
        } catch (Throwable t) {
            OptiCoreMod.LOGGER.debug("[OptiCore] Windows MMCSS unavailable for {}: {}", threadLabel, t.toString());
        }
    }

    public static void revertCurrentThread() {
        WinNT.HANDLE handle = THREAD_HANDLE.get();
        if (handle == null) {
            return;
        }
        THREAD_HANDLE.remove();
        ACTIVE_HANDLES.remove(handle);
        try {
            Avrt.INSTANCE.AvRevertMmThreadCharacteristics(handle);
        } catch (Throwable ignored) {
        }
    }

    public static void revertAll() {
        for (WinNT.HANDLE handle : ACTIVE_HANDLES) {
            try {
                Avrt.INSTANCE.AvRevertMmThreadCharacteristics(handle);
            } catch (Throwable ignored) {
            }
        }
        ACTIVE_HANDLES.clear();
        THREAD_HANDLE.remove();
    }
}
