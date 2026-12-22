package com.ivomens.mcheli.util;

import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

/**
 * MCHeli's namespace and the ids in it, and the one way the mod builds a {@code ResourceLocation}.
 *
 * <p>The factories of 1.21 ({@code fromNamespaceAndPath}, {@code parse}, {@code withDefaultNamespace}) do not exist
 * on 1.20.1, and its public constructors are gone in 1.21, so these are written on {@code tryBuild} and
 * {@code tryParse}, which every version has. They accept and refuse the same ids as the 1.21 factories and throw
 * the same {@link ResourceLocationException} with the same message ({@code IdsTest} checks both). Ids built every
 * tick belong in constants instead.
 */
public final class Ids {

    public static final String MOD_ID = "mcheli";
    public static final String MINECRAFT = "minecraft";

    private static final char SEPARATOR = ':';

    private Ids() {
    }

    /** {@code mcheli:<path>}. */
    public static ResourceLocation of(String path) {
        return of(MOD_ID, path);
    }

    /** {@code minecraft:<path>}, as {@code withDefaultNamespace} builds it. */
    public static ResourceLocation vanilla(String path) {
        return of(MINECRAFT, path);
    }

    /**
     * {@code <namespace>:<path>}, as {@code fromNamespaceAndPath} builds it.
     *
     * @throws ResourceLocationException when either part has a character an id cannot have
     */
    public static ResourceLocation of(String namespace, String path) {
        ResourceLocation id = ResourceLocation.tryBuild(namespace, path);
        if (id == null) {
            throw invalid(namespace, path);
        }
        return id;
    }

    /**
     * {@code namespace:path}, or {@code minecraft:path} without a namespace, as {@code parse} reads it.
     *
     * @throws ResourceLocationException when the text is not a valid id
     */
    public static ResourceLocation parse(String text) {
        ResourceLocation id = ResourceLocation.tryParse(text);
        if (id == null) {
            int separator = text.indexOf(SEPARATOR);
            String path = separator >= 0 ? text.substring(separator + 1) : text;
            throw invalid(separator >= 1 ? text.substring(0, separator) : MINECRAFT, path);
        }
        return id;
    }

    /** Whether {@code path} is a valid id path ({@code ResourceLocation.isValidPath} is private on 1.20.1). */
    public static boolean isValidPath(String path) {
        for (int i = 0; i < path.length(); i++) {
            if (!ResourceLocation.validPathChar(path.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Whether {@code namespace} is a valid id namespace (private on 1.20.1, like {@link #isValidPath}). */
    public static boolean isValidNamespace(String namespace) {
        for (int i = 0; i < namespace.length(); i++) {
            char c = namespace.charAt(i);
            if (c != '_' && c != '-' && c != '.' && (c < 'a' || c > 'z') && (c < '0' || c > '9')) {
                return false;
            }
        }
        return true;
    }

    private static ResourceLocationException invalid(String namespace, String path) {
        String location = namespace + SEPARATOR + path;
        return new ResourceLocationException(isValidNamespace(namespace)
                ? "Non [a-z0-9/._-] character in path of location: " + location
                : "Non [a-z0-9_.-] character in namespace of location: " + location);
    }
}
