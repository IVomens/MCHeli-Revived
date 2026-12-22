package com.ivomens.mcheli.platform;

import net.minecraft.resources.ResourceLocation;

/**
 * What the loader's networking sends and receives for MCHeli: one message, named by the id of its type. The
 * loader binds the id to its own channel and frames the message there with the codec of the id's
 * {@link NetworkHelper.PayloadSpec}, so nothing here names the networking types of a Minecraft version.
 */
public interface Payload {

    /** The id of the payload's type, the one its {@link NetworkHelper.PayloadSpec} was registered with. */
    ResourceLocation payloadId();
}
