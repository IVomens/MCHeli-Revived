package com.ivomens.mcheli.gametest.golden;

import com.ivomens.mcheli.compat.MinecraftVersion;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import java.util.Locale;

/**
 * Whether the harness checks the vehicles against the committed files or writes new ones.
 * <p>
 * {@code ./gradlew runGameTestServer} compares. {@code ./gradlew runGameTestServer -Pgolden=record}
 * runs every script twice, fails if the two runs differ, and rewrites the files whose data changed.
 * build.gradle passes the source folders, so recording writes straight into {@code src/gametest/resources}.
 * <p>
 * The files are one set for every Minecraft version. Where a version writes a value in another <em>format</em>
 * (an item stack in a save fixture is {@code Count: 17b} on 1.20.1 and {@code count: 17} on 1.21.1), that version
 * has its own copy below a folder named after it ({@code golden/mc1201/...}, {@code fixtures/nbt/mc1201/...}),
 * which {@link #golden} and {@link #fixture} read instead. Every such copy is listed with its reason in
 * docs/PORT_1_20_1.md §2.6; the trajectory goldens never have one ({@link #versionCopies}).
 */
public enum GoldenMode {
    COMPARE,
    RECORD;

    public static final GoldenMode CURRENT =
            "record".equals(System.getProperty("mcheli.golden", "compare").toLowerCase(Locale.ROOT)) ? RECORD : COMPARE;

    /** Where the trajectory files live: {@code src/gametest/resources/golden}. */
    public static Path goldenDir() {
        return sourceDir("mcheli.golden.dir", "src/gametest/resources/golden");
    }

    /** Where the save fixtures live: {@code src/gametest/resources/fixtures/nbt}. */
    public static Path fixtureDir() {
        return sourceDir("mcheli.fixtures.dir", "src/gametest/resources/fixtures/nbt");
    }

    /** The folder of the running version's own copies: {@code mc} and the version without dots ({@code mc1201}). */
    public static final String VERSION_FOLDER = "mc" + MinecraftVersion.ID.replace(".", "");

    /** The golden file at {@code relativePath} below {@link #goldenDir}, the running version's copy if it has one. */
    public static Path golden(String relativePath) {
        return versioned(goldenDir(), relativePath);
    }

    /** The save fixture at {@code relativePath} below {@link #fixtureDir}, the running version's copy if it has one. */
    public static Path fixture(String relativePath) {
        return versioned(fixtureDir(), relativePath);
    }

    /** Every version's own copy of the golden file at {@code relativePath}, whichever version is running. */
    public static List<Path> versionCopies(String relativePath) {
        try (Stream<Path> folders = Files.isDirectory(goldenDir()) ? Files.list(goldenDir()) : Stream.empty()) {
            return folders.filter(folder -> folder.getFileName().toString().matches("mc\\d+"))
                    .map(folder -> folder.resolve(relativePath)).filter(Files::isRegularFile).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Path versioned(Path dir, String relativePath) {
        Path own = dir.resolve(VERSION_FOLDER).resolve(relativePath);
        return Files.isRegularFile(own) ? own : dir.resolve(relativePath);
    }

    /** The commit the recording was made at, for the file header only; never compared. */
    public static String commit() {
        return System.getProperty("mcheli.golden.commit", "unknown");
    }

    public boolean records() {
        return this == RECORD;
    }

    private static Path sourceDir(String property, String fallback) {
        String dir = System.getProperty(property);
        // the run directory is <project>/run, so the fallback resolves from its parent
        return dir != null ? Path.of(dir) : Path.of("..").resolve(fallback).normalize();
    }
}
