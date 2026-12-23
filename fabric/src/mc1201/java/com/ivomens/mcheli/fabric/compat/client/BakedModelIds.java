package com.ivomens.mcheli.fabric.compat.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.resources.model.ModelResourceLocation;

import javax.annotation.Nullable;

/**
 * The id of a model Fabric's model loading API has just baked, when it is a top-level model (an item's inventory
 * model or a block state's): 1.21.1's API names it apart ({@code topLevelId}, null for other models), 1.20.1's
 * passes one id, which is a {@link ModelResourceLocation} exactly for the top-level models. This is the 1.20.1 half.
 */
public final class BakedModelIds {

    private BakedModelIds() {
    }

    @Nullable
    public static ModelResourceLocation topLevel(ModelModifier.AfterBake.Context context) {
        return context.id() instanceof ModelResourceLocation model ? model : null;
    }
}
