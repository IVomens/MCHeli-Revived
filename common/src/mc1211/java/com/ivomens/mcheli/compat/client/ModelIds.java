package com.ivomens.mcheli.compat.client;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/**
 * Ids of baked models.
 *
 * <p>Minecraft 1.21.1: {@link ModelResourceLocation} is a record of an id and a variant, with a factory for the
 * inventory variant.
 */
public final class ModelIds {

    private ModelIds() {
    }

    /** The inventory model of the item with this id. */
    public static ModelResourceLocation inventory(ResourceLocation item) {
        return ModelResourceLocation.inventory(item);
    }

    /** Whether the model id is an item's inventory model. */
    public static boolean isInventory(ModelResourceLocation model) {
        return ModelResourceLocation.INVENTORY_VARIANT.equals(model.variant());
    }

    /** The id of the item or block whose model this is, without the variant. */
    public static ResourceLocation baseId(ModelResourceLocation model) {
        return model.id();
    }
}
