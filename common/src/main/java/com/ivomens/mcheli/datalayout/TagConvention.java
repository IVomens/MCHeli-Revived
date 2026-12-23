package com.ivomens.mcheli.datalayout;

/**
 * How a loader names the common tags (the cross-mod material tags such as iron ingots) in the data layout of pack
 * format 15. The newer layout, which our resources are written in, names them {@code c:<kind>/<material>}
 * ({@code c:ingots/iron}) on every loader; before, each loader family had its own names.
 */
public enum TagConvention {

    /** Forge and its NeoForge fork: {@code forge:<kind>/<material>} ({@code forge:ingots/iron}). */
    FORGE,

    /** Fabric's conventional tags: {@code c:<material>_<kind>} ({@code c:iron_ingots}). */
    FABRIC
}
