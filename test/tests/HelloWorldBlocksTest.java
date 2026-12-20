package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.RobotLog;

/** Tests for myblocks/hello-world/HelloWorldBlocks.java. */
public class HelloWorldBlocksTest {

    static void testShowsHelloWorldOnTelemetry() {
        HelloWorldBlocks.helloWorld();

        Check.equal(1, Fakes.telemetryLines.size(), "telemetry lines");
        Check.equal("Hello world", Fakes.telemetryLines.get(0), "telemetry text");
        Check.equal(1, Fakes.telemetryUpdates, "telemetry.update() calls");
    }

    static void testWritesToRobotLog() {
        HelloWorldBlocks.helloWorld();

        Check.isTrue(RobotLog.messages.contains("I/HelloWorldBlocks: Hello world"),
            "expected a RobotLog info message, got " + RobotLog.messages);
    }

    /**
     * Blocks only calls the static methods, so it never creates a
     * HelloWorldBlocks object. Java still gives every class a hidden default
     * constructor; this runs it so the coverage report counts every line.
     */
    static void testDefaultConstructor() {
        Check.isTrue(new HelloWorldBlocks() != null, "constructor");
    }
}
