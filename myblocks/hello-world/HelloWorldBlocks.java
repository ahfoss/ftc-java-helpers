// Every OnBot Java file starts with a "package" line. It tells Java which
// folder (group) this class belongs to. OnBot Java expects all team code to
// be in org.firstinspires.ftc.teamcode, so always leave this line as-is.
package org.firstinspires.ftc.teamcode;

// "import" lines let us use classes that live in other packages, a bit like
// opening a toolbox category in Blocks so its blocks become available.

// RobotLog writes messages to the robot's log file (called "logcat").
import com.qualcomm.robotcore.util.RobotLog;

// BlocksOpModeCompanion is the class that connects Java to Blocks (see below).
import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;

// ExportToBlocks is the "annotation" that turns a Java method into a block.
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;

/**
 * HelloWorldBlocks: the smallest possible custom block ("myBlock").
 *
 * <p>What it does: adds one block that shows "Hello world" on the
 * Driver Station screen.
 *
 * <p>Where to find it: after you build this file in OnBot Java and refresh the
 * Blocks editor, scroll to the bottom of the toolbox and open
 * Java Classes, then HelloWorldBlocks (on older robot software the category is
 * called My Blocks). The block is named "call HelloWorldBlocks.helloWorld".
 *
 * <p>Why "extends BlocksOpModeCompanion": "extends" means this class inherits
 * everything BlocksOpModeCompanion already has. That includes ready-to-use
 * variables for whichever Blocks OpMode is currently running:
 * <ul>
 *   <li>{@code telemetry}: text shown on the Driver Station</li>
 *   <li>{@code hardwareMap}: motors, servos, and sensors on the robot</li>
 *   <li>{@code gamepad1}, {@code gamepad2}: the driver controllers</li>
 *   <li>{@code opMode}, {@code linearOpMode}: the OpMode itself</li>
 * </ul>
 * So our block can use {@code telemetry} without setting anything up.
 */
public class HelloWorldBlocks extends BlocksOpModeCompanion {

    /**
     * Shows "Hello world" on the Driver Station and writes it to the robot log.
     *
     * <p>This method takes no inputs (nothing inside the parentheses), so the
     * block has no sockets to plug values into. It returns nothing ("void"),
     * so the block has no output plug and snaps into a program like a
     * statement block.
     *
     * <p>The {@code @ExportToBlocks} line above the method is what makes it
     * show up as a block:
     * <ul>
     *   <li>{@code heading}: the label shown on the block</li>
     *   <li>{@code comment}: a comment attached to the block when you drag it out</li>
     *   <li>{@code tooltip}: the hint you see when you hover the mouse over the block</li>
     * </ul>
     *
     * <p>The method must be "public" (so Blocks can see it) and "static" (so
     * Blocks can call it without creating a HelloWorldBlocks object first).
     */
    @ExportToBlocks(
        heading = "Hello World",
        comment = "Prints \"Hello world\" to telemetry.",
        tooltip = "Show Hello world on the Driver Station"
    )
    public static void helloWorld() {
        // addLine() puts a line of text into the telemetry message. Nothing
        // appears on the screen yet; we're only building the message.
        telemetry.addLine("Hello world");

        // update() sends the message to the Driver Station so it appears on
        // screen. Without this line, you would never see "Hello world".
        // Note: the next telemetry update in your program replaces this message.
        telemetry.update();

        // RobotLog.ii() writes an "info" message to the robot's log file.
        // The first value is a tag (a label for searching the log), and the
        // second is the message. Students won't see this on the Driver Station,
        // but mentors can read it with: adb logcat | grep HelloWorldBlocks
        RobotLog.ii("HelloWorldBlocks", "Hello world");
    }
}
