package dev.opticore.platform;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.WinDef.DWORDByReference;
import com.sun.jna.platform.win32.WinNT.HANDLE;

/**
 * JNA binding to Windows Multimedia Class Scheduler Service (Avrt.dll).
 * Ported from arcaneconstructs/MinecraftMMCSS (MIT).
 */
public interface Avrt extends Library {
    Avrt INSTANCE = Native.load("Avrt", Avrt.class);

    HANDLE AvSetMmThreadCharacteristicsW(WString taskName, DWORDByReference taskIndex);

    boolean AvRevertMmThreadCharacteristics(HANDLE avrtHandle);
}
