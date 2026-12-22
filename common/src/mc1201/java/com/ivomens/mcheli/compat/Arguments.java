package com.ivomens.mcheli.compat;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.ComponentArgument;

/**
 * Command argument types whose factories differ between the versions.
 *
 * <p>Minecraft 1.20.1: a text component argument needs no registries; the build context is not used.
 */
public final class Arguments {

    private Arguments() {
    }

    /** A JSON text component argument. */
    public static ComponentArgument textComponent(CommandBuildContext context) {
        return ComponentArgument.textComponent();
    }
}
