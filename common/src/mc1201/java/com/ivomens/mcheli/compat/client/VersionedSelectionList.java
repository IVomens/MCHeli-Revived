package com.ivomens.mcheli.compat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;

/**
 * {@link ObjectSelectionList} placed anywhere on a screen. This is the 1.20.1 half; it makes 1.20.1's list look and
 * behave like 1.21.1's.
 *
 * <ul>
 *   <li>Placement: 1.20.1's list is built from its top and bottom edges and moved with {@code setLeftPos}; 1.21.1's
 *   is a widget with a position and a size.</li>
 *   <li>Look: 1.20.1 draws a dirt background, dirt bands over the whole screen above and below the list and a
 *   scrollbar of plain fills; 1.21.1 draws a translucent black background, a two-pixel separator above and below
 *   the list and a scrollbar of sprites. The dirt is turned off and 1.21.1's background and separators are drawn
 *   with fills of their textures' colours (each of those textures is one colour per row, so the pixels are the
 *   same); 1.20.1's scrollbar fills are the colours of 1.21.1's scrollbar sprites already.</li>
 *   <li>Clicks: 1.21.1 takes only the left button, and a click on the list outside the rows is taken only on the
 *   scrollbar; 1.20.1 hands every button to the row and takes every click on the list. {@link #mouseClicked} does
 *   as 1.21.1. One difference is left: 1.20.1 never finds a row under the scrollbar, which matters only for a list
 *   whose rows reach under it.</li>
 * </ul>
 */
public abstract class VersionedSelectionList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {

    /** 1.21.1's {@code menu_list_background.png} and {@code inworld_menu_list_background.png}. */
    private static final int BACKGROUND = 0x70000000;
    /** The light row of 1.21.1's header and footer separators. */
    private static final int SEPARATOR_LIGHT = 0x33FFFFFF;
    /** The dark row of 1.21.1's header and footer separators. */
    private static final int SEPARATOR_DARK = 0xBF000000;
    private static final int SCROLLBAR_WIDTH = 6;

    /** A list at {@code (x, y)}, {@code width} by {@code height}, with rows {@code itemHeight} apart. */
    protected VersionedSelectionList(Minecraft minecraft, int x, int y, int width, int height, int itemHeight) {
        super(minecraft, width, height, y, y + height, itemHeight);
        this.setLeftPos(x);
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);
    }

    /** The left edge. */
    protected final int listX() {
        return this.x0;
    }

    /** Scrolls back into range after the rows changed. */
    public final void clampScroll() {
        this.setScrollAmount(this.getScrollAmount());
    }

    /** Drawn by 1.20.1's list before the rows: 1.21.1's list background. */
    @Override
    protected final void renderBackground(GuiGraphics graphics) {
        graphics.fill(this.x0, this.y0, this.x1, this.y1, BACKGROUND);
    }

    /**
     * Drawn by 1.20.1's list after the scrollbar: 1.21.1's separators, which 1.21.1 draws before the scrollbar. They
     * lie outside the list and the scrollbar inside it, so the order changes no pixel.
     */
    @Override
    protected final void renderDecorations(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.fill(this.x0, this.y0 - 2, this.x1, this.y0 - 1, SEPARATOR_LIGHT);
        graphics.fill(this.x0, this.y0 - 1, this.x1, this.y0, SEPARATOR_DARK);
        graphics.fill(this.x0, this.y1, this.x1, this.y1 + 1, SEPARATOR_DARK);
        graphics.fill(this.x0, this.y1 + 1, this.x1, this.y1 + 2, SEPARATOR_LIGHT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        boolean over = this.isMouseOver(mouseX, mouseY);
        boolean onRow = over && this.getEntryAtPosition(mouseX, mouseY) != null;
        boolean taken = super.mouseClicked(mouseX, mouseY, button);
        if (over && !onRow) {
            int scrollbar = this.getScrollbarPosition();
            return mouseX >= scrollbar && mouseX < scrollbar + SCROLLBAR_WIDTH;
        }
        return taken;
    }
}
