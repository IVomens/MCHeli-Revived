package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

/**
 * Global render state the mod sets up around a draw of its own: the model-view stack, the level's diffuse lighting
 * and drawing the level into another target. 1.21.1's model-view stack is a {@code Matrix4fStack}, 1.20.1's a
 * {@code PoseStack}; 1.21.1's level lighting takes no matrix (1.20.1's takes the view rotation, here the identity,
 * which gives 1.21.1's light directions); 1.21.1 renders the level from a {@code DeltaTracker}, 1.20.1 from a
 * partial tick, a frame time and a pose stack, as its game renderer does. This is the 1.20.1 half.
 */
public final class RenderSetup {

    private static final Matrix4f IDENTITY = new Matrix4f();

    private RenderSetup() {
    }

    /** Saves the model-view matrix and makes it the identity; {@link #popModelView} restores it. */
    public static void pushIdentityModelView() {
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        RenderSystem.applyModelViewMatrix();
    }

    /** Restores the model-view matrix saved by {@link #pushIdentityModelView}. */
    public static void popModelView() {
        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();
    }

    /** The level's diffuse lighting, for geometry drawn with an identity view rotation. */
    public static void levelLighting() {
        Lighting.setupLevel(IDENTITY);
    }

    /**
     * Renders the level into the bound target from the current camera entity, as the game renderer does for the
     * frame whose partial tick is {@code partialTick} (on 1.21.1 the frame's own tracker carries it).
     */
    public static void renderLevel(Minecraft minecraft, float partialTick) {
        minecraft.gameRenderer.renderLevel(partialTick, Util.getNanos(), new PoseStack());
    }
}
