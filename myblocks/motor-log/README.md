# Motor Log myBlock

This adds blocks that **record what a motor is doing** into a spreadsheet file (a `.csv` file). Every time the block runs, it saves one row with:

- the time, down to the nanosecond
- how fast the motor is spinning (encoder ticks per second, and RPM)
- its position, power, and the electrical current it draws
- the robot's battery voltage
- the motor's settings: run mode, direction, brake/float, tuning (PIDF) numbers, motor model, port, and more

Afterwards you can open the file in Google Sheets or Excel and make graphs. Use it to answer questions like *"How fast does our arm really move?"* or *"Does our drive motor slow down when the battery gets low?"*

You'll do four things:

1. **Copy** the Java code onto the robot.
2. **Build** it.
3. **Use** the new blocks in the Blocks program you already have.
4. **Download** the file and look at your data.

---

## What you need

- Your robot's **Control Hub**, turned on (or a Robot Controller phone).
- A **laptop or Chromebook** with a web browser (Chrome works best).
- Your **Driver Station** (Driver Hub or phone).
- A motor with an **encoder cable plugged in**. Without one, speed and position always read 0.
- The exact **name** of the motor in your robot configuration, for example `leftDrive`. Capital letters and spaces matter.

> **Don't know your motor's name?** On the Driver Station, open the menu (⋮) → **Configure Robot** → **Edit** your configuration → pick the hub → **Motors**. The name is next to the port number.

---

## Part 1: Connect to the robot

If you've already done the [Hello World guide](../hello-world/README.md), this part is the same.

1. Turn on the robot and wait about 30 seconds.
2. On your laptop, connect to your robot's Wi-Fi network (usually your team number followed by `-RC`).
3. Open a web browser, type `192.168.43.1:8080` in the address bar, and press **Enter**.

> **Tip:** Copy the code from GitHub **before** you connect to the robot. While you're on robot Wi-Fi, your laptop has no internet.

---

## Part 2: Copy the code onto the robot

1. At the top of the page, click **OnBot Java**.
2. On the left, click the button that adds a new file (it looks like a **+**).
3. For the file name, type exactly:

   ```
   MotorLogBlocks.java
   ```

   The `M`, `L`, and `B` are capital letters.
4. Click **OK**. If you're asked to pick a template, choose **Not an OpMode** (or leave it blank).
5. In the editor, **select everything and delete it** (`Ctrl` + `A`, then `Delete`. On a Mac use `Cmd` instead of `Ctrl`).
6. Paste in all of the code from [`MotorLogBlocks.java`](MotorLogBlocks.java) (`Ctrl` + `V`).

The first line should be `// OnBot Java expects all team code to be in this package. Leave it as-is.` and the next line should be `package org.firstinspires.ftc.teamcode;`.

---

## Part 3: Build

1. Click the **Build Everything** button (the **wrench** 🔧).
2. Wait for **Build SUCCESSFUL**.

If you see errors, check that the file name is exactly `MotorLogBlocks.java` and that you pasted the code only once.

---

## Part 4: Add the blocks to your program

1. At the top of the page, click **Blocks**.
2. **Refresh the page** (`F5`, or the ↻ button). This makes the Blocks editor notice the new blocks.
3. Click your **existing** OpMode to open it.
4. In the toolbox on the left, scroll to the **bottom** and click **Java Classes** (on older robot software it's called **My Blocks**), then **MotorLogBlocks**.
5. You'll see three blocks:

   | Block | What it does |
   | --- | --- |
   | **call MotorLogBlocks.logMotor** with **Motor Name** and **File Name** | Saves one row about one motor. |
   | **call MotorLogBlocks.stopLoggingFile** with **File Name** | Finishes and closes one file. Used for [a series of experiments](#running-a-series-of-experiments). |
   | **call MotorLogBlocks.stopLogging** | Finishes and closes all the files. |

6. Drag **logMotor** **inside** your loop, so it runs over and over while your OpMode runs.
7. Click on the **Motor Name** text and type your motor's name, exactly as it is in the configuration.
8. Click on the **File Name** text and type a name for your file, like `arm_test`. Use letters, numbers, `-` and `_` only. You don't need to type `.csv`.
9. Drag **stopLogging** to the very **end** of your program, **after** the loop.

Your program will look something like this:

```
to runOpMode
  ... (your existing setup blocks) ...
  call LinearOpMode.waitForStart
  if call LinearOpMode.opModeIsActive
    repeat while call LinearOpMode.opModeIsActive
      ... (your existing driving blocks) ...
      call MotorLogBlocks.logMotor
          Motor Name  "arm"            <-- your motor's name
          File Name   "arm_test"       <-- your file name
  call MotorLogBlocks.stopLogging      <-- after the loop
```

**Want to log more than one motor?** Add another **logMotor** block in the loop with the other motor's name. You can use the **same file name** (rows are labeled with the motor name) or a **different** one (one file per motor).

10. Click **Save OpMode**.

---

## Running a series of experiments

To compare different settings, like different powers, run modes, or PIDF tuning numbers, you can run several experiments in one OpMode and save **each one in its own file**. Every experiment follows the same pattern:

1. Change the setting.
2. Run the motor for a while, calling **logMotor** with this experiment's file name.
3. Call **stopLoggingFile** with that same file name to close it.

Each file has its own clock starting at 0 and its own copy of the motor's settings, so you can compare files side by side.

Here is an example that runs the motor at 3 different powers for 2 seconds each and saves `exp_1.csv`, `exp_2.csv`, and `exp_3.csv`:

```
to runOpMode
  set myTimer to new ElapsedTime                         (Utilities → Time → ElapsedTime)
  call LinearOpMode.waitForStart
  count with i from 1 to 3 by 1                          (Loops)
    set arm.Power to (i × 0.25)                          (Actuators → DcMotor, and Math)
    call myTimer.reset
    repeat while (call LinearOpMode.opModeIsActive) and (myTimer.Seconds < 2)
      call MotorLogBlocks.logMotor
          Motor Name  "arm"
          File Name   create text with "exp_" i          (Text → create text with)
    call MotorLogBlocks.stopLoggingFile
          File Name   create text with "exp_" i          <-- the same name as above
    set arm.Power to 0
    call LinearOpMode.sleep  1000                        (let the motor stop before the next one)
  call MotorLogBlocks.stopLogging
```

Tips:

- **Give each experiment a different file name.** Building the name with **create text with** and the loop variable (`exp_1`, `exp_2`, ...) does this for you. If two experiments use the same name, the second one replaces the first.
- The **File Name** in **stopLoggingFile** must match the one in **logMotor**. The easiest way to be sure is to copy and paste the same **create text with** block (right-click → **Duplicate**).
- Closing a file that isn't open does nothing, so an extra **stopLoggingFile** is harmless.

---

## Part 5: Record some data

1. On the Driver Station, pick your OpMode, press **INIT**, then press **▶ (Start)**.
2. Drive or move the motor the way you want to test it.
3. Press **■ (Stop)**.

Your data is saved on the robot at:

```
/sdcard/FIRST/MotorLogs/arm_test.csv
```

(with your file name instead of `arm_test`).

> ⚠️ **Each run replaces the file.** If you run the OpMode again with the same file name, the old data is erased. To keep a run, change the **File Name** before running again (for example `arm_test2`), or download the file first.

---

## Part 6: Get the file onto your laptop

The Robot Controller Console can't download these files, so you'll need one of these ways. **Ask a mentor for help the first time.**

**Option A: Robot Controller phone (older robots).** Plug the phone into your computer with a USB cable, choose **File transfer** on the phone, then open the phone's `FIRST/MotorLogs` folder on your computer.

**Option B: Control Hub, using `adb`** (Android Debug Bridge, a free tool from Google's *Android SDK Platform Tools*):

1. Connect your laptop to the robot's Wi-Fi.
2. Open a terminal (Command Prompt on Windows) and run:

   ```
   adb connect 192.168.43.1:5555
   adb pull /sdcard/FIRST/MotorLogs
   ```

3. A `MotorLogs` folder with your `.csv` files appears in the folder the terminal was in.

**Option C: Android Studio.** If your team uses Android Studio, connect to the robot and use the **Device Explorer** window to browse to `/sdcard/FIRST/MotorLogs` and save the file.

---

## Part 7: Look at your data

1. Open **Google Sheets** → **File** → **Import** → **Upload**, and choose your `.csv` file. Or just double-click it to open it in **Excel**.
2. Each **row** is one moment in time. Each **column** is one kind of measurement.
3. To make a graph of speed over time: select the `timestamp_ns` column and the `velocity_rpm` column, then **Insert → Chart**.

> **Tip:** `timestamp_ns` is in **nanoseconds** (billionths of a second). To get seconds, make a new column with the formula `=A2/1000000000` and fill it down.

### What each column means

| Column | Meaning |
| --- | --- |
| `timestamp_ns` | Nanoseconds since logging started for this file |
| `wall_clock_ms` | The real date and time, as milliseconds since January 1, 1970 (useful for matching to a video) |
| `motor_name` | Which motor this row is about |
| `velocity_ticks_per_sec` | Speed, in encoder ticks per second |
| `velocity_rpm` | Speed, in revolutions per minute (blank if the motor type isn't set in the configuration) |
| `position_ticks` | Encoder position, in ticks |
| `power` | The power your program asked for, from -1.0 to 1.0 |
| `current_amps` | Electrical current the motor is drawing, in amps. High current means the motor is working hard or is stalled. |
| `over_current` | `true` if the current is above `current_alert_amps` |
| `battery_voltage` | Robot battery voltage, in volts |
| `target_position` | The target used in `RUN_TO_POSITION` mode |
| `is_busy` | `true` while the motor is still moving to its target |
| `motor_enabled` | `false` if the motor has been switched off |
| `run_mode` | The motor's mode, like `RUN_USING_ENCODER` |
| `direction` | `FORWARD` or `REVERSE` |
| `zero_power_behavior` | `BRAKE` or `FLOAT` when power is 0 |
| `current_alert_amps` | The current level that counts as "over current" |
| `velocity_p`, `velocity_i`, `velocity_d`, `velocity_f` | Tuning numbers the hub uses to hold a speed |
| `position_p` | Tuning number the hub uses to reach a position |
| `motor_type` | The motor model chosen in the configuration |
| `ticks_per_rev` | Encoder ticks in one full turn of the output shaft |
| `max_rpm` | Fastest speed of this motor model |
| `gearing` | Gear ratio of this motor model |
| `port` | Motor port number on the hub (0 to 3) |
| `connection_info` | Which hub and port the motor is plugged into |
| `manufacturer` | Who made the motor controller |
| `device_name` | Description of the motor controller |
| `firmware_version` | Version number reported by the motor controller |

The columns from `current_alert_amps` to the end are read **once per file**, the first time a motor is logged in that file, so they're the same in every row of a file. If you change PIDF numbers during an experiment, start a new file to record the new values.

---

## Troubleshooting

| Problem | What to try |
| --- | --- |
| The OpMode stops with an error like *Unable to find a hardware device with name "arm"* | The **Motor Name** doesn't match the configuration. Check spelling, capital letters, and spaces. |
| `velocity` and `position` are always 0 | The encoder cable isn't plugged in, or it's in a different port than the motor's power cable. |
| `velocity_rpm` is empty | The motor type isn't set in the robot configuration. Pick the right motor model there. |
| The Driver Station shows *MotorLog: could not write ...* | The robot couldn't create the file. Try a simpler file name, and restart the robot. |
| My program got slower | Each row reads the motor several times. Logging one or two motors is fine; for many motors, log only some of them. |
| I can't find **MotorLogBlocks** in the toolbox | Make sure the build said **SUCCESSFUL**, then refresh the Blocks page. |
| Old data disappeared | Each run replaces the file. Use a new file name for each test you want to keep. |
