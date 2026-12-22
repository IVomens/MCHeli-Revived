package com.ivomens.mcheli.equipment.rangefinder;

import com.ivomens.mcheli.compat.VersionedCustomRecipe;
import com.ivomens.mcheli.platform.Services;
import com.ivomens.mcheli.registry.McheliItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Supplier;

/** Recharges a used rangefinder with one redstone dust. */
public class RangeFinderRechargeRecipe extends VersionedCustomRecipe {

    public static final Supplier<RecipeSerializer<RangeFinderRechargeRecipe>> SERIALIZER =
            Services.REGISTRY.register(Registries.RECIPE_SERIALIZER, "charge_power_range_finder",
                    () -> VersionedCustomRecipe.serializer(RangeFinderRechargeRecipe::new));

    /** Loading the class registers the serializer. */
    public static void register() {
    }

    public RangeFinderRechargeRecipe(Key key) {
        super(key);
    }

    /** Exactly one used range finder and one redstone dust, nothing else. */
    @Override
    protected boolean matchesGrid(List<ItemStack> grid, @NotNull Level level) {
        int rangeFinders = 0;
        int redstone = 0;
        for (ItemStack stack : grid) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof RangeFinderItem) {
                if (stack.getDamageValue() == 0 || ++rangeFinders > 1) {
                    return false;
                }
            } else if (!stack.is(Items.REDSTONE) || ++redstone > 1) {
                return false;
            }
        }
        return rangeFinders == 1 && redstone == 1;
    }

    @Override
    protected @NotNull ItemStack assembleGrid(List<ItemStack> grid) {
        return new ItemStack(McheliItems.RANGEFINDER.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }
}
