# ftc-java-helpers
A miscellany of code tidbits for various OnBot Java investigations and functionality.

## Layout

```
myblocks/     Custom Blocks (@ExportToBlocks) for the FTC Blocks editor
opmodes/      Standalone OpModes            (planned)
utilities/    Plain Java helper classes     (planned)
```

Each tidbit lives in its own folder with a self-contained `.java` file (package `org.firstinspires.ftc.teamcode`) and a short README. To use one, upload the `.java` file through OnBot Java and click **Build Everything**.

## Index

- [myblocks/](myblocks/)
  - [hello-world](myblocks/hello-world/): a block that prints "Hello world" to telemetry
  - [motor-log](myblocks/motor-log/): blocks that record a motor's data to a CSV file
