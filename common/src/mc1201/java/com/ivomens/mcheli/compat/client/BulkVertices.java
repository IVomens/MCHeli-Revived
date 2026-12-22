package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.lwjgl.system.MemoryUtil;

/**
 * Room for many vertices at once in a vanilla {@link BufferBuilder}, for the block writer of baked meshes
 * ({@code EntityVertexWriter}) and the vertex blocks it keeps. 1.21.1's builder writes through a
 * {@code ByteBufferBuilder} and keeps a pointer to the last vertex and a count of elements still to fill; 1.20.1's
 * writes into a direct {@code ByteBuffer} at {@code nextElementByte} with a per-element state machine
 * ({@code elementIndex}) and keeps room for one more vertex after every vertex it ends. The vertex bytes are the
 * same, the bookkeeping is not, so taking over a builder is written per version (the access transformer opens the
 * fields). This is the 1.20.1 half: it leaves the builder as {@code endVertex} would after the last reserved vertex.
 */
public final class BulkVertices {

    private BulkVertices() {
    }

    /**
     * Whether {@link #reserve} can take over the consumer: exactly a vanilla {@code BufferBuilder} (not a subclass
     * or a wrapper such as an outline or decal consumer), building {@code NEW_ENTITY} quads, with no vertex left
     * half-written.
     */
    public static boolean accepts(VertexConsumer consumer) {
        return consumer.getClass() == BufferBuilder.class && accepts((BufferBuilder) consumer);
    }

    private static boolean accepts(BufferBuilder builder) {
        return builder.building
                && builder.format == DefaultVertexFormat.NEW_ENTITY
                && builder.mode == VertexFormat.Mode.QUADS
                && builder.elementIndex == 0
                && !builder.defaultColorSet;
    }

    /**
     * Adds {@code count} vertices of {@code vertexSize} bytes at the end of a builder that {@link #accepts} and
     * returns the address of the first, for the caller to fill completely before the builder is used again.
     */
    public static long reserve(VertexConsumer consumer, int count, int vertexSize) {
        BufferBuilder builder = (BufferBuilder) consumer;
        int bytes = count * vertexSize;
        // the room for the vertex after these, which endVertex keeps and the next per-vertex write relies on
        builder.ensureCapacity(bytes + vertexSize);
        long first = MemoryUtil.memAddress0(builder.buffer) + builder.nextElementByte;
        builder.nextElementByte += bytes;
        builder.vertices += count;
        return first;
    }
}
