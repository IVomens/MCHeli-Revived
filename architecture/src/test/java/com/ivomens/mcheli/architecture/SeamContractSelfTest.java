package com.ivomens.mcheli.architecture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@link SeamContractTest} finds unpaired, drifted and misplaced overlay classes, and accepts proper twins. */
class SeamContractSelfTest {

    private static final String SEAM = "com/ivomens/mcheli/compat/";

    @TempDir
    Path root;

    @Test
    void acceptsTwinsThatDifferOnlyInWhatTheSharedCodeCannotSee() throws IOException {
        repository();
        overlay("common", "mc1211", "java", SEAM + "Seam.java", """
                package com.ivomens.mcheli.compat;
                import net.minecraft.world.entity.Entity;
                public abstract class Seam extends Entity {
                    public static final String ID = "1.21.1";
                    private int cache;
                    protected abstract void defineData(java.util.List<? extends Object> definer);
                    @Override
                    protected final void defineSynchedData(Builder builder) { }
                    int packagePrivate() { return 1; }
                }
                """);
        overlay("common", "mc1201", "java", SEAM + "Seam.java", """
                package com.ivomens.mcheli.compat;

                import net.minecraft.world.entity.Entity;

                /** The 1.20.1 twin. */
                public abstract class Seam extends Entity {
                    @Override
                    protected final void defineSynchedData() { }
                    protected abstract void defineData(java.util.List<?   extends Object> definer);
                    public static final String ID = "1.20.1";
                }
                """);
        for (String version : List.of("mc1211", "mc1201")) {
            overlay("fabric", version, "java", "com/ivomens/mcheli/fabric/mixin/compat/PackMixin.java",
                    "package com.ivomens.mcheli.fabric.mixin.compat; abstract class PackMixin { }");
        }
        assertEquals(Set.of(), contract().unpairedOrDifferentClasses().keySet());
        assertEquals(Set.of(), contract().classesOutsideTheSeamPackages().keySet());
        assertEquals(Set.of(), contract().misplacedOverlays().keySet());
    }

    @Test
    void findsAClassWithoutItsTwin() throws IOException {
        repository();
        overlay("common", "mc1211", "java", SEAM + "Lonely.java",
                "package com.ivomens.mcheli.compat; public final class Lonely { }");
        assertEquals(Set.of("common/src/mc1201/java/" + SEAM + "Lonely.java"),
                contract().unpairedOrDifferentClasses().keySet());
    }

    @Test
    void findsTwinsWhoseSignaturesDrifted() throws IOException {
        repository();
        overlay("fabric", "mc1211", "gametest", "com/ivomens/mcheli/gametest/compat/Players.java", """
                package com.ivomens.mcheli.gametest.compat;
                import net.minecraft.server.level.ServerPlayer;
                public final class Players { public static ServerPlayer mock(int id) { return null; } }
                """);
        overlay("fabric", "mc1201", "gametest", "com/ivomens/mcheli/gametest/compat/Players.java", """
                package com.ivomens.mcheli.gametest.compat;
                import net.minecraft.server.level.ServerPlayer;
                public final class Players { public static ServerPlayer mock(long id) { return null; } }
                """);
        overlay("common", "mc1211", "java", SEAM + "Holder.java", """
                package com.ivomens.mcheli.compat;
                import net.minecraft.core.Holder;
                public final class Holder2 { public static Holder get() { return null; } }
                """);
        overlay("common", "mc1201", "java", SEAM + "Holder.java", """
                package com.ivomens.mcheli.compat;
                import com.example.Holder;
                public final class Holder2 { public static Holder get() { return null; } }
                """);
        String drifted = contract().unpairedOrDifferentClasses().get(
                "fabric/src/mc1211/gametest/com/ivomens/mcheli/gametest/compat/Players.java");
        assertTrue(drifted != null && drifted.contains("mock(int)") && drifted.contains("mock(long)"), drifted);
        // the same simple name, imported from somewhere else, is another type
        assertTrue(contract().unpairedOrDifferentClasses()
                .containsKey("common/src/mc1211/java/" + SEAM + "Holder.java"));
    }

    @Test
    void findsClassesOutsideTheSeamPackages() throws IOException {
        repository();
        for (String version : List.of("mc1211", "mc1201")) {
            overlay("common", version, "java", "com/ivomens/mcheli/vehicle/Stray.java",
                    "package com.ivomens.mcheli.vehicle; public final class Stray { }");
            overlay("common", version, "java", "com/ivomens/mcheli/compat/render/Moved.java",
                    "package com.ivomens.mcheli.compat; public final class Moved { }");
        }
        assertEquals(Set.of("common/src/mc1201/java/com/ivomens/mcheli/compat/render/Moved.java",
                        "common/src/mc1201/java/com/ivomens/mcheli/vehicle/Stray.java",
                        "common/src/mc1211/java/com/ivomens/mcheli/compat/render/Moved.java",
                        "common/src/mc1211/java/com/ivomens/mcheli/vehicle/Stray.java"),
                contract().classesOutsideTheSeamPackages().keySet());
    }

    @Test
    void pairsTheUnitTestOverlaysAndKeepsEachFolderToItsPackages() throws IOException {
        repository();
        overlay("common", "mc1211", "test", "com/ivomens/mcheli/test/compat/Reference.java", """
                package com.ivomens.mcheli.test.compat;
                public final class Reference { public static int size(int value) { return 1; } }
                """);
        overlay("common", "mc1201", "test", "com/ivomens/mcheli/test/compat/Reference.java", """
                package com.ivomens.mcheli.test.compat;
                public final class Reference { public static long size(int value) { return 1; } }
                """);
        overlay("common", "mc1211", "test", "com/ivomens/mcheli/test/compat/Alone.java",
                "package com.ivomens.mcheli.test.compat; final class Alone { }");
        for (String version : List.of("mc1211", "mc1201")) {
            // a unit test seam in the game tests' package, and a mod seam among the unit tests
            overlay("common", version, "test", "com/ivomens/mcheli/gametest/compat/Borrowed.java",
                    "package com.ivomens.mcheli.gametest.compat; final class Borrowed { }");
            overlay("common", version, "test", SEAM + "Mod.java",
                    "package com.ivomens.mcheli.compat; final class Mod { }");
            overlay("common", version, "gametest", "com/ivomens/mcheli/test/compat/Wrong.java",
                    "package com.ivomens.mcheli.test.compat; final class Wrong { }");
        }
        assertEquals(Set.of("common/src/mc1201/test/com/ivomens/mcheli/test/compat/Alone.java",
                        "common/src/mc1211/test/com/ivomens/mcheli/test/compat/Reference.java"),
                contract().unpairedOrDifferentClasses().keySet());
        assertEquals(Set.of("common/src/mc1201/test/com/ivomens/mcheli/gametest/compat/Borrowed.java",
                        "common/src/mc1211/test/com/ivomens/mcheli/gametest/compat/Borrowed.java",
                        "common/src/mc1201/test/" + SEAM + "Mod.java",
                        "common/src/mc1211/test/" + SEAM + "Mod.java",
                        "common/src/mc1201/gametest/com/ivomens/mcheli/test/compat/Wrong.java",
                        "common/src/mc1211/gametest/com/ivomens/mcheli/test/compat/Wrong.java"),
                contract().classesOutsideTheSeamPackages().keySet());
    }

    @Test
    void findsOverlaysOfOtherModulesAndUnknownVersions() throws IOException {
        repository();
        module("api");
        overlay("api", "mc1211", "java", SEAM + "Api.java", "package com.ivomens.mcheli.compat; public class Api { }");
        Files.createDirectories(this.root.resolve("common/src/mc1192/java"));
        assertEquals(Set.of("api/src/mc1211", "common/src/mc1192"), contract().misplacedOverlays().keySet());
    }

    @Test
    void reportsTheSizeOfEveryOverlay() throws IOException {
        repository();
        overlay("common", "mc1211", "java", SEAM + "A.java", "package com.ivomens.mcheli.compat;\n\nclass A { }\n");
        overlay("common", "mc1201", "java", SEAM + "A.java", "package com.ivomens.mcheli.compat;\nclass A { }\n");
        Files.writeString(Files.createDirectories(this.root.resolve("common/src/main/java")).resolve("B.java"),
                "class B {\n}\n");
        assertEquals(List.of("[overlays] common: mc1201 1 files, 2 lines; mc1211 1 files, 2 lines; "
                        + "shared 1 files, 2 lines"),
                contract().sizeReport());
    }

    private SeamContract contract() {
        return new SeamContract(this.root);
    }

    private void repository() throws IOException {
        Path versions = Files.createDirectories(this.root.resolve("versions"));
        Files.writeString(versions.resolve("1.21.1.properties"), "minecraft_version=1.21.1\n");
        Files.writeString(versions.resolve("1.20.1.properties"), "minecraft_version=1.20.1\n");
        module("common");
        module("fabric");
    }

    private void module(String name) throws IOException {
        Path module = Files.createDirectories(this.root.resolve(name).resolve("src"));
        Files.writeString(module.getParent().resolve("build.gradle"), "");
    }

    private void overlay(String module, String version, String folder, String file, String source) throws IOException {
        Path path = this.root.resolve(module).resolve("src").resolve(version).resolve(folder).resolve(file);
        Files.createDirectories(path.getParent());
        Files.writeString(path, source);
    }
}
