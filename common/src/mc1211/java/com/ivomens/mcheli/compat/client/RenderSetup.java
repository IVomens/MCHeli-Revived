package com.ivomens.mcheli.compat.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4fStack;

/**
 * Global render state the mod sets up around a draw of its own: the model-view stack, the level's diffuse lighting
 * and drawing the level into another target. 1.21.1's model-view stack is a {@code Matrix4fStack}, 1.20.1's a
 * {@code PoseStack}; 1.21.1's level lighting takes no matrix (1.20.1's takes the view rotation); 1.21.1 renders the
 * level from a {@code DeltaTracker}, 1.20.1 from a partial tick, a frame time and a pose stack. This is the 1.21.1
 * half.
 */
public final class RenderSetup {

    private RenderSetup() {
    }

    /** Saves the model-view matrix and makes it the identity; {@link #popModelView} restores it. */
    public static void pushIdentityModelView() {
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.identity();
        RenderSystem.applyModelViewMatrix();
    }

    /** Restores the model-view matrix saved by {@link #pushIdentityModelView}. */
    public static void popModelView() {
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    /** The level's diffuse lighting, for geometry drawn with an identity view rotation. */
    public static void levelLighting() {
        Lighting.setupLevel();
    }

    /**
     * Renders the level into the bound target from the current camera entity, as the game renderer does for the
     * frame whose partial tick is {@code partialTick} (on 1.21.1 the frame's own tracker carries it).
     */
    public static void renderLevel(Minecraft minecraft, float partialTick) {
        minecraft.gameRenderer.renderLevel(minecraft.getTimer());
    }
}
