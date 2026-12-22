package com.ivomens.mcheli.compat;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * An advancement trigger of the mod without conditions besides vanilla's optional player predicate;
 * {@link #trigger(ServerPlayer)} grants it. Listener bookkeeping is {@link SimpleCriterionTrigger}'s.
 *
 * <p>Minecraft 1.20.1: triggers carry their own id, are added to {@code CriteriaTriggers} and read their
 * conditions from JSON. {@code CriteriaTriggers.register} is private in vanilla: Forge's own access transformer
 * makes it public, Fabric needs an access widener entry, and compiling {@code :common} against vanilla needs it in
 * the 1.20.1 access transformer (docs/PORT_1_20_1.md, seam table).
 * The JSON of an advancement names the trigger and its {@code player} condition the same way on both versions.
 */
public final class SimpleTrigger extends SimpleCriterionTrigger<SimpleTrigger.Instance> {

    /** The mod's namespace ({@code util.Ids}, which this package cannot use: {@code util} depends on it). */
    private static final String MOD_ID = "mcheli";

    private final ResourceLocation id;

    private SimpleTrigger(ResourceLocation id) {
        this.id = id;
    }

    /** A new trigger, registered as {@code mcheli:<shortName>}. Call while the mod is constructed. */
    public static SimpleTrigger register(String shortName) {
        return CriteriaTriggers.register(new SimpleTrigger(new ResourceLocation(MOD_ID, shortName)));
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    protected @NotNull Instance createInstance(@NotNull JsonObject json, @NotNull ContextAwarePredicate player,
                                               @NotNull DeserializationContext context) {
        return new Instance(this.id, player);
    }

    /** Grants the trigger to the player, where the player matches the criterion's player predicate. */
    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    static final class Instance extends AbstractCriterionTriggerInstance {

        Instance(ResourceLocation id, ContextAwarePredicate player) {
            super(id, player);
        }
    }
}
