package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

/**
 * A particle render type drawing {@code PARTICLE} quads. 1.21.1's {@code ParticleRenderType} has one method,
 * {@code begin(Tesselator, TextureManager)}, returning a builder it starts on the tesselator; 1.20.1's has
 * {@code begin(BufferBuilder, TextureManager)}, which starts the builder it is given, and {@code end(Tesselator)},
 * which draws it. Subclasses set up the render state in {@link #setUp}; this is the 1.20.1 half.
 */
public abstract class VersionedParticleRenderType implements ParticleRenderType {

    /** Sets up the shader, texture, blending and depth writes for the particles drawn next. */
    protected abstract void setUp(TextureManager textures);

    @Override
    public final void begin(BufferBuilder builder, TextureManager textures) {
        setUp(textures);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
    }

    @Override
    public final void end(Tesselator tesselator) {
        tesselator.end();
    }
}
