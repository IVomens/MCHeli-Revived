package com.ivomens.mcheli.networking;

import com.ivomens.mcheli.platform.Payload;
import net.minecraft.resources.ResourceLocation;

/**
 * A network message: an immutable record that travels in one direction only. Implement
 * {@link ServerboundMessage} or {@link ClientboundMessage}, never this interface directly.
 */
public interface Message extends Payload {

    /** The type the message was declared with, usually a {@code TYPE} constant on the record. */
    MessageType<?> messageType();

    @Override
    default ResourceLocation payloadId() {
        return messageType().id();
    }
}
