# Hello World myBlock

This adds one new block to your Blocks program. When the block runs, it shows **Hello world** on the Driver Station screen.

You'll do three things:

1. **Copy** the Java code onto the robot.
2. **Build** it so the robot learns about the new block.
3. **Use** the new block in the Blocks program you already have.

It takes about 10 minutes. You don't need to know Java; you just copy and paste.

---

## What you need

- Your robot's **Control Hub**, turned on (or a Robot Controller phone).
- A **laptop or Chromebook** with a web browser (Chrome works best).
- Your **Driver Station** (Driver Hub or phone).
- The Blocks program (OpMode) you want to add the block to.

---

## Part 1: Connect to the robot

1. Turn on the robot and wait about 30 seconds for the Control Hub to start up.
2. On your laptop, open the Wi-Fi settings.
3. Find your robot's Wi-Fi network. It's usually your team number followed by `-RC`, or a name your team chose.
4. Connect to it. If it asks for a password, ask your coach or a teammate who set up the robot.
5. Open a web browser and type this into the address bar, then press **Enter**:

   ```
   192.168.43.1:8080
   ```

   This opens the **Robot Controller Console**, the same place where you write your Blocks programs.

> **Tip:** Your laptop can't use the internet while it's connected to the robot. That's normal.

---

## Part 2: Copy the code onto the robot

1. At the top of the Robot Controller Console, click **OnBot Java**.
2. On the left side, find the button that adds a new file (it looks like a **+** or a page with a **+**) and click it.
3. A box pops up asking for a file name. Type exactly:

   ```
   HelloWorldBlocks.java
   ```

   Capital letters matter! `H`, `W`, and `B` must be uppercase.
4. Leave the other options alone (or pick **Not an OpMode** / blank template if asked). Click **OK**.
5. A new file opens in the editor. It might already have some code in it. **Select all of it and delete it**. On Windows/Chromebook press `Ctrl` + `A`, then `Delete`. On a Mac press `Cmd` + `A`, then `Delete`.
6. Open [`HelloWorldBlocks.java`](HelloWorldBlocks.java) from this folder. If you're on GitHub, click the file, then click the **Copy raw file** button (two overlapping squares).
7. Click inside the empty OnBot Java editor and paste: `Ctrl` + `V`, or `Cmd` + `V` on a Mac.

The code you pasted should start with `package org.firstinspires.ftc.teamcode;`.

> **Copying from GitHub while on robot Wi-Fi:** you won't have internet. Copy the code *before* you connect to the robot (paste it into a notes app), or have a teammate send it to you ahead of time.

---

## Part 3: Build

1. Click the **Build Everything** button. It looks like a **wrench** 🔧 and is at the bottom or top of the OnBot Java editor.
2. Wait. A message box at the bottom shows the progress.
3. When it says **Build SUCCESSFUL**, you're done with this part. 🎉

**If the build has errors:**
- Check that the file name is exactly `HelloWorldBlocks.java`.
- Make sure you deleted all the old code before pasting, and that the code wasn't pasted twice.
- Check that the first line is `package org.firstinspires.ftc.teamcode;`.

---

## Part 4: Add the block to your Blocks program

1. At the top of the Robot Controller Console, click **Blocks**.
2. **Refresh the page** (press `F5`, or click the refresh ↻ button in the browser). This makes the Blocks editor notice your new block.
3. Click the name of your **existing** OpMode to open it.
4. In the list of block categories on the left (the toolbox), scroll all the way to the **bottom**.
5. Click **Java Classes**. On older robot software this category may be called **My Blocks** instead.
6. Click **HelloWorldBlocks**. You'll see a block that says:

   ```
   call HelloWorldBlocks.helloWorld
   ```

7. Drag that block into your program **above** the `call ... waitForStart` block. It should look something like this:

   ```
   to runOpMode
     ... (your existing setup blocks) ...
     call HelloWorldBlocks.helloWorld      <-- put it here
     call LinearOpMode.waitForStart
     if call LinearOpMode.opModeIsActive
       ... (your existing driving blocks) ...
   ```

   Putting it **before** `waitForStart` means the message shows up as soon as you press **INIT**.
8. Click **Save OpMode**.

---

## Part 5: Try it!

1. On the Driver Station, pick your OpMode from the list.
2. Press **INIT**.
3. Look at the bottom of the Driver Station screen. You should see:

   ```
   Hello world
   ```

You just used a block that **you** added to the robot. 🎉

---

## Troubleshooting

| Problem | What to try |
| --- | --- |
| I can't find **Java Classes** or **HelloWorldBlocks** in the toolbox | Make sure the build said **SUCCESSFUL**, then refresh the Blocks page and open your OpMode again. |
| The block has a warning or red mark | The Java code probably changed or was deleted. Go back to Part 3 and build again. |
| "Hello world" flashes and then disappears | Later in your program, other blocks also update telemetry and replace the message. That's OK; it means the block worked! Try moving the block somewhere else to see it longer. |
| I can't open `192.168.43.1:8080` | Check that your laptop is connected to the **robot's** Wi-Fi and the robot is turned on. |

---

## For the curious

- The block also writes `Hello world` to the robot's log file. Mentors with Android tools can see it by running `adb logcat | grep HelloWorldBlocks`.
- Want to change the message? In OnBot Java, change the text inside `"Hello world"`, click **Build Everything** again, and run your OpMode. You don't need to change your Blocks program.
