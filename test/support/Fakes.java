package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pretend robot parts for running tidbits on a laptop.
 *
 * <p>Real motors, hubs and the Driver Station don't exist on a laptop, so
 * tests build fake ones here and plug them into the same variables
 * ({@code hardwareMap}, {@code telemetry}, {@code opMode}) that Blocks
 * fills in on a real robot.
 */
public final class Fakes {

    private Fakes() {
    }

    /** Text sent to telemetry with addLine / addData since the last {@link #reset()}. */
    public static final List<String> telemetryLines = new ArrayList<>();

    /** How many times telemetry.update() was called since the last {@link #reset()}. */
    public static int telemetryUpdates = 0;

    /** The fake hardware map installed by the last {@link #reset()}. */
    public static FakeHardwareMap hardwareMap;

    /**
     * Starts a fresh pretend OpMode run: new hardware map, new telemetry, new
     * OpMode, and an empty RobotLog. The test runner calls this before every test.
     */
    public static void reset() {
        telemetryLines.clear();
        telemetryUpdates = 0;
        RobotLog.clear();
        hardwareMap = new FakeHardwareMap();
        BlocksOpModeCompanion.hardwareMap = hardwareMap;
        BlocksOpModeCompanion.telemetry = fakeTelemetry();
        BlocksOpModeCompanion.opMode = new FakeOpMode();
        BlocksOpModeCompanion.linearOpMode = null;
        BlocksOpModeCompanion.gamepad1 = null;
        BlocksOpModeCompanion.gamepad2 = null;
    }

    /** Simulates pressing Stop and starting the OpMode again. */
    public static void newOpModeRun() {
        BlocksOpModeCompanion.opMode = new FakeOpMode();
    }

    /**
     * Makes a fake device that implements the given interface (for example
     * DcMotorEx or VoltageSensor).
     *
     * <p>When code calls a method on it, the answer comes from {@code answers}
     * (method name to value). Methods not listed return 0, false, or null.
     * If the answer is a RuntimeException, the method throws it instead, to
     * simulate a device that can't do something.
     * {@code answers} can be changed later to simulate the device changing.
     */
    public static <T> T device(Class<T> type, Map<String, Object> answers) {
        Object fake = Proxy.newProxyInstance(Fakes.class.getClassLoader(), new Class<?>[] {type},
            (proxy, method, args) -> {
                if (answers.containsKey(method.getName())) {
                    Object answer = answers.get(method.getName());
                    if (answer instanceof RuntimeException) {
                        throw (RuntimeException) answer;
                    }
                    return answer;
                }
                return defaultValue(method.getReturnType());
            });
        return type.cast(fake);
    }

    /** A HardwareMap whose devices are added by tests with {@code add(name, device)}. */
    public static class FakeHardwareMap extends HardwareMap {
        private final Map<String, Object> devices = new HashMap<>();

        FakeHardwareMap() {
            // The real constructor needs Android objects; null is fine because
            // the methods below replace everything the tidbits use.
            super(null, null);
        }

        public void add(String name, Object device) {
            devices.put(name, device);
        }

        @Override
        public <T> T get(Class<? extends T> type, String name) {
            T device = tryGet(type, name);
            if (device == null) {
                // Same wording as the real SDK, so tests see a realistic error.
                throw new IllegalArgumentException(String.format(
                    "Unable to find a hardware device with name \"%s\" and type %s", name, type.getSimpleName()));
            }
            return device;
        }

        @Override
        public <T> T tryGet(Class<? extends T> type, String name) {
            Object device = devices.get(name);
            return type.isInstance(device) ? type.cast(device) : null;
        }

        @Override
        public <T> List<T> getAll(Class<? extends T> type) {
            List<T> matches = new ArrayList<>();
            for (Object device : devices.values()) {
                if (type.isInstance(device)) {
                    matches.add(type.cast(device));
                }
            }
            return matches;
        }
    }

    /** An OpMode that does nothing; only used so each "run" has its own object. */
    static class FakeOpMode extends OpMode {
        @Override
        public void init() {
        }

        @Override
        public void loop() {
        }
    }

    /** A Telemetry that records addLine / addData / update calls. */
    private static Telemetry fakeTelemetry() {
        return (Telemetry) Proxy.newProxyInstance(Fakes.class.getClassLoader(), new Class<?>[] {Telemetry.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "addLine":
                        telemetryLines.add(args == null ? "" : String.valueOf(args[0]));
                        return null;
                    case "addData":
                        telemetryLines.add(args[0] + ": " + args[1]);
                        return null;
                    case "update":
                        telemetryUpdates++;
                        return true;
                    default:
                        return defaultValue(method.getReturnType());
                }
            });
    }

    /** The "empty" value for a return type: 0 for numbers, false for booleans, null otherwise. */
    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0;
        if (type == float.class) return 0.0f;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return '\0';
        return null;
    }
}
