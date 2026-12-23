package com.ivomens.mcheli.compat;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Function;

/**
 * A special crafting recipe: its JSON names only its type and category, and the mod decides from the grid's items
 * whether it matches and what it makes. 1.21.1 hands {@code matches} and {@code assemble} a {@code CraftingInput}
 * (and {@code assemble} a {@code HolderLookup.Provider}) and builds the recipe from its category alone; 1.20.1 hands
 * them a {@code CraftingContainer} (and a {@code RegistryAccess}) and builds the recipe with its id. Subclasses
 * implement {@link #matchesGrid} and {@link #assembleGrid} on the grid's items, in slot order, and are built from a
 * {@link Key}; {@link #serializer} makes the serializer, which reads and writes the same data on both versions (the
 * category). This is the 1.20.1 half.
 */
public abstract class VersionedCustomRecipe extends CustomRecipe {

    protected VersionedCustomRecipe(Key key) {
        super(key.id, key.category);
    }

    /** The serializer of a special recipe: {@code {"type": ..., "category": ...}}, the category on the wire. */
    public static <T extends VersionedCustomRecipe> RecipeSerializer<T> serializer(Function<Key, T> factory) {
        return new SimpleCraftingRecipeSerializer<>((id, category) -> factory.apply(new Key(id, category)));
    }

    /** Whether the grid's items, in slot order (empty stacks included), make this recipe. */
    protected abstract boolean matchesGrid(List<ItemStack> grid, Level level);

    /** What the grid's items, in slot order (empty stacks included), make. */
    protected abstract ItemStack assembleGrid(List<ItemStack> grid);

    @Override
    public final boolean matches(@NotNull CraftingContainer container, @NotNull Level level) {
        return this.matchesGrid(container.getItems(), level);
    }

    @Override
    public final @NotNull ItemStack assemble(@NotNull CraftingContainer container, @NotNull RegistryAccess registries) {
        return this.assembleGrid(container.getItems());
    }

    /** What a recipe is built from: its category (and on 1.20.1 its id). Only the serializer makes one. */
    public static final class Key {

        private final ResourceLocation id;
        private final CraftingBookCategory category;

        Key(ResourceLocation id, CraftingBookCategory category) {
            this.id = id;
            this.category = category;
        }

        public CraftingBookCategory category() {
            return this.category;
        }
    }
}
