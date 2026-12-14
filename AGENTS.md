# AGENTS.md

Orientation for AI coding agents (and humans) working in this repo.

## What this project is

A collection of small, self-contained Java snippets for **FIRST Tech Challenge (FTC)** robots. Teams install them through **OnBot Java**, the browser-based Java editor in the Robot Controller Console (`http://192.168.43.1:8080`).

**The audience is young students**, many of whom program in **Blocks** and are new to Java. Everything here should help them learn, not just work.

## Layout

```
README.md                 repo overview + index of every tidbit
AGENTS.md                 this file
myblocks/                 custom Blocks ("myBlocks") written in Java
  README.md               how myBlocks work, conventions, index
  <tidbit-name>/          one folder per tidbit
    <ClassName>.java      single self-contained source file
    README.md             step-by-step install + usage guide for students
test/                     desktop test harness (see test/README.md)
opmodes/    (planned)     standalone OpModes
utilities/  (planned)     plain Java helper classes
```

Start with `myblocks/hello-world/` as the reference example for structure, code style, and README style.

## Code conventions

- **One self-contained `.java` file per tidbit.** Students upload it as-is, so it must not depend on other files in this repo.
- **Package:** always `package org.firstinspires.ftc.teamcode;`. OnBot Java expects it.
- **Unique class names.** Every file lands in the same package on the robot, so no two tidbits may share a class name. myBlocks classes end in `Blocks`, for example `HelloWorldBlocks`.
- **myBlocks:** extend `BlocksOpModeCompanion`. Exported methods are `public static` and annotated with `@ExportToBlocks`, with `heading`, `comment`, `tooltip` and, where needed, `parameterLabels` filled in.
- **No robot build system.** There's no Gradle or Android setup. Code is checked with the desktop test harness below, but it still has to be tried on a real robot.

## Testing (required)

Run the harness from the repo root before every commit that touches Java code (needs JDK 17+):

```
java test/RunTests.java
```

It compiles every tidbit against the real FTC SDK, checks `@ExportToBlocks` rules, and runs the tests in `test/tests/`. Every tidbit class `Foo` needs a `test/tests/FooTest.java`; see `test/README.md`. Tidbits that need test access to internals use package-private members (not `private`) and say so in a comment.

## Documentation and comments (required)

All code must be **carefully documented and commented so students can learn how each part works.**

- Start each file with a class-level Javadoc that explains what the tidbit does, where it appears (for example, which Blocks toolbox category), and how to use it.
- Give every method a Javadoc that explains its purpose, parameters and return value in plain language.
- Use inline comments to explain the *why* and the FTC-specific *what*. For example, why `telemetry.update()` is needed and what `BlocksOpModeCompanion` provides. Assume the reader knows Blocks but not Java.
- Prefer clear, simple code over clever code. A few extra lines are fine if they're easier to follow.
- Every tidbit folder needs a `README.md` that a young student can follow step by step: connect to the robot, add the file in OnBot Java, build, use it in their existing program, and verify it. Include troubleshooting. Follow `myblocks/hello-world/README.md` as the model.
- When you add a tidbit, also add it to the index in its category README (for example `myblocks/README.md`) and in the root `README.md`.

## Commits (required)

All commits must be **small, modular, and easy for a human to review.**

- One logical change per commit. For example, adding a tidbit and refactoring an unrelated one go in separate commits.
- Don't mix formatting or cleanup with behavior changes.
- Write a short, descriptive subject line (imperative mood, under about 72 characters). Use the body to explain *what* changed and *why*.
- Keep each diff small enough to read in one sitting. If a change grows large, split it into a sequence of commits that each make sense on their own.
- Commit only when the user asks.
