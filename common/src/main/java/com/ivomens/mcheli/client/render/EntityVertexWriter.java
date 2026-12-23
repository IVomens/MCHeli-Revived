package com.ivomens.mcheli.client.render;

import com.ivomens.mcheli.compat.client.BulkVertices;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.nio.ByteOrder;

/**
 * Writes baked model data into a vanilla {@link BufferBuilder} as one block: the space for every
 * vertex is reserved at once and filled with plain memory writes, instead of one
 * {@code addVertex} call (with its per-vertex bookkeeping) per vertex.
 * <p>
 * The bytes are the ones the builder writes for one {@link DefaultVertexFormat#NEW_ENTITY} vertex
 * at a time, computed the same way, so the image is the same. The only difference is the unused
 * padding byte after the normal, which vanilla leaves as it was and this writes as zero. How the
 * space is taken from the builder differs between Minecraft versions ({@link BulkVertices}).
 * <p>
 * It only takes over a builder it fully understands: exactly {@code BufferBuilder} (not a subclass
 * or a wrapper such as an outline or decal consumer), building quads in the {@code NEW_ENTITY}
 * format with no vertex left half-written, on a little-endian machine. Shader mods that extend the
 * entity format (Iris) give the builder another format, so their buffers keep the per-vertex path
 * and get every attribute they add. {@code -Dmcheli.render.bulkVertices=false} switches it off, and
 * {@code -Dmcheli.render.meshBlocks=false} only the cache of finished blocks.
 */
final class EntityVertexWriter {

    private static final boolean ENABLED = !"false".equals(System.getProperty("mcheli.render.bulkVertices"))
            && ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
    private static final boolean CACHE_ENABLED = !"false".equals(System.getProperty("mcheli.render.meshBlocks"));
    private static final int VERTEX_SIZE = VertexTransform.VERTEX_SIZE;
    /** Render thread only, like everything that draws through {@link LegacyGL}. */
    private static final VertexTransform TRANSFORM = new VertexTransform();
    private static final MeshBlockCache BLOCKS = new MeshBlockCache();

    private EntityVertexWriter() {
    }

    /** Whether {@link #write} can fill this consumer. */
    static boolean accepts(VertexConsumer consumer) {
        return ENABLED && BulkVertices.accepts(consumer);
    }

    /**
     * Writes baked vertices through a pose, as {@code BakedEmitter} would one by one: from the
     * {@link MeshBlockCache} when the mesh was drawn the same way before, else computed. The
     * consumer must have passed {@link #accepts}.
     */
    static void write(VertexConsumer consumer, float[] data, int firstVertex, int vertexCount, Matrix4f position,
                      Matrix3f normal, boolean renormalize, int argb, int overlay, int light) {
        long pointer = BulkVertices.reserve(consumer, vertexCount, VERTEX_SIZE);
        VertexTransform transform = TRANSFORM;
        transform.set(position, normal, renormalize, argb, overlay, light);
        if (vertexCount >= MeshBlockCache.MIN_VERTICES && CACHE_ENABLED
                && BLOCKS.write(pointer, data, firstVertex, vertexCount, transform)) {
            return;
        }
        transform.fill(pointer, data, firstVertex, vertexCount, null);
    }

    /** Frees the cached blocks, for when the models they were made of are gone. */
    static void clearCache() {
        BLOCKS.clear();
    }
}
