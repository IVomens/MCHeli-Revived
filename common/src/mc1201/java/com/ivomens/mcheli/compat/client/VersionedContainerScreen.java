package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * {@link AbstractContainerScreen} for the mod's container screens: the methods whose signatures or call order differ
 * between Minecraft versions. This is the 1.20.1 half.
 *
 * <ul>
 *   <li>Scrolling, as in {@link VersionedScreen}: subclasses override {@link #onMouseScrolled}.</li>
 *   <li>Background: 1.20.1's {@code AbstractContainerScreen.render} calls {@code renderBg} but leaves darkening the
 *   world to the subclass, as vanilla's inventories do with {@code renderBackground} first. {@link #render} does the
 *   same, which draws the gradient 1.21.1's {@code renderTransparentBackground} draws, before {@code renderBg}, the
 *   widgets and the slots, in 1.21.1's order.</li>
 * </ul>
 */
public abstract class VersionedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected VersionedContainerScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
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
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
