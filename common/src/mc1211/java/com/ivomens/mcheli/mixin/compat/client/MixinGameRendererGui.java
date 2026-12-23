package com.ivomens.mcheli.mixin.compat.client;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The GUI pass of a frame whose GUI vanilla skips. 1.21.1's {@code GameRenderer.render} calls {@code Gui.render}
 * whenever it draws the level, the GUI hidden (F1) or not, and the loaders' GUI start and end hooks run in it, so
 * there is no such frame and nothing to add. 1.20.1 skips {@code Gui.render} with F1 and no screen open, and its half
 * runs those hooks there. This is the 1.21.1 half, which is not applied (it is in no mixin config).
 */
@Mixin(GameRenderer.class)
abstract class MixinGameRendererGui {
}
