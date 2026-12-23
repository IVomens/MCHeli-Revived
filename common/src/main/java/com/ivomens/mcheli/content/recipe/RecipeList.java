package com.ivomens.mcheli.content.recipe;

import com.ivomens.mcheli.compat.RecipeRef;

/** A list of recipes shown on one page of the drafting table. */
public interface RecipeList {

    int getRecipeListSize();

    RecipeRef getRecipe(int index);
}
