package com.ivomens.mcheli.fabric;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Common code compiles against vanilla opened up by common's access transformer, and runs on Fabric
 * with the access widener instead. Every transformer entry needs a widener entry, or the Fabric jar
 * fails at runtime with an access error the compiler never saw.
 * <p>
 * Each Minecraft version has its own pair: the transformer of common's overlay ({@code common/src/mc1201}) or else
 * the shared one, and the widener of this module's overlay ({@code fabric/src/mc1211}). Every version's pair is
 * checked in every build, so a version that is not selected cannot drift either. The widener cannot be generated
 * from the transformer: it needs the field descriptors, which only the game's classes know, and Loom reads it before
 * it sets up the game.
 */
class AccessWidenerCoverageTest {

    @Test
    void everyVersionsWideningCoversItsTransformer() throws IOException {
        Path root = Path.of(System.getProperty("mcheli.repositoryRoot", ""));
        assertTrue(Files.isDirectory(root.resolve("versions")), "mcheli.repositoryRoot is not set; run the test through Gradle");
        List<String> versions;
        try (Stream<Path> files = Files.list(root.resolve("versions"))) {
            versions = files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".properties"))
                    .map(name -> "mc" + name.substring(0, name.length() - ".properties".length()).replace(".", ""))
                    .sorted()
                    .toList();
        }
        assertFalse(versions.isEmpty(), "no versions/ files");
        List<String> missing = new ArrayList<>();
        for (String version : versions) {
            Path transformer = root.resolve("common/src/" + version + "/resources/META-INF/accesstransformer.cfg");
            if (!Files.isRegularFile(transformer)) {
                transformer = root.resolve("common/src/main/resources/META-INF/accesstransformer.cfg");
            }
            Path widener = root.resolve("fabric/src/" + version + "/resources/mcheli.accesswidener");
            assertTrue(Files.isRegularFile(widener), "no access widener for " + version + ": " + widener);
            for (String entry : missingEntries(transformer, widener)) {
                missing.add(version + ": " + entry);
            }
        }
        assertTrue(missing.isEmpty(), "Access transformer entries missing from the access wideners:\n"
                + String.join("\n", missing));
    }

    private static List<String> missingEntries(Path transformer, Path widener) throws IOException {
        Set<String> widened = new HashSet<>();
        for (String line : lines(widener)) {
            String[] parts = line.split("\\s+");
            if (parts.length < 3 || parts[0].startsWith("accessWidener")) {
                continue;
            }
            // access, kind, owner [, name, descriptor]
            String kind = parts[1];
            String key = switch (kind) {
                case "class" -> "class " + parts[2];
                case "method" -> "method " + parts[2] + " " + parts[3] + parts[4];
                case "field" -> "field " + parts[2] + " " + parts[3];
                default -> throw new IllegalStateException("Unknown access widener entry: " + line);
            };
            widened.add(parts[0] + " " + key);
        }

        List<String> missing = new ArrayList<>();
        for (String line : lines(transformer)) {
            String[] parts = line.split("\\s+");
            String owner = parts[1].replace('.', '/');
            String key;
            if (parts.length == 2) {
                key = "class " + owner;
            } else if (parts[2].contains("(")) {
                key = "method " + owner + " " + parts[2];
            } else {
                key = "field " + owner + " " + parts[2];
            }
            if (!widened.contains("accessible " + key)) {
                missing.add(line + " (needs accessible " + key + ")");
            }
            if (parts[0].endsWith("-f") && !widened.contains("mutable " + key)) {
                missing.add(line + " (needs mutable " + key + ")");
            }
        }
        return missing;
    }

    /** The non-blank, non-comment lines of a file. */
    private static List<String> lines(Path path) throws IOException {
        return Files.readAllLines(path).stream()
                .map(line -> line.replaceFirst("#.*", "").strip())
                .filter(line -> !line.isEmpty())
                .toList();
    }
}
