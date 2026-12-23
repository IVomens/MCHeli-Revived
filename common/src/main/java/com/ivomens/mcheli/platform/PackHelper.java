package com.ivomens.mcheli.platform;

import com.ivomens.mcheli.datalayout.TagConvention;

/** What the loader adds to the packs the mod makes, and how it names the common tags. */
public interface PackHelper {

    /**
     * The metadata of a built-in pack the mod makes ({@code compat.Packs#hidden}: {@code Pack.Metadata} on 1.21,
     * {@code Pack.Info} on 1.20.1), marked hidden from the pack selection screen and the saved pack list where the
     * loader supports that. Returns the same metadata or a hidden copy of it.
     */
    <T> T hidden(T metadata);

    /**
     * How this loader names the common tags in the older data layout of pack format 15
     * ({@code datalayout.DataDowngrade}); only the versions that read that layout ask.
     */
    TagConvention tagConvention();
}
