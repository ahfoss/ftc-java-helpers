package org.firstinspires.ftc.teamcode;

import java.util.Objects;

/** Tiny assertion helpers. A failed check throws, and the test runner reports it. */
public final class Check {

    private Check() {
    }

    /** Fails with {@code message} unless {@code condition} is true. */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Fails unless {@code actual} equals {@code expected}. */
    public static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Fails unless running {@code code} throws an exception of the given type. */
    public static <T extends Throwable> T throwsError(Class<T> type, Runnable code, String what) {
        try {
            code.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) {
                return type.cast(thrown);
            }
            throw new AssertionError(what + ": expected " + type.getSimpleName() + " but got " + thrown, thrown);
        }
        throw new AssertionError(what + ": expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
