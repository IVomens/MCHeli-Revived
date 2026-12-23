package com.ivomens.mcheli.util;

import com.ivomens.mcheli.test.compat.VanillaIds;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link Ids} accepts, builds and refuses exactly what the 1.21 factories it replaces do, with the same message, and
 * what 1.20.1's constructors do on 1.20.1 ({@link VanillaIds}).
 */
class IdsTest {

    private static final List<String> PARTS = List.of("mcheli", "minecraft", "a", "", "textures/gui/gui.png",
            "my_mod-2.0", "UPPER", "spa ce", "dir/../x", "x|y", "a:b", "ns.with.dots", "é", "_", "-", ".", "/");
    private static final List<String> TEXTS = List.of("mcheli:hud/plane", "plains", ":plains", "minecraft:",
            "", ":", "::", "a:b:c", "Mcheli:x", "mcheli:X", "mcheli:a b", "bad ns:path", "a/b:c", "x|y:z",
            "sounds/ogg", "mcheli:sounds/../x");

    @Test
    void ofBuildsAndRefusesLikeFromNamespaceAndPath() {
        for (String namespace : PARTS) {
            for (String path : PARTS) {
                same(() -> VanillaIds.fromNamespaceAndPath(namespace, path), () -> Ids.of(namespace, path));
            }
            same(() -> VanillaIds.fromNamespaceAndPath(Ids.MOD_ID, namespace), () -> Ids.of(namespace));
            same(() -> VanillaIds.withDefaultNamespace(namespace), () -> Ids.vanilla(namespace));
        }
    }

    @Test
    void parseReadsAndRefusesLikeParse() {
        for (String text : TEXTS) {
            same(() -> VanillaIds.parse(text), () -> Ids.parse(text));
        }
        for (String namespace : PARTS) {
            for (String path : PARTS) {
                String text = namespace + ":" + path;
                same(() -> VanillaIds.parse(text), () -> Ids.parse(text));
            }
        }
    }

    @Test
    void validityChecksAgreeWithVanilla() {
        for (String part : PARTS) {
            assertEquals(VanillaIds.isValidPath(part), Ids.isValidPath(part), part);
            assertEquals(VanillaIds.isValidNamespace(part), Ids.isValidNamespace(part), part);
        }
        for (char c = 0; c < 256; c++) {
            String text = String.valueOf(c);
            assertEquals(VanillaIds.isValidPath(text), Ids.isValidPath(text), text);
            assertEquals(VanillaIds.isValidNamespace(text), Ids.isValidNamespace(text), text);
        }
    }

    private static void same(Supplier<ResourceLocation> vanilla, Supplier<ResourceLocation> ours) {
        ResourceLocation expected;
        try {
            expected = vanilla.get();
        } catch (ResourceLocationException refused) {
            ResourceLocationException thrown = assertThrows(ResourceLocationException.class, ours::get);
            assertEquals(refused.getMessage(), thrown.getMessage());
            return;
        }
        assertEquals(expected, ours.get());
    }
}
