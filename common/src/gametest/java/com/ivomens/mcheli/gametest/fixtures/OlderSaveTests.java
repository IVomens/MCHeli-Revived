package com.ivomens.mcheli.gametest.fixtures;

import com.ivomens.mcheli.aircraft.AircraftEntity;
import com.ivomens.mcheli.compat.StackData;
import com.ivomens.mcheli.entity.ItemSlots;
import com.ivomens.mcheli.gametest.golden.GoldenMode;
import com.ivomens.mcheli.world.uavstation.UavPairingDeviceItem;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A vehicle saved on Minecraft 1.20.1 loads on every version with the items of its inventories: their stacks are
 * in 1.20.1's layout ({@code {Slot, id, Count: byte, tag}}), which vanilla's data fixer does not upgrade in the
 * mod's inventories. Vanilla's data in the old {@code tag} (damage, name) and the mod's own stack data must
 * survive, and the vehicle saves its stacks again in the running version's layout.
 */
public final class OlderSaveTests {

    private static final String BATCH = "mcheli_fixtures";
    private static final String FIXTURE = "older/ch47.trunk.1.20.1.snbt";
    private static final String TRUNK = "helicopter/ch47.trunk.snbt";

    private OlderSaveTests() {
    }

    public static List<TestFunction> olderSaves() {
        List<TestFunction> tests = new ArrayList<>();
        if (System.getProperty("mcheli.stress", "").isEmpty()) {
            tests.add(new TestFunction(BATCH, "fixtures_older_inventory", "mcheli:empty", 20, 0, true,
                    OlderSaveTests::inventoryFrom1201));
        }
        return tests;
    }

    private static void inventoryFrom1201(GameTestHelper helper) {
        CompoundTag saved = readFixture(GoldenMode.fixtureDir().resolve(FIXTURE));
        if (!(EntityType.create(saved, helper.getLevel()).orElse(null) instanceof AircraftEntity loaded)) {
            throw new GameTestAssertException(FIXTURE + " does not load as a vehicle");
        }
        try {
            ItemSlots items = loaded.getInventory();
            ItemStack ingots = items.getStackInSlot(1);
            expect(ingots.is(Items.IRON_INGOT) && ingots.getCount() == 17, "slot 1 holds " + ingots);
            ItemStack fuel = items.getStackInSlot(2);
            expect(fuel.getCount() == 1 && fuel.getDamageValue() == 300, "slot 2 holds " + fuel + " damaged "
                    + fuel.getDamageValue());
            ItemStack device = items.getStackInSlot(3);
            expect(device.getItem() instanceof UavPairingDeviceItem, "slot 3 holds " + device);
            expect("Paired".equals(device.getHoverName().getString()), "slot 3 lost its name: "
                    + device.getHoverName().getString());
            expect(StackData.hasTag(device) && new UUID(0x0000000100000002L, 0x0000000300000004L)
                    .equals(StackData.getTag(device).getUUID(UavPairingDeviceItem.NBT_BOUND_UAV)),
                    "slot 3 lost the mod's stack data: " + (StackData.hasTag(device) ? StackData.getTag(device) : "none"));
            CompoundTag resaved = items.save(helper.getLevel().registryAccess());
            ListTag list = resaved.getList("Items", Tag.TAG_COMPOUND);
            expect(list.size() == 3, "saved again with " + list.size() + " stacks");
            // the running version's own save of the same stack, committed as the trunk fixture
            CompoundTag current = readFixture(GoldenMode.fixture(TRUNK)).getCompound("items")
                    .getList("Items", Tag.TAG_COMPOUND).getCompound(0);
            expect(list.getCompound(0).equals(current), "saved again as " + list.getCompound(0) + ", not as " + current);
        } finally {
            loaded.discard();
        }
        helper.succeed();
    }

    private static CompoundTag readFixture(Path file) {
        try {
            return SnbtFiles.read(file);
        } catch (IOException e) {
            throw new GameTestAssertException(file + " unreadable: " + e);
        }
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(FIXTURE + ": " + message);
        }
    }
}
