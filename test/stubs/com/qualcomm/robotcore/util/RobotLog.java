package com.qualcomm.robotcore.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Desktop stand-in for the FTC SDK's RobotLog, used only by the test harness.
 *
 * <p>The real RobotLog writes to Android's log system, which doesn't exist on
 * a laptop. The harness puts this class ahead of the real SDK on the runtime
 * classpath, so tidbit code that calls RobotLog still runs. Tidbits are
 * compiled against the real RobotLog first, so a call that doesn't exist in
 * the SDK is still caught.
 *
 * <p>Every message is saved in {@link #messages} so tests can check it.
 * The method list mirrors the real SDK (FTC SDK 12.0.0).
 */
public final class RobotLog {

    /** Every message logged since the last {@link #clear()}, like "I/Tag: text". */
    public static final List<String> messages = new ArrayList<>();

    private RobotLog() {
    }

    public static void clear() {
        messages.clear();
    }

    private static void log(String level, String tag, Throwable error, String format, Object... args) {
        String text = (args == null || args.length == 0) ? format : String.format(format, args);
        if (error != null) {
            text += " (" + error + ")";
        }
        messages.add(level + "/" + tag + ": " + text);
    }

    public static void ii(String tag, String format, Object... args) { log("I", tag, null, format, args); }
    public static void ii(String tag, String message) { log("I", tag, null, message); }
    public static void ii(String tag, Throwable e, String format, Object... args) { log("I", tag, e, format, args); }
    public static void ii(String tag, Throwable e, String message) { log("I", tag, e, message); }

    public static void ww(String tag, String format, Object... args) { log("W", tag, null, format, args); }
    public static void ww(String tag, String message) { log("W", tag, null, message); }
    public static void ww(String tag, Throwable e, String format, Object... args) { log("W", tag, e, format, args); }
    public static void ww(String tag, Throwable e, String message) { log("W", tag, e, message); }

    public static void ee(String tag, String format, Object... args) { log("E", tag, null, format, args); }
    public static void ee(String tag, String message) { log("E", tag, null, message); }
    public static void ee(String tag, Throwable e, String format, Object... args) { log("E", tag, e, format, args); }
    public static void ee(String tag, Throwable e, String message) { log("E", tag, e, message); }
}
