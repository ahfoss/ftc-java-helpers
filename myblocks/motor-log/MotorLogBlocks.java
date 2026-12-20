// OnBot Java expects all team code to be in this package. Leave it as-is.
package org.firstinspires.ftc.teamcode;

// ---- FTC SDK classes ----
// OpMode: the robot program that is currently running (your Blocks OpMode).
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
// DcMotor: the basic motor type. We use its RunMode list to ask for PIDF settings.
import com.qualcomm.robotcore.hardware.DcMotor;
// DcMotorEx: an "extended" motor with extra readings like velocity and current.
import com.qualcomm.robotcore.hardware.DcMotorEx;
// PIDFCoefficients: the four tuning numbers (P, I, D, F) a motor uses to hold a speed.
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
// VoltageSensor: reads the battery voltage from a Control Hub or Expansion Hub.
import com.qualcomm.robotcore.hardware.VoltageSensor;
// MotorConfigurationType: facts about the motor model chosen in the robot configuration.
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;
// RobotLog: writes messages to the robot's log file (logcat).
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;
// CurrentUnit: lets us choose the unit (amps or milliamps) for electrical current.
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

// ---- Standard Java classes for working with files and lists ----
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * MotorLogBlocks: records everything a motor reports into a CSV spreadsheet file.
 *
 * <p>What it does: each time the "logMotor" block runs, it adds one row to a
 * CSV file. The row holds the time, the motor's speed, position, power,
 * electrical current, the battery voltage, and the motor's settings. Put the
 * block inside your main loop to get many rows per second, then open the file
 * in Google Sheets or Excel to make graphs.
 *
 * <p>Where to find it: after you build this file in OnBot Java and refresh the
 * Blocks editor, open Java Classes (called My Blocks on older robot software)
 * at the bottom of the toolbox, then MotorLogBlocks.
 *
 * <p>Where the files go: {@code /sdcard/FIRST/MotorLogs/<file name>.csv} on the
 * Control Hub (or Robot Controller phone). Each time you run your OpMode, the
 * file is <b>replaced</b>. To keep old data, use a different file name.
 *
 * <p>The blocks:
 * <ul>
 *   <li>{@code logMotor(motorName, fileName)}: add one row for one motor.
 *       You can log several motors into the same file; the "motor_name"
 *       column tells the rows apart.</li>
 *   <li>{@code stopLoggingFile(fileName)}: finish and close one file. Use
 *       this to end one experiment before starting the next one in a new file.</li>
 *   <li>{@code stopLogging()}: finish and close all files. Optional, but
 *       good to put at the end of your program.</li>
 * </ul>
 *
 * <p>Running a series of experiments: in a loop, change a setting (power,
 * PIDF, run mode...), call logMotor with a file name for this experiment
 * (for example "exp_1", "exp_2"...) while the motor runs, then call
 * stopLoggingFile with that same name. Each file starts its own clock at 0
 * and re-reads the motor's settings, so each experiment's file is complete
 * on its own.
 */
public class MotorLogBlocks extends BlocksOpModeCompanion {

    // ------------------------------------------------------------------
    // Settings and remembered state
    //
    // "static" variables belong to the class itself, not to one object, so
    // they keep their values between block calls. That lets us open a file
    // once and keep adding rows to it on every loop.
    // ------------------------------------------------------------------

    /**
     * The folder the CSV files are saved in. /sdcard/FIRST is the standard FTC
     * folder on the Control Hub. (Not "private", so the test harness can point
     * it at a temporary folder on a laptop.)
     */
    static File logFolder = new File("/sdcard/FIRST/MotorLogs");

    /** Column names, in order. Each row must list its values in this same order. */
    static final String[] COLUMNS = {
        // --- Time ---
        "timestamp_ns",            // nanoseconds since this file was started (finest timer available)
        "wall_clock_ms",           // real-world time in milliseconds since Jan 1, 1970 (good for matching up with videos)
        // --- Which motor ---
        "motor_name",              // the name from the robot configuration
        // --- Changes every row (read from the hub each time) ---
        "velocity_ticks_per_sec",  // rotational speed in encoder ticks per second
        "velocity_rpm",            // rotational speed in revolutions per minute (blank if the motor type is unknown)
        "position_ticks",          // encoder position in ticks
        "power",                   // the power the program asked for, -1.0 to 1.0
        "current_amps",            // electrical current the motor is drawing, in amps
        "over_current",            // true if the current is above the alert level below
        "battery_voltage",         // robot battery voltage, in volts
        "target_position",         // target for RUN_TO_POSITION mode, in ticks
        "is_busy",                 // true while the motor is still moving to its target
        "motor_enabled",           // false if the motor has been switched off
        "run_mode",                // e.g. RUN_USING_ENCODER, RUN_TO_POSITION
        "direction",               // FORWARD or REVERSE
        "zero_power_behavior",     // BRAKE or FLOAT when power is 0
        // --- Settings (read once per motor per file, when the file's first row for that motor is written) ---
        "current_alert_amps",      // current level that counts as "over current"
        "velocity_p", "velocity_i", "velocity_d", "velocity_f", // speed-control tuning numbers
        "position_p",              // position-control tuning number
        "motor_type",              // motor model chosen in the configuration
        "ticks_per_rev",           // encoder ticks in one full turn of the output shaft
        "max_rpm",                 // fastest speed of this motor model
        "gearing",                 // gear ratio of this motor model
        "port",                    // motor port number on the hub (0-3)
        "connection_info",         // which hub and port the motor is plugged into
        "manufacturer",            // who made the motor controller
        "device_name",             // controller description from the SDK
        "firmware_version",        // version number reported by the controller
    };

    /**
     * All files that are open right now, looked up by their file name. (Not
     * "private", so the test harness can reach a file and simulate a broken
     * storage card.)
     */
    static final Map<String, LogFile> openFiles = new HashMap<>();

    /**
     * The OpMode that opened the files. Static variables survive after an
     * OpMode ends, so we use this to notice when a new run starts and begin
     * fresh files instead of adding to old ones.
     */
    private static OpMode ownerOpMode = null;

    // ------------------------------------------------------------------
    // Blocks
    // ------------------------------------------------------------------

    /**
     * Adds one row about one motor to a CSV file.
     *
     * <p>The first time this runs for a file name, it creates the file and
     * writes the header row (the column names). Every call after that adds one
     * row. Put this block inside your loop.
     *
     * @param motorName the motor's name in the robot configuration, for example "leftDrive".
     *                  Capital letters and spaces must match exactly.
     * @param fileName  name for the CSV file, for example "test1". Letters, numbers,
     *                  dashes (-) and underscores (_) are kept; anything else becomes "_".
     *                  ".csv" is added for you.
     */
    @ExportToBlocks(
        heading = "Motor Log",
        comment = "Adds one row about this motor to /sdcard/FIRST/MotorLogs/<file name>.csv",
        tooltip = "Record speed, position, power, current and battery voltage for one motor",
        parameterLabels = {"Motor Name", "File Name"},
        parameterDefaultValues = {"motor", "motor_log"}
    )
    public static void logMotor(String motorName, String fileName) {
        // If this is a new run of an OpMode, close files left over from the last run.
        startFreshIfNewOpMode();

        // Look up the motor in the robot configuration. If the name is wrong,
        // the SDK stops the OpMode with an error that names the missing motor.
        // That is on purpose: it is better to find a typo right away than to
        // find an empty log file after a match.
        DcMotorEx motor = hardwareMap.get(DcMotorEx.class, motorName);

        // Find the file for this name, or create it if this is the first call.
        String cleanName = cleanFileName(fileName);
        LogFile log = openFiles.get(cleanName);
        if (log == null) {
            log = LogFile.open(cleanName);
            openFiles.put(cleanName, log);
        }
        if (log.writer == null) {
            // The file could not be created (see LogFile.open). Keep the robot
            // running, but show a warning the next time telemetry updates.
            telemetry.addLine("MotorLog: could not write " + log.file.getPath());
            return;
        }

        // Read the slow-changing settings once per motor for this file, then
        // reuse them. Each file keeps its own copy, so a new experiment file
        // picks up any settings you changed since the last one.
        MotorSettings settings = log.motorSettings.get(motorName);
        if (settings == null) {
            settings = MotorSettings.read(motor);
            log.motorSettings.put(motorName, settings);
        }

        // Build the row and save it.
        log.writeRow(buildRow(motor, motorName, settings, log.startNanos));
    }

    /**
     * Finishes and closes one MotorLog file.
     *
     * <p>Use this at the end of each experiment. After it runs, the next
     * logMotor call starts a new file. If that call uses the <b>same</b> file
     * name, the file is replaced, so give each experiment its own name.
     * Closing a file that isn't open does nothing.
     *
     * @param fileName the same file name you gave logMotor, for example "exp_1".
     */
    @ExportToBlocks(
        heading = "Motor Log",
        comment = "Closes one MotorLog file. Use the same file name you gave logMotor.",
        tooltip = "Finish and close one MotorLog CSV file, ending this experiment",
        parameterLabels = {"File Name"},
        parameterDefaultValues = {"motor_log"}
    )
    public static void stopLoggingFile(String fileName) {
        // remove() takes the file out of the list of open files and gives it
        // back to us (or gives null if no file with that name was open).
        LogFile log = openFiles.remove(cleanFileName(fileName));
        if (log != null) {
            log.close();
        }
    }

    /**
     * Finishes and closes every MotorLog file.
     *
     * <p>Rows are already saved as they are written, so your data is safe even
     * without this block. Using it at the end of your program is still tidy.
     */
    @ExportToBlocks(
        heading = "Motor Log",
        comment = "Closes all MotorLog files. Put this at the end of your program.",
        tooltip = "Finish and close all MotorLog CSV files"
    )
    public static void stopLogging() {
        for (LogFile log : openFiles.values()) {
            log.close();
        }
        openFiles.clear();
    }

    // ------------------------------------------------------------------
    // Helpers (not blocks: they are "private" or have no @ExportToBlocks)
    // ------------------------------------------------------------------

    /** Closes old files if a different OpMode is running than the one that opened them. */
    private static void startFreshIfNewOpMode() {
        if (opMode != ownerOpMode) {
            stopLogging();
            ownerOpMode = opMode;
        }
    }

    /**
     * Collects all the values for one row, in the same order as {@link #COLUMNS}.
     *
     * <p>Each "motor.getSomething()" call that reads the hardware asks the hub
     * for fresh data, which takes about a millisecond. That's why the settings
     * that rarely change are read once and kept in {@code settings}.
     */
    private static Object[] buildRow(DcMotorEx motor, String motorName,
                                     MotorSettings settings, long startNanos) {
        // System.nanoTime() is Java's most precise timer. Its value only means
        // something compared to another nanoTime, so we subtract the start time.
        long timestampNs = System.nanoTime() - startNanos;

        double ticksPerSecond = motor.getVelocity();
        // RPM = ticks per second x 60 seconds per minute / ticks per revolution.
        // If the motor type is unknown, ticks per revolution is 0 and we can't
        // divide by it, so we leave the RPM column empty.
        Object rpm = settings.ticksPerRev > 0 ? ticksPerSecond * 60.0 / settings.ticksPerRev : "";

        return new Object[] {
            timestampNs,
            System.currentTimeMillis(),
            motorName,
            ticksPerSecond,
            rpm,
            motor.getCurrentPosition(),
            motor.getPower(),
            motor.getCurrent(CurrentUnit.AMPS),
            motor.isOverCurrent(),
            readBatteryVoltage(),
            motor.getTargetPosition(),
            motor.isBusy(),
            motor.isMotorEnabled(),
            motor.getMode(),
            motor.getDirection(),
            motor.getZeroPowerBehavior(),
            settings.currentAlertAmps,
            settings.velocityP, settings.velocityI, settings.velocityD, settings.velocityF,
            settings.positionP,
            settings.motorType,
            settings.ticksPerRev,
            settings.maxRpm,
            settings.gearing,
            settings.port,
            settings.connectionInfo,
            settings.manufacturer,
            settings.deviceName,
            settings.firmwareVersion,
        };
    }

    /**
     * Reads the battery voltage. A robot can have more than one hub, and each
     * hub has its own voltage sensor. We use the lowest real reading, which is
     * the most cautious choice. Returns "" if no hub reports a voltage.
     */
    private static Object readBatteryVoltage() {
        double lowest = Double.POSITIVE_INFINITY;
        for (VoltageSensor sensor : hardwareMap.getAll(VoltageSensor.class)) {
            double volts = sensor.getVoltage();
            if (volts > 0 && volts < lowest) {
                lowest = volts;
            }
        }
        return lowest == Double.POSITIVE_INFINITY ? "" : lowest;
    }

    /**
     * Makes a file name safe to use: keeps letters, numbers, "-" and "_",
     * replaces anything else with "_", and removes a ".csv" ending (we add it back later).
     */
    static String cleanFileName(String fileName) {
        String name = (fileName == null) ? "" : fileName.trim();
        if (name.toLowerCase().endsWith(".csv")) {
            name = name.substring(0, name.length() - 4);
        }
        name = name.replaceAll("[^A-Za-z0-9_-]", "_");
        return name.isEmpty() ? "motor_log" : name;
    }

    /**
     * Turns one value into CSV text. Text that contains a comma, quote, or new
     * line is wrapped in quotes so spreadsheets don't split it into extra columns.
     */
    static String toCsv(Object value) {
        String text = (value == null) ? "" : String.valueOf(value);
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            text = "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    // ------------------------------------------------------------------
    // Small helper classes
    // ------------------------------------------------------------------

    /**
     * One open CSV file, plus the time it was started and the settings of the
     * motors in it. (Not "private", so the test harness can test it directly.)
     */
    static class LogFile {
        final File file;
        /** Null if the file could not be opened. */
        BufferedWriter writer;
        final long startNanos = System.nanoTime();
        /** Settings for each motor logged in this file, looked up by motor name. */
        final Map<String, MotorSettings> motorSettings = new HashMap<>();

        private LogFile(File file) {
            this.file = file;
        }

        /** Creates (or replaces) the file and writes the header row. */
        static LogFile open(String cleanName) {
            LogFile log = new LogFile(new File(logFolder, cleanName + ".csv"));
            try {
                // mkdirs() creates the MotorLogs folder if it doesn't exist yet.
                logFolder.mkdirs();
                // "false" means replace the file instead of adding to the end of it.
                log.writer = new BufferedWriter(new FileWriter(log.file, false));
                log.writeRow(COLUMNS);
            } catch (IOException e) {
                RobotLog.ee("MotorLog", e, "Could not open " + log.file.getPath());
                log.writer = null;
            }
            return log;
        }

        /** Writes one line of comma-separated values and saves it to storage right away. */
        void writeRow(Object[] values) {
            if (writer == null) {
                return;
            }
            try {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < values.length; i++) {
                    if (i > 0) {
                        line.append(',');
                    }
                    line.append(toCsv(values[i]));
                }
                writer.write(line.toString());
                writer.newLine();
                // flush() pushes the row out of memory onto storage, so the data
                // is saved even if the OpMode stops suddenly.
                writer.flush();
            } catch (IOException e) {
                RobotLog.ee("MotorLog", e, "Could not write to " + file.getPath());
                close();
            }
        }

        /** Closes the file. Safe to call more than once. */
        void close() {
            if (writer == null) {
                return;
            }
            try {
                writer.close();
            } catch (IOException e) {
                RobotLog.ee("MotorLog", e, "Could not close " + file.getPath());
            }
            writer = null;
        }
    }

    /** Motor settings that rarely change, read once per motor to keep the loop fast. */
    private static class MotorSettings {
        Object currentAlertAmps = "";
        Object velocityP = "", velocityI = "", velocityD = "", velocityF = "";
        Object positionP = "";
        String motorType = "";
        double ticksPerRev = 0;
        Object maxRpm = "", gearing = "";
        int port;
        String connectionInfo, manufacturer, deviceName;
        int firmwareVersion;

        static MotorSettings read(DcMotorEx motor) {
            MotorSettings s = new MotorSettings();
            s.port = motor.getPortNumber();
            s.connectionInfo = motor.getConnectionInfo();
            s.manufacturer = String.valueOf(motor.getManufacturer());
            s.deviceName = motor.getDeviceName();
            s.firmwareVersion = motor.getVersion();
            s.currentAlertAmps = motor.getCurrentAlert(CurrentUnit.AMPS);

            // The motor type comes from the robot configuration (for example
            // "GoBILDA 5202/3/4 series"). It can be missing for unusual setups.
            MotorConfigurationType type = motor.getMotorType();
            if (type != null) {
                s.motorType = type.getName();
                s.ticksPerRev = type.getTicksPerRev();
                s.maxRpm = type.getMaxRPM();
                s.gearing = type.getGearing();
            }

            // Not every motor controller can report its tuning numbers. "try"
            // lets us skip them (leaving the columns blank) instead of crashing.
            try {
                PIDFCoefficients velocity = motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
                s.velocityP = velocity.p;
                s.velocityI = velocity.i;
                s.velocityD = velocity.d;
                s.velocityF = velocity.f;
                PIDFCoefficients position = motor.getPIDFCoefficients(DcMotor.RunMode.RUN_TO_POSITION);
                s.positionP = position.p;
            } catch (RuntimeException e) {
                RobotLog.ww("MotorLog", "Could not read PIDF coefficients: " + e);
            }
            return s;
        }
    }
}
