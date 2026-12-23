package com.ivomens.mcheli.forge.mixin;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The client render properties Forge 1.20.1 keeps on each item ({@code Item.renderProperties}, set by
 * {@code Item.initializeClient}). NeoForge 1.21.1 registers them per item from a client event
 * ({@code RegisterClientExtensionsEvent}); MCHeli's items live in the shared code, which cannot override a Forge
 * method, so the Forge client setup sets the field of each item with a custom renderer through this accessor.
 */
@Mixin(Item.class)
public interface ItemAccessor {

    /** {@code renderProperties} is Forge's own field, so it has no SRG name to remap to. */
    @Accessor(value = "renderProperties", remap = false)
    void mcheli$setRenderProperties(Object properties);
}
