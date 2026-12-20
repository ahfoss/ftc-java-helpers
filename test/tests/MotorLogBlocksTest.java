package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;
import com.qualcomm.robotcore.util.RobotLog;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tests for myblocks/motor-log/MotorLogBlocks.java. */
public class MotorLogBlocksTest {

    static void testWritesHeaderAndOneRowPerCall() throws IOException {
        File folder = useTempFolder();
        Map<String, Object> motor = addMotor("arm");
        addVoltageSensor("hub1", 12.5);
        addVoltageSensor("hub2", 0.0); // a hub with no reading is ignored

        MotorLogBlocks.logMotor("arm", "arm_test");
        motor.put("getVelocity", 560.0);
        MotorLogBlocks.logMotor("arm", "arm_test");
        MotorLogBlocks.stopLogging();

        List<List<String>> rows = readCsv(new File(folder, "arm_test.csv"));
        Check.equal(3, rows.size(), "lines (header + 2 rows)");
        Check.equal(Arrays.asList(MotorLogBlocks.COLUMNS), rows.get(0), "header");

        Map<String, String> first = row(rows, 1);
        Check.equal("arm", first.get("motor_name"), "motor_name");
        Check.equal("280.0", first.get("velocity_ticks_per_sec"), "velocity_ticks_per_sec");
        Check.equal("600.0", first.get("velocity_rpm"), "velocity_rpm (280 ticks/s * 60 / 28 ticks/rev)");
        Check.equal("100", first.get("position_ticks"), "position_ticks");
        Check.equal("0.5", first.get("power"), "power");
        Check.equal("1.25", first.get("current_amps"), "current_amps");
        Check.equal("12.5", first.get("battery_voltage"), "battery_voltage");
        Check.equal("RUN_USING_ENCODER", first.get("run_mode"), "run_mode");
        Check.equal("REVERSE", first.get("direction"), "direction");
        Check.equal("BRAKE", first.get("zero_power_behavior"), "zero_power_behavior");
        Check.equal("10.0", first.get("velocity_p"), "velocity_p");
        Check.equal("12.0", first.get("velocity_f"), "velocity_f");
        Check.equal("28.0", first.get("ticks_per_rev"), "ticks_per_rev");
        Check.equal("Control Hub, port 0", first.get("connection_info"), "connection_info (contains a comma)");

        Map<String, String> second = row(rows, 2);
        Check.equal("1200.0", second.get("velocity_rpm"), "velocity_rpm after speeding up");
        long t1 = Long.parseLong(first.get("timestamp_ns"));
        long t2 = Long.parseLong(second.get("timestamp_ns"));
        Check.isTrue(t1 >= 0 && t2 > t1, "timestamps should increase: " + t1 + ", " + t2);
    }

    static void testSeveralMotorsCanShareAFile() throws IOException {
        File folder = useTempFolder();
        addMotor("left");
        addMotor("right");

        MotorLogBlocks.logMotor("left", "drive");
        MotorLogBlocks.logMotor("right", "drive");
        MotorLogBlocks.stopLogging();

        List<List<String>> rows = readCsv(new File(folder, "drive.csv"));
        Check.equal(3, rows.size(), "lines (header + 2 rows)");
        Check.equal("left", row(rows, 1).get("motor_name"), "first motor");
        Check.equal("right", row(rows, 2).get("motor_name"), "second motor");
    }

    static void testNewOpModeRunReplacesTheFile() throws IOException {
        File folder = useTempFolder();
        addMotor("arm");

        MotorLogBlocks.logMotor("arm", "run");
        MotorLogBlocks.logMotor("arm", "run");
        // No stopLogging() here: the student forgot it. The next run must still start fresh.
        Fakes.newOpModeRun();
        MotorLogBlocks.logMotor("arm", "run");
        MotorLogBlocks.stopLogging();

        Check.equal(2, readCsv(new File(folder, "run.csv")).size(), "lines (header + 1 row from the new run)");
    }

    static void testExperimentLoopWritesOneFilePerExperiment() throws IOException {
        File folder = useTempFolder();
        Map<String, Object> motor = addMotor("arm");

        // Like a Blocks "repeat" loop: change a setting, log a few rows, close the file.
        for (int experiment = 1; experiment <= 3; experiment++) {
            motor.put("getPower", experiment * 0.25);
            motor.put("getPIDFCoefficients", new PIDFCoefficients(experiment * 10, 0, 0, 0));
            for (int sample = 0; sample < 2; sample++) {
                MotorLogBlocks.logMotor("arm", "exp_" + experiment);
            }
            MotorLogBlocks.stopLoggingFile("exp_" + experiment);
        }

        for (int experiment = 1; experiment <= 3; experiment++) {
            List<List<String>> rows = readCsv(new File(folder, "exp_" + experiment + ".csv"));
            Check.equal(3, rows.size(), "exp_" + experiment + " lines (header + 2 rows)");
            Map<String, String> first = row(rows, 1);
            Check.equal(String.valueOf(experiment * 0.25), first.get("power"), "exp_" + experiment + " power");
            // Settings are re-read for each new file, so the new PIDF value shows up.
            Check.equal(String.valueOf(experiment * 10.0), first.get("velocity_p"), "exp_" + experiment + " velocity_p");
        }
    }

    static void testStopLoggingFileClosesOnlyThatFile() throws IOException {
        File folder = useTempFolder();
        addMotor("arm");

        MotorLogBlocks.logMotor("arm", "a");
        MotorLogBlocks.logMotor("arm", "b");
        MotorLogBlocks.stopLoggingFile("a.csv"); // same cleanup rules as logMotor, so ".csv" is fine
        MotorLogBlocks.logMotor("arm", "b");     // "b" is still open and keeps growing
        MotorLogBlocks.stopLoggingFile("never_opened"); // does nothing, no error
        MotorLogBlocks.stopLogging();

        Check.equal(2, readCsv(new File(folder, "a.csv")).size(), "a.csv lines (header + 1 row)");
        Check.equal(3, readCsv(new File(folder, "b.csv")).size(), "b.csv lines (header + 2 rows)");
    }

    static void testUnknownMotorTypeLeavesRpmBlank() throws IOException {
        File folder = useTempFolder();
        Map<String, Object> motor = addMotor("arm");
        motor.put("getMotorType", null);

        MotorLogBlocks.logMotor("arm", "no_type");
        MotorLogBlocks.stopLogging();

        Check.equal("", row(readCsv(new File(folder, "no_type.csv")), 1).get("velocity_rpm"), "velocity_rpm");
    }

    static void testWrongMotorNameStopsWithAClearError() throws IOException {
        useTempFolder();
        addMotor("arm");

        IllegalArgumentException error = Check.throwsError(IllegalArgumentException.class,
            () -> MotorLogBlocks.logMotor("Arm", "x"), "misspelled motor name");
        Check.isTrue(error.getMessage().contains("\"Arm\""), "error should name the motor: " + error.getMessage());
    }

    static void testUnwritableFolderWarnsInsteadOfCrashing() throws IOException {
        // Point the log folder at a regular file, so a folder can't be created there.
        File notAFolder = File.createTempFile("motorlog", ".txt");
        notAFolder.deleteOnExit();
        MotorLogBlocks.logFolder = notAFolder;
        addMotor("arm");

        MotorLogBlocks.logMotor("arm", "x");

        Check.isTrue(Fakes.telemetryLines.stream().anyMatch(line -> line.startsWith("MotorLog: could not write")),
            "expected a telemetry warning, got " + Fakes.telemetryLines);
        Check.isTrue(RobotLog.messages.stream().anyMatch(line -> line.startsWith("E/MotorLog")),
            "expected a RobotLog error, got " + RobotLog.messages);
    }

    static void testBatteryVoltageIsTheLowestHub() throws IOException {
        File folder = useTempFolder();
        addMotor("arm");
        addVoltageSensor("hub1", 13.0);
        // Two hubs read 12.0, so whatever order the hubs are checked in, one
        // reading is not lower than the lowest so far, and is skipped.
        addVoltageSensor("hub2", 12.0);
        addVoltageSensor("hub3", 12.0);

        MotorLogBlocks.logMotor("arm", "battery");
        MotorLogBlocks.stopLogging();

        Check.equal("12.0", row(readCsv(new File(folder, "battery.csv")), 1).get("battery_voltage"), "battery_voltage");
    }

    static void testPidfReadErrorLeavesColumnsBlank() throws IOException {
        File folder = useTempFolder();
        Map<String, Object> motor = addMotor("arm");
        // Some motor controllers can't report their tuning numbers.
        motor.put("getPIDFCoefficients", new UnsupportedOperationException("no PIDF on this controller"));

        MotorLogBlocks.logMotor("arm", "no_pidf");
        MotorLogBlocks.stopLogging();

        Map<String, String> first = row(readCsv(new File(folder, "no_pidf.csv")), 1);
        Check.equal("", first.get("velocity_p"), "velocity_p");
        Check.equal("", first.get("position_p"), "position_p");
        Check.equal("280.0", first.get("velocity_ticks_per_sec"), "the rest of the row is still written");
        Check.isTrue(RobotLog.messages.stream().anyMatch(line -> line.startsWith("W/MotorLog: Could not read PIDF")),
            "expected a RobotLog warning, got " + RobotLog.messages);
    }

    static void testWriteErrorClosesTheFileAndWarns() throws IOException {
        useTempFolder();
        addMotor("arm");
        MotorLogBlocks.logMotor("arm", "x");

        // Simulate the storage failing after the file was opened (for example,
        // it fills up): swap the file's writer for one that always fails.
        MotorLogBlocks.LogFile log = MotorLogBlocks.openFiles.get("x");
        log.writer.close();
        log.writer = new BufferedWriter(new BrokenWriter());

        MotorLogBlocks.logMotor("arm", "x"); // the write fails, then closing fails too
        Check.isTrue(RobotLog.messages.stream().anyMatch(line -> line.startsWith("E/MotorLog: Could not write")),
            "expected a write error in RobotLog, got " + RobotLog.messages);
        Check.isTrue(RobotLog.messages.stream().anyMatch(line -> line.startsWith("E/MotorLog: Could not close")),
            "expected a close error in RobotLog, got " + RobotLog.messages);
        Check.isTrue(log.writer == null, "the broken file should be closed");

        MotorLogBlocks.logMotor("arm", "x"); // the robot keeps running and shows a warning
        Check.isTrue(Fakes.telemetryLines.stream().anyMatch(line -> line.startsWith("MotorLog: could not write")),
            "expected a telemetry warning, got " + Fakes.telemetryLines);
        MotorLogBlocks.stopLogging();
    }

    static void testClosedFileIgnoresWritesAndExtraCloses() throws IOException {
        File folder = useTempFolder();
        addMotor("arm");
        MotorLogBlocks.logMotor("arm", "x");

        MotorLogBlocks.LogFile log = MotorLogBlocks.openFiles.get("x");
        log.close();
        log.close();                              // closing twice does nothing
        log.writeRow(new Object[] {"too late"});  // writing after closing does nothing
        MotorLogBlocks.stopLogging();

        Check.equal(2, readCsv(new File(folder, "x.csv")).size(), "lines (header + 1 row)");
    }

    static void testToCsv() {
        Check.equal("", MotorLogBlocks.toCsv(null), "missing value");
        Check.equal("plain", MotorLogBlocks.toCsv("plain"), "plain text is unchanged");
        Check.equal("\"a,b\"", MotorLogBlocks.toCsv("a,b"), "comma: wrapped in quotes");
        Check.equal("\"say \"\"hi\"\"\"", MotorLogBlocks.toCsv("say \"hi\""), "quote: doubled and wrapped");
        Check.equal("\"two\nlines\"", MotorLogBlocks.toCsv("two\nlines"), "new line: wrapped in quotes");
    }

    /**
     * Blocks only calls the static methods, so it never creates a
     * MotorLogBlocks object. Java still gives every class a hidden default
     * constructor; this runs it so the coverage report counts every line.
     */
    static void testDefaultConstructor() {
        Check.isTrue(new MotorLogBlocks() != null, "constructor");
    }

    static void testCleanFileName() {
        Check.equal("arm_test", MotorLogBlocks.cleanFileName("arm_test"), "plain name");
        Check.equal("arm_test", MotorLogBlocks.cleanFileName("arm_test.csv"), ".csv removed");
        Check.equal("my_arm_test_", MotorLogBlocks.cleanFileName(" my arm/test! "), "spaces and symbols replaced");
        Check.equal("motor_log", MotorLogBlocks.cleanFileName(""), "empty name");
        Check.equal("motor_log", MotorLogBlocks.cleanFileName(null), "missing name");
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Points MotorLog at a new empty temporary folder (deleted when the JVM exits). */
    private static File useTempFolder() throws IOException {
        File folder = Files.createTempDirectory("motorlog").toFile();
        folder.deleteOnExit();
        MotorLogBlocks.logFolder = folder;
        return folder;
    }

    /** Adds a fake goBILDA-like motor and returns its answers so a test can change them. */
    private static Map<String, Object> addMotor(String name) {
        MotorConfigurationType type = new MotorConfigurationType();
        type.setTicksPerRev(28);
        type.setMaxRPM(6000);
        type.setGearing(1);

        Map<String, Object> answers = new HashMap<>();
        answers.put("getVelocity", 280.0);
        answers.put("getCurrentPosition", 100);
        answers.put("getPower", 0.5);
        answers.put("getCurrent", 1.25);
        answers.put("getCurrentAlert", 7.5);
        answers.put("isMotorEnabled", true);
        answers.put("getMode", DcMotor.RunMode.RUN_USING_ENCODER);
        answers.put("getDirection", DcMotorSimple.Direction.REVERSE);
        answers.put("getZeroPowerBehavior", DcMotor.ZeroPowerBehavior.BRAKE);
        answers.put("getPIDFCoefficients", new PIDFCoefficients(10, 3, 0, 12));
        answers.put("getMotorType", type);
        answers.put("getConnectionInfo", "Control Hub, port 0");
        answers.put("getDeviceName", "Fake Motor Controller");
        Fakes.hardwareMap.add(name, Fakes.device(DcMotorEx.class, answers));
        return answers;
    }

    /** A Writer that fails every time, like storage that is full or was removed. */
    private static class BrokenWriter extends Writer {
        @Override
        public void write(char[] chars, int offset, int length) throws IOException {
            throw new IOException("pretend the storage is full");
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("pretend the storage is full");
        }

        @Override
        public void close() throws IOException {
            throw new IOException("pretend the storage is full");
        }
    }

    private static void addVoltageSensor(String name, double volts) {
        Map<String, Object> answers = new HashMap<>();
        answers.put("getVoltage", volts);
        Fakes.hardwareMap.add(name, Fakes.device(VoltageSensor.class, answers));
    }

    /** Returns one data row as a map from column name to value. */
    private static Map<String, String> row(List<List<String>> rows, int index) {
        List<String> header = rows.get(0);
        List<String> values = rows.get(index);
        Check.equal(header.size(), values.size(), "number of values in row " + index);
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            map.put(header.get(i), values.get(i));
        }
        return map;
    }

    /** Reads a CSV file, handling quoted values that contain commas or quotes. */
    private static List<List<String>> readCsv(File file) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file.toPath())) {
            List<String> values = new ArrayList<>();
            StringBuilder value = new StringBuilder();
            boolean quoted = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (quoted && c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = !quoted;
                } else if (c == ',' && !quoted) {
                    values.add(value.toString());
                    value.setLength(0);
                } else {
                    value.append(c);
                }
            }
            values.add(value.toString());
            rows.add(values);
        }
        return rows;
    }
}
