package com.ivomens.mcheli.util;

import com.ivomens.mcheli.compat.Enchantments;
import com.ivomens.mcheli.compat.VersionedItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Base item of the mod: not enchantable unless a subclass says otherwise. */
public class McheliItem extends VersionedItem {

    /** The legacy numeric id is ignored; ids come from the registry. */
    public McheliItem(int id, Item.Properties properties) {
        super(properties);
    }

    public McheliItem(Item.Properties properties) {
        super(properties);
    }

    /** An item that adds {@code attackDamage} to the holder's attack damage while held in the main hand. */
    public McheliItem(Item.Properties properties, double attackDamage) {
        super(properties, attackDamage);
    }

    /** Whether the enchantment can be put on the stack (anvil, books). None by default. */
    protected boolean takesEnchantment(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    /** Whether the enchanting table offers the enchantment for the stack. None by default. */
    protected boolean offersEnchantment(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    // The methods below override the loaders' item hooks (NeoForge's on 1.21.1, Forge's on 1.20.1). They have no
    // @Override, so the common code compiles against plain vanilla; another loader never calls them.
    // They are final: items decide through takesEnchantment and offersEnchantment. (Fabric has no such hooks.)

    /** NeoForge 1.21.1: anvil, books and commands. */
    public final boolean supportsEnchantment(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        return takesEnchantment(stack, enchantment.value());
    }

    /** NeoForge 1.21.1: the enchanting table. */
    public final boolean isPrimaryItemFor(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        return offersEnchantment(stack, enchantment.value());
    }

    /** Forge 1.20.1: the enchanting table. */
    public final boolean canApplyAtEnchantingTable(@NotNull ItemStack stack, @NotNull Enchantment enchantment) {
        return offersEnchantment(stack, enchantment);
    }

    /**
     * Both loaders: whether the anvil may put an enchanted book on the stack. Refused when the stack takes none
     * of the book's enchantments, which is where 1.21.1's anvil ends up anyway; on 1.20.1 this is the only
     * check, as its anvil asks the enchantments' categories for the rest.
     */
    public final boolean isBookEnchantable(@NotNull ItemStack stack, @NotNull ItemStack book) {
        List<Enchantment> enchantments = Enchantments.stored(book);
        if (enchantments.isEmpty()) {
            return true;
        }
        for (Enchantment enchantment : enchantments) {
            if (takesEnchantment(stack, enchantment)) {
                return true;
            }
        }
        return false;
    }
}
