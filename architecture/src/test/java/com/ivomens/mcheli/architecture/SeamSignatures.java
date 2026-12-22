package com.ivomens.mcheli.architecture;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.AnnotationMemberDeclaration;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.CallableDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.nodeTypes.NodeWithModifiers;
import com.github.javaparser.ast.type.ReferenceType;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.ast.type.TypeParameter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The signatures shared code can see in one overlay source file, as text that is equal for two files exactly when
 * their contracts are: each type's declaration (kind, modifiers, type parameters, supertypes, record components)
 * and its public and protected members (fields, methods, constructors, enum constants, nested types), with type
 * names resolved through the file's single-type imports. Bodies, constant values and private or package-private
 * members are left out: they are what a version is free to write its own way.
 *
 * <p>Methods marked {@code @Override} are left out too. In an adapter base class such as
 * {@code compat.VersionedEntity} they implement the vanilla method of that Minecraft version, whose signature is
 * what differs between the versions; the shared code calls the mod's own methods the adapters declare instead.
 */
final class SeamSignatures {

    private static final Pattern QUALIFIED_NAME = Pattern.compile("[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*");
    private static final Pattern TYPE_ANNOTATION = Pattern.compile("@[\\w$.]+\\s*");
    private static final List<Modifier.Keyword> SIGNATURE_MODIFIERS = List.of(Modifier.Keyword.PUBLIC,
            Modifier.Keyword.PROTECTED, Modifier.Keyword.PRIVATE, Modifier.Keyword.ABSTRACT, Modifier.Keyword.STATIC,
            Modifier.Keyword.FINAL, Modifier.Keyword.SEALED, Modifier.Keyword.NON_SEALED, Modifier.Keyword.DEFAULT);

    private final Map<String, String> imports = new HashMap<>();
    private final SortedSet<String> lines = new TreeSet<>();

    private SeamSignatures(CompilationUnit source) {
        for (ImportDeclaration declaration : source.getImports()) {
            if (!declaration.isAsterisk() && !declaration.isStatic()) {
                String name = declaration.getNameAsString();
                this.imports.put(name.substring(name.lastIndexOf('.') + 1), name);
            }
        }
    }

    /** Every signature line of the file's types, sorted, so member order does not matter. */
    static SortedSet<String> of(CompilationUnit source) {
        SeamSignatures signatures = new SeamSignatures(source);
        for (TypeDeclaration<?> type : source.getTypes()) {
            signatures.addType(type, type.getNameAsString());
        }
        return signatures.lines;
    }

    private void addType(TypeDeclaration<?> type, String name) {
        this.lines.add(name + ": " + modifiers(type) + kind(type) + " " + name + header(type));
        boolean interfaceMembers = type instanceof ClassOrInterfaceDeclaration declaration && declaration.isInterface()
                || type.isAnnotationDeclaration();
        if (type instanceof EnumDeclaration enumType) {
            for (EnumConstantDeclaration constant : enumType.getEntries()) {
                this.lines.add(name + ": enum constant " + constant.getNameAsString());
            }
        }
        for (BodyDeclaration<?> member : type.getMembers()) {
            if (isVisible(member, interfaceMembers) && !isOverride(member)) {
                addMember(member, name);
            }
        }
    }

    private void addMember(BodyDeclaration<?> member, String owner) {
        if (member instanceof TypeDeclaration<?> nested) {
            addType(nested, owner + "." + nested.getNameAsString());
        } else if (member instanceof FieldDeclaration field) {
            field.getVariables().forEach(variable -> this.lines.add(owner + ": " + modifiers(field)
                    + type(variable.getType()) + " " + variable.getNameAsString()));
        } else if (member instanceof CallableDeclaration<?> callable) {
            String result = callable instanceof MethodDeclaration method ? type(method.getType()) + " " : "";
            this.lines.add(owner + ": " + modifiers(callable) + typeParameters(callable.getTypeParameters()) + result
                    + callable.getNameAsString() + "(" + parameters(callable.getParameters()) + ")"
                    + throwsClause(callable.getThrownExceptions()));
        } else if (member instanceof AnnotationMemberDeclaration annotationMember) {
            this.lines.add(owner + ": " + type(annotationMember.getType()) + " " + annotationMember.getNameAsString()
                    + "()" + (annotationMember.getDefaultValue().isPresent() ? " default" : ""));
        }
    }

    private static boolean isVisible(BodyDeclaration<?> member, boolean interfaceMembers) {
        if (!(member instanceof NodeWithModifiers<?> withModifiers)) {
            return false;
        }
        if (withModifiers.hasModifier(Modifier.Keyword.PRIVATE)) {
            return false;
        }
        return interfaceMembers || withModifiers.hasModifier(Modifier.Keyword.PUBLIC)
                || withModifiers.hasModifier(Modifier.Keyword.PROTECTED);
    }

    private static boolean isOverride(BodyDeclaration<?> member) {
        return member.getAnnotations().stream()
                .anyMatch(annotation -> Set.of("Override", "java.lang.Override")
                        .contains(annotation.getNameAsString()));
    }

    private static String kind(TypeDeclaration<?> type) {
        if (type instanceof ClassOrInterfaceDeclaration declaration) {
            return declaration.isInterface() ? "interface" : "class";
        }
        if (type instanceof EnumDeclaration) {
            return "enum";
        }
        return type instanceof RecordDeclaration ? "record" : "@interface";
    }

    private String header(TypeDeclaration<?> type) {
        StringBuilder header = new StringBuilder();
        if (type instanceof ClassOrInterfaceDeclaration declaration) {
            header.append(typeParameters(declaration.getTypeParameters()));
            header.append(typeList(" extends ", declaration.getExtendedTypes()));
            header.append(typeList(" implements ", declaration.getImplementedTypes()));
            header.append(typeList(" permits ", declaration.getPermittedTypes()));
        } else if (type instanceof RecordDeclaration record) {
            header.append(typeParameters(record.getTypeParameters()));
            header.append('(').append(parameters(record.getParameters())).append(')');
            header.append(typeList(" implements ", record.getImplementedTypes()));
        } else if (type instanceof EnumDeclaration enumType) {
            header.append(typeList(" implements ", enumType.getImplementedTypes()));
        }
        return header.toString();
    }

    private String typeList(String keyword, NodeList<? extends Type> types) {
        if (types.isEmpty()) {
            return "";
        }
        return keyword + types.stream().map(this::type).collect(Collectors.joining(", "));
    }

    private String typeParameters(NodeList<TypeParameter> parameters) {
        if (parameters.isEmpty()) {
            return "";
        }
        return parameters.stream()
                .map(parameter -> parameter.getNameAsString() + typeList(" extends ", parameter.getTypeBound()))
                .collect(Collectors.joining(", ", "<", "> "));
    }

    private String parameters(NodeList<Parameter> parameters) {
        return parameters.stream()
                .map(parameter -> type(parameter.getType()) + (parameter.isVarArgs() ? "..." : ""))
                .collect(Collectors.joining(", "));
    }

    private String throwsClause(NodeList<ReferenceType> thrown) {
        return thrown.isEmpty() ? "" : typeList(" throws ", thrown);
    }

    private static String modifiers(NodeWithModifiers<?> node) {
        StringBuilder text = new StringBuilder();
        for (Modifier.Keyword keyword : SIGNATURE_MODIFIERS) {
            if (node.hasModifier(keyword)) {
                text.append(keyword.asString()).append(' ');
            }
        }
        return text.toString();
    }

    /** The type as written, without annotations, spaces normalised, imported simple names replaced by full ones. */
    private String type(Type type) {
        String text = TYPE_ANNOTATION.matcher(type.asString()).replaceAll("").trim().replaceAll("\\s+", " ")
                .replaceAll(" ?([<>,\\[\\]]) ?", "$1");
        Matcher names = QUALIFIED_NAME.matcher(text);
        StringBuilder resolved = new StringBuilder();
        while (names.find()) {
            String name = names.group();
            int dot = name.indexOf('.');
            String first = dot < 0 ? name : name.substring(0, dot);
            String full = this.imports.containsKey(first) ? this.imports.get(first) + name.substring(first.length())
                    : name;
            names.appendReplacement(resolved, Matcher.quoteReplacement(full));
        }
        names.appendTail(resolved);
        return resolved.toString();
    }
}
