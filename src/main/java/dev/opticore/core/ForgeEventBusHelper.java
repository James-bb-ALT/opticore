package dev.opticore.core;

import java.lang.reflect.Field;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventListenerHelper;
import net.minecraftforge.eventbus.ListenerList;

/**
 * Lock-free Forge EventBus listener presence probe.
 * Always fails safe to {@code true} (dispatch normally) if EventBus internals differ.
 */
public final class ForgeEventBusHelper {
    private static final int BUS_ID = resolveBusId();

    private ForgeEventBusHelper() {}

    private static int resolveBusId() {
        try {
            Object bus = MinecraftForge.EVENT_BUS;
            Field f = bus.getClass().getDeclaredField("busID");
            f.setAccessible(true);
            return f.getInt(bus);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static boolean hasListeners(Class<? extends Event> eventClass) {
        if (BUS_ID < 0) return true;
        try {
            ListenerList list = EventListenerHelper.getListenerList(eventClass);
            return list == null || list.getListeners(BUS_ID).length > 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean isAvailable() {
        return BUS_ID >= 0;
    }
}
