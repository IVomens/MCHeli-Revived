package com.ivomens.mcheli.compat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Vanilla GUI icons the mod draws. 1.21.1 (since 1.20.2) keeps them as sprites of the GUI atlas and draws them with
 * {@code blitSprite}; 1.20.1 keeps them in the sheet {@code textures/gui/icons.png}. The pixels are the same. This
 * is the 1.21.1 half.
 */
public final class GuiSprites {

    /** The ping icons, 10 by 8: 0 to 4 are five bars down to one, 5 is "unknown". */
    public static final int PING_ICONS = 6;

    private static final ResourceLocation[] PING = {
            ResourceLocation.withDefaultNamespace("icon/ping_5"), ResourceLocation.withDefaultNamespace("icon/ping_4"),
            ResourceLocation.withDefaultNamespace("icon/ping_3"), ResourceLocation.withDefaultNamespace("icon/ping_2"),
            ResourceLocation.withDefaultNamespace("icon/ping_1"),
            ResourceLocation.withDefaultNamespace("icon/ping_unknown")};

    private GuiSprites() {
    }

    /** Draws ping icon {@code icon} (0 to {@link #PING_ICONS} - 1) with its top-left corner at {@code (x, y)}. */
    public static void ping(GuiGraphics graphics, int icon, int x, int y) {
        graphics.blitSprite(PING[icon], x, y, 10, 8);
    }
}
