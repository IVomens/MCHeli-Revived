package com.ivomens.mcheli.architecture;

import com.tngtech.archunit.core.domain.AccessTarget;
import com.tngtech.archunit.core.domain.AccessTarget.CodeUnitAccessTarget;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMember;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.LocationProvider;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * The shared code also builds for Minecraft 1.20.1, which runs on Java 17 (docs/ROADMAP.md). Its modules compile
 * with Java 17 as the language level, but against the Java 21 class library, since Minecraft 1.21.1 itself is Java
 * 21 classes. This checks the library half: every JDK class, method, constructor and field the compiled code uses
 * must exist in Java 17, so {@code List.getFirst()}, {@code Math.clamp} or {@code Thread.ofVirtual()} fail the
 * build. It reads every class built from the shared sources, the loader glue, the game tests and the example
 * addon.
 */
@AnalyzeClasses(locations = Java17ApiTest.CheckedClasses.class)
class Java17ApiTest {

    @ArchTest
    static void usesOnlyTheJava17ClassLibrary(JavaClasses classes) {
        RuleCheck.noViolations("The code uses only classes, methods and fields that Java 17 has", violations(classes));
    }

    /** Each JDK class or member Java 17 lacks, by top-level class, with the access that uses it. */
    static SortedMap<String, String> violations(JavaClasses classes) {
        Java17Api api = new Java17Api();
        SortedMap<String, String> found = new TreeMap<>();
        for (JavaClass javaClass : classes) {
            String owner = Violations.topLevelName(javaClass);
            for (Dependency dependency : javaClass.getDirectDependenciesFromSelf()) {
                String target = dependency.getTargetClass().getBaseComponentType().getName();
                if (api.isJdkClass(target) && !api.hasClass(target)) {
                    found.putIfAbsent(owner + " " + target, dependency.getDescription());
                }
            }
            for (JavaAccess<?> access : javaClass.getAccessesFromSelf()) {
                String missing = missingMember(api, access.getTarget());
                if (missing != null) {
                    found.putIfAbsent(owner + " " + missing, access.getDescription());
                }
            }
        }
        return found;
    }

    /** The JDK member the access reaches if Java 17 does not have it, else null. */
    private static String missingMember(Java17Api api, AccessTarget target) {
        JavaClass owner = target.getOwner();
        if (owner.isArray()) {
            return null;
        }
        String ownerName = owner.getName();
        if (!api.isJdkClass(ownerName)) {
            // A JDK member reached through one of our classes (a subclass of a JDK class) is declared on the JDK
            // class; the importer finds it there when it can.
            Optional<? extends JavaMember> resolved = target.resolveMember();
            if (resolved.isEmpty() || !api.isJdkClass(resolved.get().getOwner().getName())) {
                return null;
            }
            ownerName = resolved.get().getOwner().getName();
        }
        if (target instanceof CodeUnitAccessTarget codeUnit) {
            List<String> parameters = codeUnit.getRawParameterTypes().stream()
                    .map(Java17ApiTest::typeName)
                    .toList();
            return api.hasCodeUnit(ownerName, target.getName(), parameters) ? null
                    : ownerName + "." + target.getName() + "(" + String.join(", ", parameters) + ")";
        }
        return api.hasField(ownerName, target.getName()) ? null : ownerName + "." + target.getName();
    }

    /**
     * Binary names, with {@code []} for arrays, as {@link Java17Api} compares them. The importer names an array
     * {@code [Ljava.lang.String;} and may not know its component type, so the name is read instead.
     */
    private static String typeName(JavaClass type) {
        String name = type.getName();
        int dimensions = 0;
        while (name.charAt(dimensions) == '[') {
            dimensions++;
        }
        if (dimensions == 0) {
            return name;
        }
        String component = switch (name.charAt(dimensions)) {
            case 'Z' -> "boolean";
            case 'B' -> "byte";
            case 'C' -> "char";
            case 'S' -> "short";
            case 'I' -> "int";
            case 'J' -> "long";
            case 'F' -> "float";
            case 'D' -> "double";
            default -> name.substring(dimensions + 1, name.length() - 1);
        };
        return component + "[]".repeat(dimensions);
    }

    static final class CheckedClasses implements LocationProvider {

        @Override
        public Set<Location> get(Class<?> testClass) {
            return ArchitecturePaths.java17Classes().stream().map(Location::of).collect(Collectors.toSet());
        }
    }
}
