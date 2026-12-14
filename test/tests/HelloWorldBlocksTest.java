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
}
