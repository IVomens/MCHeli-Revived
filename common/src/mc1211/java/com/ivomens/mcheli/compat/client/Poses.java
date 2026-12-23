package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;

/**
 * The normal matrix of a {@link PoseStack} and when normals are renormalized. 1.21.1's pose stack keeps the inverse
 * scale in the normal matrix, marks the pose's normals untrusted after a non-uniform scale (or a matrix that is not
 * orthonormal) and renormalizes them in {@code Pose.transformNormal}; 1.20.1 scales the normal matrix by the inverse
 * scale divided by its cube root, has no flag and never renormalizes. This is the 1.21.1 half, which leaves it to
 * the pose stack; the 1.20.1 half reproduces it, so the mod's models are lit the same on both versions.
 * <p>
 * Use {@link #scale} for every scale of a pose the mod draws through {@code LegacyGL}. Poses that vanilla renderers
 * draw with their own vertices (a vanilla model) keep vanilla's scale, which is what those renderers expect.
 */
public final class Poses {

    /** Probe for {@link #renormalizes}; render thread only. */
    private static final Vector3f PROBE = new Vector3f();

    private Poses() {
    }

    /** Scales the current pose: {@code PoseStack.scale}, with 1.21.1's normal matrix. */
    public static void scale(PoseStack stack, float x, float y, float z) {
        stack.scale(x, y, z);
    }

    /** Transforms a normal through the pose's normal matrix, renormalized when {@link #renormalizes} says so. */
    public static Vector3f transformNormal(PoseStack.Pose pose, float x, float y, float z, Vector3f destination) {
        return pose.transformNormal(x, y, z, destination);
    }

    /**
     * Whether normals transformed through this pose are renormalized. The pose stack's flag for that is not public,
     * but a trusted normal matrix is orthonormal and keeps a probe's length of 2, while an untrusted one
     * renormalizes it to 1.
     */
    public static boolean renormalizes(PoseStack.Pose pose) {
        return pose.transformNormal(2.0F, 0.0F, 0.0F, PROBE).lengthSquared() < 2.0F;
    }
}
