package com.ivomens.mcheli.architecture;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The seam contract of docs/PORT_1_20_1.md §5.5. A class in a version overlay ({@code src/mc<version>/java},
 * {@code .../gametest} or {@code .../test}) is half of a pair: every version in {@code versions/} has it, with the
 * same public and protected signatures, so the shared code compiles against the same contract on every version and
 * the twins cannot drift apart. Each folder of an overlay holds only its own seam packages, and only {@code :common}
 * and {@code :fabric} have overlays. The size of every overlay is printed with the build, so growth is visible.
 */
class SeamContractTest {

    private static final SeamContract CONTRACT = new SeamContract(Path.of(System.getProperty(
            "architecture.repositoryRoot", "..")));

    @Test
    void everyVersionHasAnOverlayName() {
        assertFalse(CONTRACT.versions().isEmpty(), "versions/ lists the Minecraft versions");
    }

    @Test
    void overlaysAreOnlyInTheModulesThatBuildForSeveralVersions() {
        RuleCheck.noViolations("Version overlays exist only in " + SeamContract.OVERLAY_MODULES
                + ", one per file in versions/", CONTRACT.misplacedOverlays());
    }

    @Test
    void overlaysHoldOnlyTheSeamPackages() {
        RuleCheck.noViolations("Version overlays hold only the packages of their source folder, "
                + new TreeMap<>(SeamContract.SEAM_PACKAGES),
                CONTRACT.classesOutsideTheSeamPackages());
    }

    @Test
    void everyOverlayClassHasTheSameSignaturesInEveryVersion() {
        RuleCheck.noViolations("Every overlay class exists in every version's overlay with the same public and "
                + "protected signatures", CONTRACT.unpairedOrDifferentClasses());
    }

    @Test
    void reportsTheOverlaySizes() {
        // The build prints these lines (architecture/build.gradle).
        CONTRACT.sizeReport().forEach(System.out::println);
    }
}
