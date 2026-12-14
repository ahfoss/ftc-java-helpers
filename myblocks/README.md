# myBlocks: custom FTC Blocks written in Java

A myBlock is a Java method that appears as a block in the FTC Blocks editor. Use them to give Blocks programmers features that are awkward or impossible to build from the standard blocks.

## How it works

- Write a class that extends `BlocksOpModeCompanion`.
- Add `public static` methods annotated with `@ExportToBlocks`.
- Build in OnBot Java and refresh the Blocks editor. The methods then appear at the bottom of the toolbox under **Java Classes → *ClassName*** (on older robot software the category is called **My Blocks**).

New to this? Start with the step-by-step guide in [hello-world](hello-world/).
- Inside these methods you can use the inherited static fields `telemetry`, `hardwareMap`, `gamepad1`, `gamepad2`, `opMode` and `linearOpMode`.

Official docs: [Custom FTC Blocks (myBlocks)](https://ftc-docs.firstinspires.org/en/latest/programming_resources/blocks/Custom-FTC-Blocks-%28myBlocks%29.html)

## Conventions in this repo

- One folder per tidbit, each with a self-contained `.java` file and a short `README.md`.
- Every file uses `package org.firstinspires.ftc.teamcode;`, so it can be uploaded to OnBot Java unchanged.
- Class names end in `Blocks` (for example `HelloWorldBlocks`) and must be unique across the repo, because they all share one package on the robot.
- Each `@ExportToBlocks` sets `heading`, `comment`, `tooltip` and, where needed, `parameterLabels`.

## Index

| Folder | What it does |
| --- | --- |
| [hello-world](hello-world/) | One block that prints "Hello world" to telemetry |
| [motor-log](motor-log/) | Records a motor's speed, position, current, battery voltage and settings to a CSV file |
