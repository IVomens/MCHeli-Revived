package com.ivomens.mcheli.compat.client;

import com.ivomens.mcheli.util.Ids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Vanilla GUI icons the mod draws. 1.20.1 keeps them in the sheet {@code textures/gui/icons.png}; 1.21.1 (since
 * 1.20.2) keeps them as sprites of the GUI atlas and draws them with {@code blitSprite}. The pixels are the same
 * (compared pixel by pixel for the ping icons). This is the 1.20.1 half.
 */
public final class GuiSprites {

    /** The ping icons, 10 by 8: 0 to 4 are five bars down to one, 5 is "unknown". */
    public static final int PING_ICONS = 6;

    private static final ResourceLocation ICONS = Ids.vanilla("textures/gui/icons.png");
    /** Where the ping icons start in {@link #ICONS}, one below the other; as 1.20.1's player list draws them. */
    private static final int PING_V = 176;

    private GuiSprites() {
    }

    /** Draws ping icon {@code icon} (0 to {@link #PING_ICONS} - 1) with its top-left corner at {@code (x, y)}. */
    public static void ping(GuiGraphics graphics, int icon, int x, int y) {
        graphics.blit(ICONS, x, y, 0, PING_V + icon * 8, 10, 8);
    }
}
