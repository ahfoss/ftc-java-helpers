package android.content;

/**
 * Empty stand-in for Android's Context class.
 *
 * <p>The FTC SDK's HardwareMap constructor takes a Context. The tests pass
 * null, but the Java compiler still needs the class to exist. This stub only
 * exists for the desktop test harness and is never copied to a robot.
 */
public abstract class Context {
}
