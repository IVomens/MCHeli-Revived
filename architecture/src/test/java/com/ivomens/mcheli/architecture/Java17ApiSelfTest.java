package com.ivomens.mcheli.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** {@link Java17ApiTest} finds what Java 18 to 21 added, and accepts what Java 17 has. */
class Java17ApiSelfTest {

    private static final String JAVA_21 = String.join("\n",
            "package fixture;",
            "import java.util.ArrayList;",
            "import java.util.List;",
            "import java.util.SequencedCollection;",
            "import java.util.concurrent.Executors;",
            "public class Java21 {",
            "    Object uses(List<String> list, SequencedCollection<String> sequenced) {",
            "        list.getFirst();",
            "        list.removeLast();",
            "        new ArrayList<String>().reversed();",
            "        new StringBuilder().repeat(\"x\", 2);",
            "        Executors.newVirtualThreadPerTaskExecutor();",
            "        Thread.ofVirtual();",
            "        return Math.clamp(1.0, 0.0, 2.0) + (Character.isEmoji(0) ? 1 : 0);",
            "    }",
            "}");

    private static final String JAVA_17 = String.join("\n",
            "package fixture;",
            "import java.lang.invoke.MethodHandle;",
            "import java.util.ArrayDeque;",
            "import java.util.Deque;",
            "import java.util.List;",
            "import java.util.Map;",
            "public class Java17 {",
            "    Object uses(Deque<String> deque, List<String> list, MethodHandle handle) throws Throwable {",
            "        deque.getFirst();",
            "        new ArrayDeque<String>().removeLast();",
            "        Map.Entry<String, int[]> entry = Map.entry(list.get(0).repeat(2), new int[1]);",
            "        String text = (String) handle.invokeExact(entry);",
            "        return list.stream().toList() + text + Math.min(1.0, 2.0) + entry.hashCode();",
            "    }",
            "}");

    @Test
    void findsTheJava21Api(@TempDir Path classes) {
        // The build runs these tests on Java 21 for every Minecraft version (architecture/build.gradle); an IDE run
        // on an older JDK cannot compile the fixture.
        assumeTrue(Runtime.version().feature() >= 21,
                "the Java 21 fixture needs a Java 21 compiler; this JDK is " + Runtime.version());
        compile(classes, "Java21", JAVA_21);
        Set<String> found = Java17ApiTest.violations(new ClassFileImporter().importPath(classes)).keySet();
        for (String expected : List.of(
                "fixture.Java21 java.util.SequencedCollection",
                "fixture.Java21 java.util.List.getFirst()",
                "fixture.Java21 java.util.List.removeLast()",
                "fixture.Java21 java.util.ArrayList.reversed()",
                "fixture.Java21 java.lang.StringBuilder.repeat(java.lang.CharSequence, int)",
                "fixture.Java21 java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()",
                "fixture.Java21 java.lang.Thread.ofVirtual()",
                "fixture.Java21 java.lang.Math.clamp(double, double, double)",
                "fixture.Java21 java.lang.Character.isEmoji(int)")) {
            assertTrue(found.contains(expected), expected + " is reported; found " + found);
        }
    }

    @Test
    void acceptsTheJava17Api(@TempDir Path classes) {
        compile(classes, "Java17", JAVA_17);
        assertEquals(Set.of(), Java17ApiTest.violations(new ClassFileImporter().importPath(classes)).keySet());
    }

    /** Compiles against the running JDK's own (Java 21) class library, as the mod's sources were before. */
    private static void compile(Path out, String name, String source) {
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///fixture/" + name + ".java"),
                JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        boolean compiled = ToolProvider.getSystemJavaCompiler()
                .getTask(null, null, null, List.of("-d", out.toString()), null, List.of(file)).call();
        assertTrue(compiled, name + " compiles");
    }
}
