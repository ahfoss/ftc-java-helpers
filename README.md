# ftc-java-helpers

![Tests](https://github.com/ahfoss/ftc-java-helpers/actions/workflows/tests.yml/badge.svg)
![Test coverage](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/ahfoss/ftc-java-helpers/main/.github/badges/coverage.json)

A miscellany of code tidbits for various OnBot Java investigations and functionality.
All FTC teams are encouraged to use anything that is helpful in their builds!
All code should have a README.md that helps you learn what it is doing.
If any explanation is confusing, please file an issue describing your questions and I'll try to update the repo to answer them.

## Layout

```
myblocks/     Custom Blocks (@ExportToBlocks) for the FTC Blocks editor
opmodes/      Standalone OpModes            (planned)
utilities/    Plain Java helper classes     (planned)
test/         Desktop test harness
```

Each tidbit lives in its own folder with a self-contained `.java` file (package `org.firstinspires.ftc.teamcode`) and a short README. To use one, upload the `.java` file through OnBot Java and click **Build Everything**.

## Testing

To check that every tidbit compiles against the real FTC SDK and runs, use a JDK 17+ and run this from the repo root:

```
java test/RunTests.java
```

See [test/README.md](test/README.md) for details.

## Index

- [myblocks/](myblocks/)
  - [hello-world](myblocks/hello-world/): a block that prints "Hello world" to telemetry
  - [motor-log](myblocks/motor-log/): blocks that record a motor's data to a CSV file
