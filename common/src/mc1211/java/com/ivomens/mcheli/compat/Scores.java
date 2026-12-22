package com.ivomens.mcheli.compat;

import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.jetbrains.annotations.Nullable;

/**
 * Reading the scoreboard. 1.21.1 (since 1.20.3) names display slots with {@code DisplaySlot} and score owners with
 * {@code ScoreHolder}; 1.20.1 uses slot numbers and player names. This is the 1.21.1 half.
 */
public final class Scores {

    private Scores() {
    }

    /** The objective shown in the player list, or null. */
    public static @Nullable Objective listObjective(Scoreboard scoreboard) {
        return scoreboard.getDisplayObjective(DisplaySlot.LIST);
    }

    /** The score of the player named {@code player} for {@code objective}, creating it at 0 when missing. */
    public static int playerScore(Scoreboard scoreboard, String player, Objective objective) {
        return scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(player), objective).get();
    }
}
