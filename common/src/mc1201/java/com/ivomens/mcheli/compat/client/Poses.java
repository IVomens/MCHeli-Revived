package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * The normal matrix of a {@link PoseStack} and when normals are renormalized. 1.21.1's pose stack keeps the inverse
 * scale in the normal matrix, marks the pose's normals untrusted after a non-uniform scale (or a matrix that is not
 * orthonormal) and renormalizes them in {@code Pose.transformNormal}; 1.20.1 scales the normal matrix by the inverse
 * scale divided by its cube root, has no flag and never renormalizes. This is the 1.20.1 half, which reproduces
 * 1.21.1: {@link #scale} writes 1.21.1's normal matrix (1.20.1's would turn a mirrored part's normals inside out),
 * and the normals of a pose are renormalized when its normal matrix is not orthonormal, which is when 1.21.1 no
 * longer trusts them. (A scale that is undone later leaves 1.21.1's flag set but the matrix orthonormal again;
 * normals of unit length come out the same either way.)
 * <p>
 * Use {@link #scale} for every scale of a pose the mod draws through {@code LegacyGL}. Poses that vanilla renderers
 * draw with their own vertices (a vanilla model) keep vanilla's scale, which is what those renderers expect.
 */
public final class Poses {

    /** How far the normal matrix times its transpose may be from the identity for it to count as orthonormal. */
    private static final float ORTHONORMAL_TOLERANCE = 1.0E-5F;

    private Poses() {
    }

    /** Scales the current pose: {@code PoseStack.scale}, with 1.21.1's normal matrix. */
    public static void scale(PoseStack stack, float x, float y, float z) {
        PoseStack.Pose pose = stack.last();
        pose.pose().scale(x, y, z);
        if (Math.abs(x) == Math.abs(y) && Math.abs(y) == Math.abs(z)) {
            if (x < 0.0F || y < 0.0F || z < 0.0F) {
                pose.normal().scale(Math.signum(x), Math.signum(y), Math.signum(z));
            }
        } else {
            pose.normal().scale(1.0F / x, 1.0F / y, 1.0F / z);
        }
    }

    /** Transforms a normal through the pose's normal matrix, renormalized when {@link #renormalizes} says so. */
    public static Vector3f transformNormal(PoseStack.Pose pose, float x, float y, float z, Vector3f destination) {
        Vector3f normal = pose.normal().transform(x, y, z, destination);
        return renormalizes(pose) ? normal.normalize() : normal;
    }

    /** Whether normals transformed through this pose are renormalized: its normal matrix is not orthonormal. */
    public static boolean renormalizes(PoseStack.Pose pose) {
        Matrix3f n = pose.normal();
        float xx = n.m00() * n.m00() + n.m01() * n.m01() + n.m02() * n.m02();
        float yy = n.m10() * n.m10() + n.m11() * n.m11() + n.m12() * n.m12();
        float zz = n.m20() * n.m20() + n.m21() * n.m21() + n.m22() * n.m22();
        float xy = n.m00() * n.m10() + n.m01() * n.m11() + n.m02() * n.m12();
        float xz = n.m00() * n.m20() + n.m01() * n.m21() + n.m02() * n.m22();
        float yz = n.m10() * n.m20() + n.m11() * n.m21() + n.m12() * n.m22();
        return Math.abs(xx - 1.0F) > ORTHONORMAL_TOLERANCE || Math.abs(yy - 1.0F) > ORTHONORMAL_TOLERANCE
                || Math.abs(zz - 1.0F) > ORTHONORMAL_TOLERANCE || Math.abs(xy) > ORTHONORMAL_TOLERANCE
                || Math.abs(xz) > ORTHONORMAL_TOLERANCE || Math.abs(yz) > ORTHONORMAL_TOLERANCE;
    }
}
