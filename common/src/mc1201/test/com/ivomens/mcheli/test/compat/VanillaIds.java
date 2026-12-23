package com.ivomens.mcheli.test.compat;

import net.minecraft.resources.ResourceLocation;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Vanilla's ways to build, read and check an id, the references of {@code IdsTest}.
 *
 * <p>Minecraft 1.20.1 has no factories: its public constructors {@code new ResourceLocation(namespace, path)} and
 * {@code new ResourceLocation(text)} build and read ids, with the same checks and messages as 1.21.1's
 * {@code fromNamespaceAndPath} and {@code parse}, and {@code minecraft:path} is
 * {@code new ResourceLocation("minecraft", path)}. Its {@code isValidPath} and {@code isValidNamespace} are private,
 * so they are called through a private lookup: the reference is still vanilla's own check, not a copy of it.
 */
public final class VanillaIds {

    private static final MethodHandle IS_VALID_PATH = check("isValidPath");
    private static final MethodHandle IS_VALID_NAMESPACE = check("isValidNamespace");

    private VanillaIds() {
    }

    /** {@code namespace:path}, refused with a {@code ResourceLocationException} when either part is invalid. */
    public static ResourceLocation fromNamespaceAndPath(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    /** {@code minecraft:path}. */
    public static ResourceLocation withDefaultNamespace(String path) {
        return new ResourceLocation(ResourceLocation.DEFAULT_NAMESPACE, path);
    }

    /** {@code namespace:path}, or {@code minecraft:path} without a namespace. */
    public static ResourceLocation parse(String text) {
        return new ResourceLocation(text);
    }

    public static boolean isValidPath(String path) {
        return invoke(IS_VALID_PATH, path);
    }

    public static boolean isValidNamespace(String namespace) {
        return invoke(IS_VALID_NAMESPACE, namespace);
    }

    private static MethodHandle check(String name) {
        try {
            return MethodHandles.privateLookupIn(ResourceLocation.class, MethodHandles.lookup())
                    .findStatic(ResourceLocation.class, name, MethodType.methodType(boolean.class, String.class));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("ResourceLocation." + name + "(String) not found", e);
        }
    }

    private static boolean invoke(MethodHandle check, String text) {
        try {
            return (boolean) check.invokeExact(text);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
