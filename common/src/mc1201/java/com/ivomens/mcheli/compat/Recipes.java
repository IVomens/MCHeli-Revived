package com.ivomens.mcheli.compat;

import com.google.gson.JsonElement;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Recipe JSON: 1.21.1 writes ingredients with a codec, 1.20.1 with {@code Ingredient.toJson}. This is the
 * 1.20.1 half; it refuses empty ingredients as 1.21.1's codec does.
 */
public final class Recipes {

    private Recipes() {
    }

    /**
     * An ingredient as recipe JSON ({@code {"item": ...}}, {@code {"tag": ...}} or a list of them).
     *
     * @throws IllegalArgumentException for an empty ingredient
     */
    public static JsonElement ingredientJson(Ingredient ingredient) {
        if (ingredient.isEmpty()) {
            throw new IllegalArgumentException("Item array cannot be empty, at least one item must be defined");
        }
        return ingredient.toJson();
    }
}
