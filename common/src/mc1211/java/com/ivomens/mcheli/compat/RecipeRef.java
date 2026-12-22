package com.ivomens.mcheli.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.Optional;

/**
 * A loaded recipe and its id, as the drafting table lists it. 1.21.1's recipe manager hands out
 * {@code RecipeHolder}s, which keep the id beside the recipe; 1.20.1's hands out recipes that carry their id. This is
 * the 1.21.1 half: it holds the {@code RecipeHolder}.
 */
public final class RecipeRef {

    private final RecipeHolder<?> holder;

    private RecipeRef(RecipeHolder<?> holder) {
        this.holder = holder;
    }

    /** The loaded recipe with this id. */
    public static Optional<RecipeRef> byKey(RecipeManager recipes, ResourceLocation id) {
        return recipes.byKey(id).map(RecipeRef::new);
    }

    public ResourceLocation id() {
        return this.holder.id();
    }

    public Recipe<?> value() {
        return this.holder.value();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RecipeRef ref && this.holder.equals(ref.holder);
    }

    @Override
    public int hashCode() {
        return this.holder.hashCode();
    }

    @Override
    public String toString() {
        return this.holder.toString();
    }
}
