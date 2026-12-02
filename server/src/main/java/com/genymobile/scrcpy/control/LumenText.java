package com.genymobile.scrcpy.control;

import com.genymobile.scrcpy.util.Ln;
import com.genymobile.scrcpy.util.Settings;
import com.genymobile.scrcpy.util.SettingsException;

import android.os.SystemClock;

/**
 * Lumen Keys integration.
 *
 * <p>Text that the computer IME (e.g. UniKey) commits arrives as INJECT_TEXT. Characters that the Android virtual key character map cannot
 * produce (Vietnamese letters such as ệ, ư, đ) are dropped by the stock server. When Lumen Keys is the current IME, every non-ASCII code
 * point is injected as a "Lumen text key" instead: a KEYCODE_UNKNOWN event whose scan code carries the code point. It goes through the same
 * injection queue as the other key events (e.g. the Backspace UniKey sends right before), so the order is kept, and Lumen Keys commits it as
 * text.
 *
 * <p>A UHID device named {@link #SESSION_NAME} also exists for the whole session, so that Lumen Keys knows the device is controlled from a
 * computer. It is not an alphabetic keyboard and never sends any report.
 */
public final class LumenText {

    /** High byte of the scan code of a Lumen text key ('L'). */
    public static final int SCAN_CODE_MARK = 0x4C000000;

    public static final int SESSION_ID = 0x10000; // outside the unsigned short range used by the client
    public static final String SESSION_NAME = "scrcpy-session";

    /** Consumer Control with a single AC Search button: an input device that is not an alphabetic keyboard. */
    public static final byte[] SESSION_REPORT_DESC = {
            0x05, 0x0C, // Usage Page (Consumer)
            0x09, 0x01, // Usage (Consumer Control)
            (byte) 0xA1, 0x01, // Collection (Application)
            0x15, 0x00, // Logical Minimum (0)
            0x25, 0x01, // Logical Maximum (1)
            0x75, 0x01, // Report Size (1)
            (byte) 0x95, 0x01, // Report Count (1)
            0x0A, 0x21, 0x02, // Usage (AC Search)
            (byte) 0x81, 0x02, // Input (Data, Variable, Absolute)
            0x75, 0x07, // Report Size (7)
            (byte) 0x95, 0x01, // Report Count (1)
            (byte) 0x81, 0x03, // Input (Constant): padding
            (byte) 0xC0, // End Collection
    };

    private static final String LUMEN_IME_PREFIX = "com.lumen.keys/";
    private static final long IME_CHECK_INTERVAL_MS = 1000;

    private static long lastCheck = Long.MIN_VALUE;
    private static boolean lumenIme;

    private LumenText() {
        // not instantiable
    }

    public static int scanCode(int codePoint) {
        return SCAN_CODE_MARK | codePoint;
    }

    /** Whether a code point must be sent as a Lumen text key rather than through the key character map. */
    public static boolean needsTextKey(int codePoint) {
        return codePoint > 0x7F && codePoint <= Character.MAX_CODE_POINT;
    }

    public static boolean isLumenIme(String defaultIme) {
        return defaultIme != null && defaultIme.startsWith(LUMEN_IME_PREFIX);
    }

    /** Whether Lumen Keys is the current IME (read again at most once per second). */
    public static synchronized boolean lumenImeActive() {
        long now = SystemClock.uptimeMillis();
        if (lastCheck == Long.MIN_VALUE || now - lastCheck >= IME_CHECK_INTERVAL_MS) {
            lastCheck = now;
            try {
                lumenIme = isLumenIme(Settings.getValue(Settings.TABLE_SECURE, "default_input_method"));
            } catch (SettingsException e) {
                Ln.w("Could not read the current IME", e);
                lumenIme = false;
            }
        }
        return lumenIme;
    }
}
