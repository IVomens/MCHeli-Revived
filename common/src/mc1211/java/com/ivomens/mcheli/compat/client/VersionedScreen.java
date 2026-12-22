package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * {@link Screen} for the mod's screens: the methods whose signatures or call order differ between Minecraft
 * versions, handed to methods of the mod's own. This is the 1.21.1 half.
 *
 * <ul>
 *   <li>Scrolling: 1.21.1 calls {@code mouseScrolled(x, y, scrollX, scrollY)}, 1.20.1 {@code mouseScrolled(x, y,
 *   delta)} with the same vertical amount. Subclasses override {@link #onMouseScrolled}.</li>
 *   <li>Background: 1.21.1's {@code Screen.render} draws {@code renderBackground(graphics, mouseX, mouseY,
 *   partialTick)} before the widgets; 1.20.1's draws no background and its {@code renderBackground} takes only the
 *   graphics. Subclasses override {@link #renderScreenBackground}, which runs before the widgets on both.</li>
 * </ul>
 */
public abstract class VersionedScreen extends Screen {

    protected VersionedScreen(Component title) {
        super(title);
    }

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return this.onMouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /**
     * The mouse wheel turned over the screen; {@code scrollY} is positive away from the player. {@code scrollX} is
     * always 0 on Minecraft versions without horizontal scrolling. By default the widget under the mouse gets it.
     */
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public final void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderScreenBackground(graphics, mouseX, mouseY, partialTick);
    }

    /** Draws what is under the widgets; by default vanilla's background of this Minecraft version. */
    protected void renderScreenBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
    }
}
