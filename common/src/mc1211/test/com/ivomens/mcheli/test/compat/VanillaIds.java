package com.ivomens.mcheli.test.compat;

import net.minecraft.resources.ResourceLocation;

/**
 * Vanilla's ways to build, read and check an id, the references of {@code IdsTest}.
 *
 * <p>Minecraft 1.21.1: the factories {@code Ids} stands in for ({@code fromNamespaceAndPath}, {@code parse},
 * {@code withDefaultNamespace}) and the public checks {@code isValidPath} and {@code isValidNamespace}.
 */
public final class VanillaIds {

    private VanillaIds() {
    }

    /** {@code namespace:path}, refused with a {@code ResourceLocationException} when either part is invalid. */
    public static ResourceLocation fromNamespaceAndPath(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    /** {@code minecraft:path}. */
    public static ResourceLocation withDefaultNamespace(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    /** {@code namespace:path}, or {@code minecraft:path} without a namespace. */
    public static ResourceLocation parse(String text) {
        return ResourceLocation.parse(text);
    }

    public static boolean isValidPath(String path) {
        return ResourceLocation.isValidPath(path);
    }

    public static boolean isValidNamespace(String namespace) {
        return ResourceLocation.isValidNamespace(namespace);
    }
}
