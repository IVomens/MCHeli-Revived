package com.ivomens.mcheli.compat.client;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/**
 * Ids of baked models.
 *
 * <p>Minecraft 1.20.1: {@link ModelResourceLocation} is a resource location with a variant string; the inventory
 * variant is the string {@code inventory}.
 */
public final class ModelIds {

    private static final String INVENTORY_VARIANT = "inventory";

    private ModelIds() {
    }

    /** The inventory model of the item with this id. */
    public static ModelResourceLocation inventory(ResourceLocation item) {
        return new ModelResourceLocation(item, INVENTORY_VARIANT);
    }

    /** Whether the model id is an item's inventory model. */
    public static boolean isInventory(ModelResourceLocation model) {
        return INVENTORY_VARIANT.equals(model.getVariant());
    }

    /** The id of the item or block whose model this is, without the variant. */
    public static ResourceLocation baseId(ModelResourceLocation model) {
        return ResourceLocation.tryBuild(model.getNamespace(), model.getPath());
    }
}
