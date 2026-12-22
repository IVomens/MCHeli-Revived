package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/**
 * {@link AbstractWidget} for the mod's widgets: 1.20.1 calls {@code mouseScrolled(x, y, delta)}, 1.21.1
 * {@code mouseScrolled(x, y, scrollX, scrollY)}; {@code delta} is the same amount as {@code scrollY} (see
 * {@link VersionedScreen}) and {@code scrollX} is 0. Subclasses override {@link #onMouseScrolled}. This is the
 * 1.20.1 half.
 */
public abstract class VersionedWidget extends AbstractWidget {

    protected VersionedWidget(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.onMouseScrolled(mouseX, mouseY, 0.0, delta);
    }

    /**
     * The mouse wheel turned over the widget; {@code scrollY} is positive away from the player. {@code scrollX} is
     * always 0 on Minecraft versions without horizontal scrolling. Not taken by default.
     */
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }
}
