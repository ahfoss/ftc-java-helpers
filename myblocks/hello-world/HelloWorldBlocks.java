package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;

/**
 * Minimal custom Blocks example ("myBlock").
 *
 * After building in OnBot Java, this appears in the Blocks editor under
 * Java Classes -> My Blocks -> HelloWorldBlocks.
 */
public class HelloWorldBlocks extends BlocksOpModeCompanion {

    @ExportToBlocks(
        heading = "Hello World",
        comment = "Prints \"Hello world\" to telemetry.",
        tooltip = "Show Hello world on the Driver Station"
    )
    public static void helloWorld() {
        // Shown on the Driver Station screen.
        telemetry.addLine("Hello world");
        telemetry.update();

        // Also written to the robot log (logcat), visible via adb / Android Studio.
        RobotLog.ii("HelloWorldBlocks", "Hello world");
    }
}
