package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.EntityDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Forge's persistent data, saved under {@code ForgeData} in the entity's NBT (NeoForge 1.21.1 saves the same
 * compound under {@code NeoForgeData}; each loader keeps its own key, as other mods of that loader expect).
 */
public class ForgeEntityDataHelper implements EntityDataHelper {

    @Override
    public CompoundTag getPersistentData(Entity entity) {
        return entity.getPersistentData();
    }
}
