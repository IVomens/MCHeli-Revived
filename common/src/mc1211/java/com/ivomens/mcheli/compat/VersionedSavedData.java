package com.ivomens.mcheli.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The mod's base for data saved per level in {@code data/<name>.dat}; this is the 1.21.1 half
 * (docs/PORT_1_20_1.md §5.2). 1.21.1 saves with the registries and finds the data through a
 * {@code SavedData.Factory}; 1.20.1 saves the tag alone and takes the load and create functions directly.
 * The file format is the same: the mod's stores save no registry values.
 */
public abstract class VersionedSavedData extends SavedData {

    @Override
    public final @NotNull CompoundTag save(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        return write(tag);
    }

    /** Writes the data into {@code tag} and returns it. */
    protected abstract CompoundTag write(CompoundTag tag);

    /** One kind of saved data: its file name and how to create and load it. */
    public static final class Type<T extends VersionedSavedData> {

        private final String name;
        private final SavedData.Factory<T> factory;

        /**
         * @param name   the file name in the level's {@code data} folder, without {@code .dat}
         * @param create makes the data of a level that has none saved
         * @param load   reads the saved tag
         */
        public Type(String name, Supplier<T> create, Function<CompoundTag, T> load) {
            this.name = name;
            this.factory = new SavedData.Factory<>(create, (tag, registries) -> load.apply(tag), null);
        }

        /** The level's data, loaded or created on first use. */
        public T get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(this.factory, this.name);
        }
    }
}
