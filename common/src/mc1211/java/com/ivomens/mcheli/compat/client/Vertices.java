package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;

/**
 * Immediate-mode vertices, one call per vertex, for {@code LegacyGL}, {@code ScreenCanvas} and {@code BakedEmitter}'s
 * per-vertex path. 1.21.1 writes a vertex with the chain {@code addVertex(...).setColor(...).setUv(...)...} and ends
 * it implicitly, and its {@code Tesselator.begin} returns a fresh builder whose {@code build()} gives a
 * {@code MeshData}; 1.20.1 writes {@code vertex(...).color(...).uv(...)...endVertex()} into the tesselator's one
 * builder and ends it into a {@code RenderedBuffer}. This is the 1.21.1 half, which makes the calls the code made
 * before the seam existed.
 * <p>
 * Every method writes the same bytes on both versions. Normals given with a pose go through
 * {@link Poses#transformNormal}, so they are renormalized exactly when 1.21.1 renormalizes them.
 */
public final class Vertices {

    private Vertices() {
    }

    /** A {@code POSITION_COLOR} vertex at a position already transformed. */
    public static void positionColor(VertexConsumer consumer, float x, float y, float z, int argb) {
        consumer.addVertex(x, y, z).setColor(argb);
    }

    /** A {@code POSITION_COLOR} vertex through a position matrix. */
    public static void positionColor(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, int argb) {
        consumer.addVertex(pose, x, y, z).setColor(argb);
    }

    /** A {@code POSITION_COLOR} vertex through a pose, with the colour as floats from 0 to 1. */
    public static void positionColor(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                     float red, float green, float blue, float alpha) {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha);
    }

    /** A {@code POSITION_TEX} vertex through a position matrix. */
    public static void positionTex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float u,
                                   float v) {
        consumer.addVertex(pose, x, y, z).setUv(u, v);
    }

    /** A {@code POSITION_COLOR_NORMAL} vertex (the line formats) through a pose. */
    public static void positionColorNormal(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                           float red, float green, float blue, float alpha,
                                           float normalX, float normalY, float normalZ) {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha).setNormal(pose, normalX, normalY, normalZ);
    }

    /** A {@code NEW_ENTITY} vertex through a pose. */
    public static void entity(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                              float red, float green, float blue, float alpha, float u, float v, int overlay, int light,
                              float normalX, float normalY, float normalZ) {
        consumer.addVertex(pose, x, y, z)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, normalX, normalY, normalZ);
    }

    /**
     * A {@code NEW_ENTITY} vertex already transformed, in one call that buffer builders write in one go: the hot
     * per-vertex path of {@code BakedEmitter}.
     */
    public static void entity(VertexConsumer consumer, float x, float y, float z, int argb, float u, float v,
                              int overlay, int light, float normalX, float normalY, float normalZ) {
        consumer.addVertex(x, y, z, argb, u, v, overlay, light, normalX, normalY, normalZ);
    }

    /** Renders a vanilla model part tinted by a packed {@code 0xAARRGGBB} colour. */
    public static void modelPart(ModelPart part, PoseStack pose, VertexConsumer consumer, int light, int overlay,
                                 int argb) {
        part.render(pose, consumer, light, overlay, argb);
    }

    /** Starts an immediate draw on the tesselator; {@link #draw} ends it. */
    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        return Tesselator.getInstance().begin(mode, format);
    }

    /** Ends an immediate draw from {@link #begin} and draws it with the current shader; an empty one draws nothing. */
    public static void draw(BufferBuilder buffer) {
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }
}
