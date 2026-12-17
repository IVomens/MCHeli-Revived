package com.ivomens.mcheli.architecture;

import com.sun.source.util.JavacTask;

import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.ToolProvider;
import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The class library of Java 17, as javac knows it for {@code --release 17}: which JDK classes, methods,
 * constructors and fields exist there. It answers from the JDK the tests run on (Java 21), so the check needs no
 * second JDK.
 */
final class Java17Api {

    private final Elements elements;
    private final Types types;
    /** The packages of every module of the running JDK, to tell JDK classes from the game's and the mod's. */
    private final Set<String> jdkPackages;
    private final Map<String, TypeElement> typeCache = new HashMap<>();
    /** Answers by member, since the same few JDK methods are called from thousands of places. */
    private final Map<String, Boolean> memberCache = new HashMap<>();

    Java17Api() {
        JavacTask task = (JavacTask) ToolProvider.getSystemJavaCompiler()
                .getTask(null, null, null, List.of("--release", "17"), null, null);
        this.elements = task.getElements();
        this.types = task.getTypes();
        this.jdkPackages = ModuleFinder.ofSystem().findAll().stream()
                .map(ModuleReference::descriptor)
                .flatMap(descriptor -> descriptor.packages().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    /** Whether the class (binary name, {@code java.util.Map$Entry}) belongs to the running JDK. */
    boolean isJdkClass(String className) {
        int dot = className.lastIndexOf('.');
        return dot > 0 && this.jdkPackages.contains(className.substring(0, dot));
    }

    /** Whether Java 17 has the class. */
    boolean hasClass(String className) {
        return type(className) != null;
    }

    /** Whether Java 17 has the method or constructor ({@code <init>}) on the class, declared or inherited. */
    boolean hasCodeUnit(String className, String name, List<String> parameterTypes) {
        return this.memberCache.computeIfAbsent(className + "." + name + parameterTypes,
                key -> lookUpCodeUnit(className, name, parameterTypes));
    }

    private boolean lookUpCodeUnit(String className, String name, List<String> parameterTypes) {
        TypeElement type = type(className);
        if (type == null) {
            return false;
        }
        if (hasCodeUnit(type, name, parameterTypes)) {
            return true;
        }
        // An interface has the methods of Object too (JLS 9.2), which javac may name on the interface.
        return type.getKind().isInterface() && hasCodeUnit(type(Object.class.getName()), name, parameterTypes);
    }

    /** Whether Java 17 has the field on the class, declared or inherited. */
    boolean hasField(String className, String name) {
        return this.memberCache.computeIfAbsent(className + "#" + name, key -> lookUpField(className, name));
    }

    private boolean lookUpField(String className, String name) {
        TypeElement type = type(className);
        return type != null && this.elements.getAllMembers(type).stream()
                .anyMatch(member -> member.getKind().isField() && member.getSimpleName().contentEquals(name));
    }

    private boolean hasCodeUnit(TypeElement type, String name, List<String> parameterTypes) {
        for (Element member : this.elements.getAllMembers(type)) {
            if ((member.getKind() == ElementKind.METHOD || member.getKind() == ElementKind.CONSTRUCTOR)
                    && member.getSimpleName().contentEquals(name)
                    && (parameterTypes.equals(parameterNames((ExecutableElement) member))
                    || isSignaturePolymorphic((ExecutableElement) member))) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@code MethodHandle.invokeExact} and the like (JLS 15.12.3): a call names the types it passes, not the
     * declared {@code Object...}.
     */
    private static boolean isSignaturePolymorphic(ExecutableElement method) {
        return method.isVarArgs() && method.getModifiers().contains(Modifier.NATIVE)
                && method.getParameters().size() == 1;
    }

    private List<String> parameterNames(ExecutableElement method) {
        return method.getParameters().stream().map(parameter -> erasedName(parameter.asType())).toList();
    }

    /** The erased type as ArchUnit names it: binary names, {@code []} for arrays. */
    private String erasedName(TypeMirror type) {
        TypeMirror erased = this.types.erasure(type);
        if (erased.getKind() == TypeKind.ARRAY) {
            return erasedName(((ArrayType) erased).getComponentType()) + "[]";
        }
        if (erased.getKind() == TypeKind.DECLARED) {
            return this.elements.getBinaryName((TypeElement) ((DeclaredType) erased).asElement()).toString();
        }
        return erased.toString();
    }

    private TypeElement type(String className) {
        return this.typeCache.computeIfAbsent(className,
                name -> this.elements.getTypeElement(name.replace('$', '.')));
    }
}
