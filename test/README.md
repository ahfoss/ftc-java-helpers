# Test harness

Checks on a laptop that every tidbit in this repo is valid Java and actually runs. No robot needed.

## Run it

You need a **JDK, version 17 or newer** (a JRE alone won't work, because the harness compiles code). From the repo root:

```
java test/RunTests.java
```

The first run downloads the FTC SDK (about 2 MB) from Maven Central and caches it in `test/.cache/`. After that it works offline.

The output lists `PASS` or `FAIL` for each check and ends with `ALL PASSED` or the number of failures. The exit status is `0` if everything passed and `1` otherwise, so it can run in CI.

## What it checks

1. **Compiles against the real FTC SDK.** Every `.java` file outside `test/` is compiled against the real FTC SDK `RobotCore` library (version 12.0.0, SHA-256 verified). This catches syntax errors, typos, and calls to SDK methods that don't exist.
2. **Blocks are valid.** Every class that extends `BlocksOpModeCompanion` must have at least one `@ExportToBlocks` method. Each one must be `public static`, and `parameterLabels` / `parameterDefaultValues` must have one entry per parameter. All tidbits must be in `package org.firstinspires.ftc.teamcode`.
3. **Code runs.** Each tidbit class `Foo` must have a test class `test/tests/FooTest.java`. The runner calls every `static void test...()` method in it, with fresh fake robot parts before each one.

## How it works

The real SDK needs Android to run, which a laptop doesn't have. So:

| Folder | What's in it |
| --- | --- |
| `RunTests.java` | The runner: downloads the SDK, compiles, checks, runs the tests. |
| `support/Fakes.java` | Pretend robot parts: a hardware map, motors and sensors (`Fakes.device(...)`), and telemetry that records what was shown. It fills in `hardwareMap`, `telemetry` and `opMode`, just like Blocks does on a robot. |
| `support/Check.java` | Tiny assertion helpers (`Check.equal`, `Check.isTrue`, `Check.throwsError`). |
| `stubs/` | Desktop stand-ins for Android-only classes. `RobotLog` here replaces the SDK's at runtime and records messages in `RobotLog.messages`. Tidbits are still compiled against the **real** `RobotLog` first. |
| `tests/` | One `<ClassName>Test.java` per tidbit. |

Limits: fakes return the values a test sets, so the tests check the tidbit's own logic, not real hardware behavior. Always try a new tidbit on a real robot too.

## Adding a test for a new tidbit

1. Create `test/tests/<ClassName>Test.java` in `package org.firstinspires.ftc.teamcode`.
2. Add `static void testSomething()` methods. Each method gets a fresh fake robot.
3. Add fake devices with `Fakes.hardwareMap.add("name", Fakes.device(DcMotorEx.class, answers))`, where `answers` maps method names to return values. To make a method fail, give it an exception, for example `new UnsupportedOperationException()`, as its answer.
4. Call your block methods, then check results with `Check.*`.

See `tests/MotorLogBlocksTest.java` for a full example.
