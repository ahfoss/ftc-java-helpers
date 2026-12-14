import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Minimal test harness for the tidbits in this repo.
 *
 * <p>Run it from the repo root with a JDK (17 or newer):
 * <pre>    java test/RunTests.java</pre>
 *
 * <p>Steps:
 * <ol>
 *   <li>Download the real FTC SDK (RobotCore) from Maven Central once, check
 *       its SHA-256, and cache it in test/.cache.</li>
 *   <li>Compile every tidbit .java file against the real SDK. This catches
 *       syntax errors and calls to SDK methods that don't exist.</li>
 *   <li>Check each myBlocks class: @ExportToBlocks methods must be
 *       public static and have one label per parameter.</li>
 *   <li>Compile and run the tests in test/tests with fake robot parts
 *       (test/support) and desktop stand-ins for Android-only classes
 *       (test/stubs). Every tidbit class needs a matching
 *       {@code <ClassName>Test}.</li>
 * </ol>
 * Exits with status 0 if everything passes and 1 otherwise.
 */
public class RunTests {

    static final String SDK_VERSION = "12.0.0";
    static final String SDK_URL = "https://repo1.maven.org/maven2/org/firstinspires/ftc/RobotCore/"
        + SDK_VERSION + "/RobotCore-" + SDK_VERSION + ".aar";
    /** SHA-256 of RobotCore-12.0.0.aar. Update together with SDK_VERSION. */
    static final String SDK_SHA256 = "9962d23f3c17de03f93ae7509ddab7a92fdccd9acdcf9d7bf9d3de0b5f0ee3eb";

    static final String BLOCKS_COMPANION = "org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion";
    static final String EXPORT_TO_BLOCKS = "org.firstinspires.ftc.robotcore.external.ExportToBlocks";
    static final String TIDBIT_PACKAGE = "org.firstinspires.ftc.teamcode";

    static final Path ROOT = Paths.get("").toAbsolutePath();
    static final Path TEST_DIR = ROOT.resolve("test");
    static final Path CACHE = TEST_DIR.resolve(".cache");
    static final Path BUILD = TEST_DIR.resolve("build");

    static int failures = 0;

    public static void main(String[] args) throws Exception {
        if (!Files.exists(TEST_DIR.resolve("RunTests.java"))) {
            System.err.println("Run this from the repo root: java test/RunTests.java");
            System.exit(2);
        }
        deleteRecursively(BUILD);

        Path sdkJar = fetchSdk();
        Path androidOut = BUILD.resolve("android");
        Path shadowOut = BUILD.resolve("shadow");
        Path tidbitOut = BUILD.resolve("tidbits");
        Path testOut = BUILD.resolve("tests");

        // Android stand-ins that are only needed to compile (not shadowing the SDK).
        compileOrExit("Android stubs", javaFiles(TEST_DIR.resolve("stubs/android")), androidOut, List.of());

        // 1. Every tidbit, against the REAL FTC SDK.
        List<Path> tidbits = tidbitSources();
        System.out.println("Compiling " + tidbits.size() + " tidbit(s) against FTC SDK " + SDK_VERSION + "...");
        compileOrExit("tidbits", tidbits, tidbitOut, List.of(sdkJar, androidOut));

        // 2. Desktop stand-ins for SDK classes that need Android to run (e.g. RobotLog).
        compileOrExit("SDK shadows", javaFiles(TEST_DIR.resolve("stubs/com")), shadowOut, List.of());

        // 3. Test support code and tests.
        List<Path> testSources = new ArrayList<>(javaFiles(TEST_DIR.resolve("support")));
        testSources.addAll(javaFiles(TEST_DIR.resolve("tests")));
        compileOrExit("tests", testSources, testOut, List.of(shadowOut, tidbitOut, androidOut, sdkJar));

        // Shadows come first so they replace the matching SDK classes at runtime.
        try (URLClassLoader loader = new URLClassLoader(
                urls(shadowOut, tidbitOut, testOut, androidOut, sdkJar),
                ClassLoader.getPlatformClassLoader())) {
            List<String> tidbitClasses = classNames(tidbitOut).stream()
                .filter(name -> !name.contains("$"))
                .collect(Collectors.toList());
            checkBlocks(loader, tidbitClasses);
            runTests(loader, tidbitClasses, testOut);
        }

        System.out.println();
        if (failures == 0) {
            System.out.println("ALL PASSED");
        } else {
            System.out.println(failures + " FAILURE(S)");
        }
        System.exit(failures == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------
    // SDK download
    // ------------------------------------------------------------------

    /** Returns the cached RobotCore classes.jar, downloading and verifying it if needed. */
    static Path fetchSdk() throws Exception {
        Path jar = CACHE.resolve("RobotCore-" + SDK_VERSION + ".jar");
        if (Files.exists(jar)) {
            return jar;
        }
        Files.createDirectories(CACHE);
        Path aar = CACHE.resolve("RobotCore-" + SDK_VERSION + ".aar.download");
        System.out.println("Downloading " + SDK_URL);
        try (InputStream in = URI.create(SDK_URL).toURL().openStream()) {
            Files.copy(in, aar, StandardCopyOption.REPLACE_EXISTING);
        }
        String actual = HexFormat.of().formatHex(
            MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(aar)));
        if (!actual.equals(SDK_SHA256)) {
            Files.delete(aar);
            throw new IllegalStateException("SDK checksum mismatch: expected " + SDK_SHA256 + " but got " + actual);
        }
        // An .aar is a zip file; the compiled Java classes are in classes.jar inside it.
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(aar))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals("classes.jar")) {
                    Files.copy(zip, jar, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        Files.delete(aar);
        if (!Files.exists(jar)) {
            throw new IllegalStateException("classes.jar not found in " + SDK_URL);
        }
        return jar;
    }

    // ------------------------------------------------------------------
    // Compiling
    // ------------------------------------------------------------------

    /** All tidbit sources: every .java file in the repo outside test/. */
    static List<Path> tidbitSources() throws IOException {
        try (Stream<Path> files = Files.walk(ROOT)) {
            return files
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !p.startsWith(TEST_DIR))
                .filter(p -> !ROOT.relativize(p).toString().startsWith("."))
                .sorted()
                .collect(Collectors.toList());
        }
    }

    static void compileOrExit(String what, List<Path> sources, Path out, List<Path> classpath) throws IOException {
        Files.createDirectories(out);
        if (sources.isEmpty()) {
            return;
        }
        List<String> args = new ArrayList<>(List.of("-d", out.toString(), "-proc:none", "-nowarn", "-encoding", "UTF-8"));
        if (!classpath.isEmpty()) {
            args.add("-cp");
            args.add(classpath.stream().map(Path::toString).collect(Collectors.joining(java.io.File.pathSeparator)));
        }
        sources.forEach(p -> args.add(p.toString()));
        ToolProvider javac = ToolProvider.findFirst("javac").orElseThrow(() ->
            new IllegalStateException("javac not found: run this with a JDK, not just a JRE"));
        if (javac.run(System.out, System.err, args.toArray(new String[0])) != 0) {
            System.out.println("FAIL  compiling " + what);
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // Checks
    // ------------------------------------------------------------------

    /** Checks that every myBlocks class follows the rules the Blocks editor needs. */
    static void checkBlocks(ClassLoader loader, List<String> classNames) throws Exception {
        Class<?> companion = loader.loadClass(BLOCKS_COMPANION);
        @SuppressWarnings("unchecked")
        Class<? extends Annotation> export = (Class<? extends Annotation>) loader.loadClass(EXPORT_TO_BLOCKS);

        for (String name : classNames) {
            Class<?> type = loader.loadClass(name);
            String label = "blocks  " + type.getSimpleName();
            List<String> problems = new ArrayList<>();
            if (!name.startsWith(TIDBIT_PACKAGE + ".")) {
                problems.add("package must be " + TIDBIT_PACKAGE);
            }
            if (companion.isAssignableFrom(type)) {
                int exported = 0;
                for (Method method : type.getDeclaredMethods()) {
                    Annotation annotation = method.getAnnotation(export);
                    if (annotation == null) {
                        continue;
                    }
                    exported++;
                    String where = method.getName() + "(): ";
                    int mods = method.getModifiers();
                    if (!Modifier.isPublic(mods) || !Modifier.isStatic(mods)) {
                        problems.add(where + "@ExportToBlocks methods must be public static");
                    }
                    int params = method.getParameterCount();
                    for (String attribute : List.of("parameterLabels", "parameterDefaultValues")) {
                        String[] values = (String[]) export.getMethod(attribute).invoke(annotation);
                        if (values.length != 0 && values.length != params) {
                            problems.add(where + attribute + " has " + values.length
                                + " entries but the method has " + params + " parameter(s)");
                        }
                    }
                }
                if (exported == 0) {
                    problems.add("extends BlocksOpModeCompanion but has no @ExportToBlocks methods");
                }
            }
            report(label, problems.isEmpty() ? null : String.join("; ", problems));
        }
    }

    /** Runs every static test* method in every *Test class, resetting the fakes before each. */
    static void runTests(ClassLoader loader, List<String> tidbitClasses, Path testOut) throws Exception {
        List<String> testClasses = classNames(testOut).stream()
            .filter(name -> name.endsWith("Test"))
            .collect(Collectors.toList());

        for (String tidbit : tidbitClasses) {
            if (!testClasses.contains(tidbit + "Test")) {
                report("tests   " + simpleName(tidbit), "no test class " + simpleName(tidbit) + "Test in test/tests");
            }
        }

        Method reset = loader.loadClass(TIDBIT_PACKAGE + ".Fakes").getMethod("reset");
        for (String testClass : testClasses) {
            Class<?> type = loader.loadClass(testClass);
            for (Method method : type.getDeclaredMethods()) {
                int mods = method.getModifiers();
                if (!method.getName().startsWith("test") || !Modifier.isStatic(mods) || method.getParameterCount() != 0) {
                    continue;
                }
                String label = "test    " + type.getSimpleName() + "." + method.getName();
                try {
                    reset.invoke(null);
                    method.setAccessible(true);
                    method.invoke(null);
                    report(label, null);
                } catch (InvocationTargetException e) {
                    Throwable cause = e.getCause();
                    report(label, String.valueOf(cause));
                    if (!(cause instanceof AssertionError)) {
                        cause.printStackTrace(System.out);
                    }
                }
            }
        }
    }

    static void report(String label, String problem) {
        if (problem == null) {
            System.out.println("PASS  " + label);
        } else {
            failures++;
            System.out.println("FAIL  " + label + "\n        " + problem);
        }
    }

    // ------------------------------------------------------------------
    // File helpers
    // ------------------------------------------------------------------

    static List<Path> javaFiles(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(p -> p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
        }
    }

    /** Fully qualified names of the .class files under a build folder. */
    static List<String> classNames(Path dir) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            return files
                .filter(p -> p.toString().endsWith(".class"))
                .map(p -> dir.relativize(p).toString().replace(java.io.File.separatorChar, '.'))
                .map(name -> name.substring(0, name.length() - ".class".length()))
                .sorted()
                .collect(Collectors.toList());
        }
    }

    static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }

    static URL[] urls(Path... paths) throws IOException {
        URL[] urls = new URL[paths.length];
        for (int i = 0; i < paths.length; i++) {
            urls[i] = paths[i].toUri().toURL();
        }
        return urls;
    }

    static void deleteRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path p : files.sorted((a, b) -> b.compareTo(a)).collect(Collectors.toList())) {
                Files.delete(p);
            }
        }
    }
}
