package com.ivomens.mcheli.compat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;

/**
 * {@link ObjectSelectionList} placed anywhere on a screen. This is the 1.21.1 half, where the list is a widget with
 * a position and a size.
 *
 * <p>1.20.1's list is not a widget: it is built from its top and bottom edges, moved with {@code setLeftPos}, draws
 * a dirt background and dirt bands above and below itself unless told not to, and handles clicks a little
 * differently. Its half makes it look and behave like this one.
 */
public abstract class VersionedSelectionList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {

    /** A list at {@code (x, y)}, {@code width} by {@code height}, with rows {@code itemHeight} apart. */
    protected VersionedSelectionList(Minecraft minecraft, int x, int y, int width, int height, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
        this.setX(x);
    }

    /** The left edge. */
    protected final int listX() {
        return this.getX();
    }

    /** Scrolls back into range after the rows changed. */
    public final void clampScroll() {
        this.clampScrollAmount();
    }
}
