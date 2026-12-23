package com.ivomens.mcheli.gametest.compat;

import com.ivomens.mcheli.util.Ids;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Recipes the game tests build by hand; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.8). A recipe carries no
 * id on 1.21.1 (its holder does); on 1.20.1 the constructor takes one, which these tests never read.
 */
public final class TestRecipes {

    private TestRecipes() {
    }

    /** An ungrouped shapeless recipe of the misc category. */
    public static ShapelessRecipe shapeless(ItemStack result, NonNullList<Ingredient> ingredients) {
        return new ShapelessRecipe(Ids.of("gametest_recipe"), "", CraftingBookCategory.MISC, result, ingredients);
    }
}
