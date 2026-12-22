package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * {@link AbstractContainerScreen} for the mod's container screens: the methods whose signatures or call order differ
 * between Minecraft versions. This is the 1.21.1 half.
 *
 * <ul>
 *   <li>Scrolling, as in {@link VersionedScreen}: subclasses override {@link #onMouseScrolled}.</li>
 *   <li>Background: 1.21.1's {@code AbstractContainerScreen} darkens the world and calls {@code renderBg} from
 *   {@code renderBackground}, which {@code Screen.render} calls; 1.20.1's calls {@code renderBg} itself and leaves
 *   the darkening to the subclass. Nothing to do here; the 1.20.1 half darkens the world first, with the same
 *   gradient.</li>
 * </ul>
 */
public abstract class VersionedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected VersionedContainerScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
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
}
