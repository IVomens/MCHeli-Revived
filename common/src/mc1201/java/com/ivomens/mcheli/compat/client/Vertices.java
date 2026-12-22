package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Immediate-mode vertices, one call per vertex, for {@code LegacyGL}, {@code ScreenCanvas} and {@code BakedEmitter}'s
 * per-vertex path. 1.21.1 writes a vertex with the chain {@code addVertex(...).setColor(...).setUv(...)...} and ends
 * it implicitly, and its {@code Tesselator.begin} returns a fresh builder whose {@code build()} gives a
 * {@code MeshData}; 1.20.1 writes {@code vertex(...).color(...).uv(...)...endVertex()} into the tesselator's one
 * builder and ends it into a {@code RenderedBuffer}. This is the 1.20.1 half.
 * <p>
 * Every method writes the same bytes on both versions: positions are transformed as 1.21.1's
 * {@code addVertex(Matrix4f, ...)} does (without 1.20.1's allocation), a packed colour is passed to 1.20.1's float
 * calls as {@code c / 255}, which they turn back into the same byte, and normals given with a pose go through
 * {@link Poses#transformNormal}, so they are renormalized exactly when 1.21.1 renormalizes them. Render thread only.
 */
public final class Vertices {

    private static final float BYTE_MAX = 255.0F;
    private static final Vector3f POSITION = new Vector3f();
    private static final Vector3f NORMAL = new Vector3f();

    private Vertices() {
    }

    /** A {@code POSITION_COLOR} vertex at a position already transformed. */
    public static void positionColor(VertexConsumer consumer, float x, float y, float z, int argb) {
        consumer.vertex(x, y, z).color(argb).endVertex();
    }

    /** A {@code POSITION_COLOR} vertex through a position matrix. */
    public static void positionColor(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, int argb) {
        Vector3f p = pose.transformPosition(x, y, z, POSITION);
        consumer.vertex(p.x(), p.y(), p.z()).color(argb).endVertex();
    }

    /** A {@code POSITION_COLOR} vertex through a pose, with the colour as floats from 0 to 1. */
    public static void positionColor(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                     float red, float green, float blue, float alpha) {
        Vector3f p = pose.pose().transformPosition(x, y, z, POSITION);
        consumer.vertex(p.x(), p.y(), p.z()).color(red, green, blue, alpha).endVertex();
    }

    /** A {@code POSITION_TEX} vertex through a position matrix. */
    public static void positionTex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float u,
                                   float v) {
        Vector3f p = pose.transformPosition(x, y, z, POSITION);
        consumer.vertex(p.x(), p.y(), p.z()).uv(u, v).endVertex();
    }

    /** A {@code POSITION_COLOR_NORMAL} vertex (the line formats) through a pose. */
    public static void positionColorNormal(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                           float red, float green, float blue, float alpha,
                                           float normalX, float normalY, float normalZ) {
        Vector3f p = pose.pose().transformPosition(x, y, z, POSITION);
        Vector3f n = Poses.transformNormal(pose, normalX, normalY, normalZ, NORMAL);
        consumer.vertex(p.x(), p.y(), p.z()).color(red, green, blue, alpha).normal(n.x(), n.y(), n.z()).endVertex();
    }

    /** A {@code NEW_ENTITY} vertex through a pose. */
    public static void entity(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                              float red, float green, float blue, float alpha, float u, float v, int overlay, int light,
                              float normalX, float normalY, float normalZ) {
        Vector3f p = pose.pose().transformPosition(x, y, z, POSITION);
        Vector3f n = Poses.transformNormal(pose, normalX, normalY, normalZ, NORMAL);
        consumer.vertex(p.x(), p.y(), p.z(), red, green, blue, alpha, u, v, overlay, light, n.x(), n.y(), n.z());
    }

    /**
     * A {@code NEW_ENTITY} vertex already transformed, in one call that buffer builders write in one go: the hot
     * per-vertex path of {@code BakedEmitter}.
     */
    public static void entity(VertexConsumer consumer, float x, float y, float z, int argb, float u, float v,
                              int overlay, int light, float normalX, float normalY, float normalZ) {
        consumer.vertex(x, y, z, red(argb), green(argb), blue(argb), alpha(argb), u, v, overlay, light,
                normalX, normalY, normalZ);
    }

    /** Renders a vanilla model part tinted by a packed {@code 0xAARRGGBB} colour. */
    public static void modelPart(ModelPart part, PoseStack pose, VertexConsumer consumer, int light, int overlay,
                                 int argb) {
        part.render(pose, consumer, light, overlay, red(argb), green(argb), blue(argb), alpha(argb));
    }

    /** Starts an immediate draw on the tesselator; {@link #draw} ends it. */
    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(mode, format);
        return builder;
    }

    /** Ends an immediate draw from {@link #begin} and draws it with the current shader; an empty one draws nothing. */
    public static void draw(BufferBuilder buffer) {
        BufferBuilder.RenderedBuffer rendered = buffer.endOrDiscardIfEmpty();
        if (rendered != null) BufferUploader.drawWithShader(rendered);
    }

    private static float red(int argb) {
        return (argb >> 16 & 0xFF) / BYTE_MAX;
    }

    private static float green(int argb) {
        return (argb >> 8 & 0xFF) / BYTE_MAX;
    }

    private static float blue(int argb) {
        return (argb & 0xFF) / BYTE_MAX;
    }

    private static float alpha(int argb) {
        return (argb >>> 24) / BYTE_MAX;
    }
}
