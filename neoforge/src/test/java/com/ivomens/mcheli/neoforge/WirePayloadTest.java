package com.ivomens.mcheli.neoforge;

import com.ivomens.mcheli.golden.MinecraftBootstrap;
import com.ivomens.mcheli.multiplay.net.TitleMessage;
import com.ivomens.mcheli.networking.Message;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.platform.NetworkHelper.PayloadSpec;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The payload adapter writes exactly the message codec's bytes and reads them back into the same message. */
class WirePayloadTest {

    @BeforeAll
    static void bootstrap() {
        MinecraftBootstrap.ensure();
    }

    @Test
    void writesTheMessageCodecsBytes() {
        TitleMessage message = new TitleMessage(Component.literal("Round two").withStyle(s -> s.withBold(true)), 60, 1);
        MessageType<TitleMessage> type = TitleMessage.TYPE;
        PayloadSpec<TitleMessage> spec = new PayloadSpec<>(type.id(), type.codec()::encode, type.codec()::decode,
                null, ignored -> { });
        CustomPacketPayload.Type<WirePayload> payloadType = new CustomPacketPayload.Type<>(type.id());
        StreamCodec<RegistryFriendlyByteBuf, WirePayload> codec = WirePayload.codec(payloadType, spec);

        RegistryFriendlyByteBuf direct = buffer();
        type.codec().encode(direct, message);
        RegistryFriendlyByteBuf adapted = buffer();
        codec.encode(adapted, new WirePayload(payloadType, message));
        assertArrayEquals(ByteBufUtil.getBytes(direct), ByteBufUtil.getBytes(adapted));

        WirePayload decoded = codec.decode(adapted);
        assertEquals(0, adapted.readableBytes());
        assertSame(payloadType, decoded.type());
        assertEquals(message, decoded.payload());
        assertEquals(type.id(), ((Message) decoded.payload()).payloadId());
    }

    private static RegistryFriendlyByteBuf buffer() {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }
}
