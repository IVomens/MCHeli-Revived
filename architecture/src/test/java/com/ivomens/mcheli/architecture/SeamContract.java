package com.ivomens.mcheli.architecture;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * The version overlays of the repository (docs/PORT_1_20_1.md §5.2): the folders {@code src/mc<version>/java},
 * {@code src/mc<version>/gametest} and {@code src/mc<version>/test} that hold the classes written once per Minecraft
 * version, one overlay per file in {@code versions/}. Read from the sources with JavaParser, so one run checks every version, whichever the build
 * selected.
 */
final class SeamContract {

    /** The modules that may have overlays: the shared Minecraft code, and the loader module built for two versions. */
    static final Set<String> OVERLAY_MODULES = Set.of("common", "fabric");
    /**
     * The packages the classes of each source folder of an overlay live in, with their subpackages: the mod's seams in
     * {@code java}, the game tests' in {@code gametest}, the unit tests' in {@code test}, never one folder's package in
     * another. The Fabric glue's own seams sit below its package ({@code fabric.compat}, {@code fabric.mixin.compat}),
     * the only one allowed to use Fabric's API.
     */
    static final Map<String, List<String>> SEAM_PACKAGES = Map.of(
            "java", List.of("com.ivomens.mcheli.compat", "com.ivomens.mcheli.mixin.compat",
                    "com.ivomens.mcheli.fabric.compat", "com.ivomens.mcheli.fabric.mixin.compat"),
            "gametest", List.of("com.ivomens.mcheli.gametest.compat"),
            "test", List.of("com.ivomens.mcheli.test.compat"));
    /** The source folders of an overlay that hold Java code; {@code resources} is free per version. */
    static final List<String> SOURCE_FOLDERS = List.of("java", "gametest", "test");

    private final Path root;
    private final SortedSet<String> versions = new TreeSet<>();
    private final JavaParser parser = new JavaParser(new ParserConfiguration()
            .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17)
            .setAttributeComments(false));

    /** @param root the repository: its {@code versions/} folder and its module folders */
    SeamContract(Path root) {
        this.root = root;
        for (Path file : list(root.resolve("versions"))) {
            String name = file.getFileName().toString();
            if (name.endsWith(".properties")) {
                this.versions.add(overlayName(name.substring(0, name.length() - ".properties".length())));
            }
        }
    }

    /** The overlay folder name of a Minecraft version: {@code mc1211} for 1.21.1. */
    static String overlayName(String version) {
        return "mc" + version.replace(".", "");
    }

    /** The overlay names of the versions the repository builds, {@code mc1201}, {@code mc1211}, ... */
    SortedSet<String> versions() {
        return this.versions;
    }

    /** Overlays outside the modules that may have them, and overlays of a version with no file in versions/. */
    SortedMap<String, String> misplacedOverlays() {
        SortedMap<String, String> found = new TreeMap<>();
        for (Path module : modules()) {
            for (Path overlay : overlays(module)) {
                String name = overlay.getFileName().toString();
                if (!OVERLAY_MODULES.contains(moduleName(module))) {
                    found.put(relative(overlay), "only " + new TreeSet<>(OVERLAY_MODULES) + " have version overlays");
                } else if (!this.versions.contains(name)) {
                    found.put(relative(overlay), "there is no versions/ file for " + name + "; the versions are "
                            + this.versions);
                }
            }
        }
        return found;
    }

    /** Overlay classes outside their source folder's {@link #SEAM_PACKAGES}, or in a folder not their package's. */
    SortedMap<String, String> classesOutsideTheSeamPackages() {
        SortedMap<String, String> found = new TreeMap<>();
        forEachSource((folderName, overlay, file, source) -> {
            List<String> seamPackages = SEAM_PACKAGES.get(folderName);
            String packageName = source.getPackageDeclaration().map(PackageDeclaration::getNameAsString).orElse("");
            Path folder = overlay.relativize(file).getParent();
            String expected = folder == null ? "" : folder.toString().replace(file.getFileSystem().getSeparator(), ".");
            boolean seamPackage = seamPackages.stream()
                    .anyMatch(seam -> packageName.equals(seam) || packageName.startsWith(seam + "."));
            if (!seamPackage) {
                found.put(relative(file), "package " + packageName + "; the " + folderName + " folders of overlays "
                        + "hold only " + seamPackages);
            } else if (!packageName.equals(expected)) {
                found.put(relative(file), "package " + packageName + " in the folder of " + expected);
            }
        });
        return found;
    }

    /**
     * Overlay classes missing in another version's overlay, and twins whose signatures differ
     * ({@link SeamSignatures}).
     */
    SortedMap<String, String> unpairedOrDifferentClasses() {
        SortedMap<String, String> found = new TreeMap<>();
        for (Path module : modules()) {
            if (!OVERLAY_MODULES.contains(moduleName(module))) {
                continue;
            }
            for (String folder : SOURCE_FOLDERS) {
                comparePairs(module, folder, found);
            }
        }
        return found;
    }

    private void comparePairs(Path module, String folder, SortedMap<String, String> found) {
        Map<String, SortedMap<String, Path>> byVersion = new TreeMap<>();
        SortedSet<String> allFiles = new TreeSet<>();
        for (String version : this.versions) {
            SortedMap<String, Path> files = javaFiles(module.resolve("src").resolve(version).resolve(folder));
            byVersion.put(version, files);
            allFiles.addAll(files.keySet());
        }
        for (String file : allFiles) {
            String reference = null;
            SortedSet<String> referenceSignatures = null;
            for (String version : this.versions) {
                Path path = byVersion.get(version).get(file);
                String shown = moduleName(module) + "/src/" + version + "/" + folder + "/" + file;
                if (path == null) {
                    found.put(shown, "missing; every overlay class has its twin in each version " + this.versions);
                    continue;
                }
                SortedSet<String> signatures = SeamSignatures.of(parse(path));
                if (reference == null) {
                    reference = version;
                    referenceSignatures = signatures;
                } else if (!signatures.equals(referenceSignatures)) {
                    found.put(shown, difference(signatures, referenceSignatures, reference));
                }
            }
        }
    }

    private static String difference(SortedSet<String> signatures, SortedSet<String> reference, String referenceName) {
        SortedSet<String> onlyHere = new TreeSet<>(signatures);
        onlyHere.removeAll(reference);
        SortedSet<String> onlyThere = new TreeSet<>(reference);
        onlyThere.removeAll(signatures);
        return "public or protected signatures differ from " + referenceName + "; only here: " + onlyHere
                + "; only in " + referenceName + ": " + onlyThere;
    }

    /** One line per module with overlays: the files and lines of each version's overlay, and of its shared code. */
    List<String> sizeReport() {
        List<String> report = new ArrayList<>();
        for (Path module : modules()) {
            List<Path> overlays = overlays(module);
            if (overlays.isEmpty()) {
                continue;
            }
            StringBuilder line = new StringBuilder("[overlays] ").append(moduleName(module)).append(':');
            for (Path overlay : overlays) {
                int[] size = size(SOURCE_FOLDERS.stream().map(overlay::resolve).toList());
                line.append(' ').append(overlay.getFileName()).append(' ').append(size[0]).append(" files, ")
                        .append(size[1]).append(" lines;");
            }
            // src/main/java next to the java overlays, src/gametest/java and src/test/java next to the others
            int[] shared = size(SOURCE_FOLDERS.stream()
                    .map(folder -> module.resolve("src").resolve(folder.equals("java") ? "main" : folder))
                    .map(folder -> folder.resolve("java"))
                    .toList());
            line.append(" shared ").append(shared[0]).append(" files, ").append(shared[1]).append(" lines");
            report.add(line.toString());
        }
        return report;
    }

    /** Files and non-blank lines of the Java sources under the folders. */
    private static int[] size(List<Path> folders) {
        int[] size = new int[2];
        for (Path folder : folders) {
            for (Path file : javaFiles(folder).values()) {
                size[0]++;
                try (Stream<String> lines = Files.lines(file)) {
                    size[1] += (int) lines.filter(text -> !text.isBlank()).count();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
        return size;
    }

    private interface SourceVisitor {
        void visit(String folderName, Path overlayFolder, Path file, CompilationUnit source);
    }

    private void forEachSource(SourceVisitor visitor) {
        for (Path module : modules()) {
            for (Path overlay : overlays(module)) {
                for (String folder : SOURCE_FOLDERS) {
                    Path sources = overlay.resolve(folder);
                    javaFiles(sources).values().forEach(file -> visitor.visit(folder, sources, file, parse(file)));
                }
            }
        }
    }

    /** The module folders: those at the top of the repository and under examples/ with a src folder. */
    private List<Path> modules() {
        List<Path> modules = new ArrayList<>();
        for (Path parent : List.of(this.root, this.root.resolve("examples"))) {
            for (Path folder : list(parent)) {
                if (Files.isDirectory(folder.resolve("src")) && Files.isRegularFile(folder.resolve("build.gradle"))) {
                    modules.add(folder);
                }
            }
        }
        return modules;
    }

    private static List<Path> overlays(Path module) {
        return list(module.resolve("src")).stream()
                .filter(folder -> Files.isDirectory(folder) && folder.getFileName().toString().matches("mc\\d+"))
                .toList();
    }

    private String moduleName(Path module) {
        return relative(module);
    }

    private String relative(Path path) {
        return this.root.relativize(path).toString().replace(path.getFileSystem().getSeparator(), "/");
    }

    /** The .java files under a folder by their path in it, with / as the separator; none if it does not exist. */
    private static SortedMap<String, Path> javaFiles(Path folder) {
        SortedMap<String, Path> files = new TreeMap<>();
        if (!Files.isDirectory(folder)) {
            return files;
        }
        try (Stream<Path> walk = Files.walk(folder)) {
            walk.filter(file -> file.toString().endsWith(".java"))
                    .forEach(file -> files.put(folder.relativize(file).toString()
                            .replace(file.getFileSystem().getSeparator(), "/"), file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return files;
    }

    private static List<Path> list(Path folder) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> children = Files.list(folder)) {
            return children.sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private CompilationUnit parse(Path file) {
        try {
            ParseResult<CompilationUnit> result = this.parser.parse(file);
            if (!result.isSuccessful() || result.getResult().isEmpty()) {
                throw new IllegalStateException("Could not parse " + file + ": " + result.getProblems());
            }
            return result.getResult().get();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
