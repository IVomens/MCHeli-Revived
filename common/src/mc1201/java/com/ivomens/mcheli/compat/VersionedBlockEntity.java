package com.ivomens.mcheli.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * The mod's block entity base: saving and loading, whose vanilla methods differ between Minecraft versions,
 * passed on to methods of the mod's own; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.2). 1.21.1 has
 * {@code loadAdditional}/{@code saveAdditional} with the registries and {@code getUpdateTag(registries)};
 * 1.20.1 has {@code load}/{@code saveAdditional} on the tag alone and {@code getUpdateTag()}. The mod's
 * block entities save no registry values, so their methods get the tag alone.
 */
public abstract class VersionedBlockEntity extends BlockEntity {

    protected VersionedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public final void load(@NotNull CompoundTag tag) {
        super.load(tag);
        readData(tag);
    }

    @Override
    protected final void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        writeData(tag);
    }

    @Override
    public final @NotNull CompoundTag getUpdateTag() {
        return syncsData() ? saveWithoutMetadata() : super.getUpdateTag();
    }

    /** Reads what {@link #writeData} wrote. */
    protected abstract void readData(CompoundTag tag);

    /** Writes the block entity's own values into its saved tag. */
    protected abstract void writeData(CompoundTag tag);

    /**
     * True if the chunk data clients receive carries the saved values ({@link #writeData}), for block entities
     * whose screens or renderers show them; false (vanilla's choice) sends nothing.
     */
    protected boolean syncsData() {
        return false;
    }
}
