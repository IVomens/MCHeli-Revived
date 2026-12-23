package com.ivomens.mcheli.setup;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * A version whose overlay has its own access transformer ({@code src/mc1201/resources/META-INF/accesstransformer.cfg})
 * uses it instead of the shared one, so the two must not drift: every entry of the shared file is in the version's
 * file, or the version's file names it in a comment {@code # 1.21.1 only: <entry>} because that Minecraft version
 * does not have it. Whether the entries exist in that version's Minecraft is checked when the build writes the
 * transformer in SRG names.
 */
class AccessTransformerVersionsTest {

    private static final String AT = "META-INF/accesstransformer.cfg";
    private static final String LEFT_OUT = "# 1.21.1 only:";

    private static Path sources() {
        return Path.of(System.getProperty("mcheli.mainResources", "src/main/resources")).getParent().getParent();
    }

    @Test
    void everyVersionsTransformerHasTheSharedEntries() throws IOException {
        Set<String> shared = entries(Files.readAllLines(sources().resolve("main/resources").resolve(AT)));
        assertFalse(shared.isEmpty());
        List<Path> overlays;
        try (Stream<Path> folders = Files.list(sources())) {
            overlays = folders.filter(folder -> folder.getFileName().toString().matches("mc\\d+"))
                    .map(folder -> folder.resolve("resources").resolve(AT))
                    .filter(Files::isRegularFile)
                    .toList();
        }
        for (Path overlay : overlays) {
            List<String> lines = Files.readAllLines(overlay);
            Set<String> own = entries(lines);
            Set<String> leftOut = new LinkedHashSet<>();
            for (String line : lines) {
                if (line.startsWith(LEFT_OUT)) {
                    leftOut.add(line.substring(LEFT_OUT.length()).trim());
                }
            }
            List<String> missing = new ArrayList<>();
            for (String entry : shared) {
                if (!own.contains(entry) && !leftOut.contains(entry)) {
                    missing.add(entry);
                }
            }
            assertEquals(List.of(), missing, overlay + " lacks entries of the shared access transformer");
        }
    }

    private static Set<String> entries(List<String> lines) {
        Set<String> entries = new LinkedHashSet<>();
        for (String line : lines) {
            int comment = line.indexOf('#');
            String entry = (comment < 0 ? line : line.substring(0, comment)).trim();
            if (!entry.isEmpty()) {
                entries.add(entry.replaceAll("\\s+", " "));
            }
        }
        return entries;
    }
}
