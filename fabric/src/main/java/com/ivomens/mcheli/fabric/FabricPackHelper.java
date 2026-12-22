package com.ivomens.mcheli.fabric;

import com.google.common.collect.MapMaker;
import com.ivomens.mcheli.datalayout.TagConvention;
import com.ivomens.mcheli.platform.PackHelper;

import java.util.Collections;
import java.util.Set;

/**
 * Vanilla pack metadata has no "hidden" flag. The metadata marked here is remembered (weakly, by identity),
 * and the pack mixins leave packs carrying it out of the same lists NeoForge leaves hidden packs out
 * of: the saved pack lists, the pack selection screen and {@code /datapack list enabled}.
 */
public class FabricPackHelper implements PackHelper {

    private static final Set<Object> HIDDEN = Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());

    @Override
    public <T> T hidden(T metadata) {
        HIDDEN.add(metadata);
        return metadata;
    }

    @Override
    public TagConvention tagConvention() {
        return TagConvention.FABRIC;
    }

    /** True for metadata marked by {@link #hidden}. */
    public static boolean isHidden(Object metadata) {
        return HIDDEN.contains(metadata);
    }
}
