package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * {@link Screen} for the mod's screens: the methods whose signatures or call order differ between Minecraft
 * versions, handed to methods of the mod's own. This is the 1.20.1 half.
 *
 * <ul>
 *   <li>Scrolling: 1.20.1 calls {@code mouseScrolled(x, y, delta)}, 1.21.1 {@code mouseScrolled(x, y, scrollX,
 *   scrollY)}. Both compute the vertical amount the same way (wheel offset, or its sign with discrete scrolling,
 *   times the wheel sensitivity), so {@code delta} is handed on as {@code scrollY}, exactly; 1.20.1 has no
 *   horizontal scrolling, so {@code scrollX} is 0. Subclasses override {@link #onMouseScrolled}.</li>
 *   <li>Background: 1.20.1's {@code Screen.render} draws only the widgets, and its {@code renderBackground} takes
 *   only the graphics; 1.21.1's draws the background first. {@link #render} calls
 *   {@link #renderScreenBackground} before the widgets here, so subclasses get the same order on both. Vanilla's
 *   background itself differs: 1.20.1 darkens the world with a gradient (dirt without a world), 1.21.1 blurs and
 *   darkens it (panorama without a world). The blur does not exist in 1.20.1.</li>
 * </ul>
 */
public abstract class VersionedScreen extends Screen {

    protected VersionedScreen(Component title) {
        super(title);
    }

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.onMouseScrolled(mouseX, mouseY, 0.0, delta);
    }

    /**
     * The mouse wheel turned over the screen; {@code scrollY} is positive away from the player. {@code scrollX} is
     * always 0 on Minecraft versions without horizontal scrolling. By default the widget under the mouse gets it.
     */
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderScreenBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /** Draws what is under the widgets; by default vanilla's background of this Minecraft version. */
    protected void renderScreenBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics);
    }
}
