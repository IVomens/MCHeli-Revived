package com.ivomens.mcheli.compat.client;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.ConstantFloat;

/**
 * Sound file entries made at run time, for sound events that no {@code sounds.json} declares.
 *
 * <p>Minecraft 1.20.1: a sound names its file with the string form of its location.
 */
public final class SoundFiles {

    private SoundFiles() {
    }

    /** A sound file entry with a fixed volume and pitch, not preloaded. */
    public static Sound file(ResourceLocation file, float volume, float pitch, int weight, boolean stream,
                             int attenuationDistance) {
        return new Sound(file.toString(), ConstantFloat.of(volume), ConstantFloat.of(pitch), weight, Sound.Type.FILE,
                stream, false, attenuationDistance);
    }
}
