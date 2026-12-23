package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.platform.Services;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * An advancement trigger of the mod without conditions besides vanilla's optional player predicate;
 * {@link #trigger(ServerPlayer)} grants it. Listener bookkeeping is {@link SimpleCriterionTrigger}'s.
 *
 * <p>Minecraft 1.21.1: trigger types are registry entries ({@code Registries.TRIGGER_TYPE}) and read their
 * conditions with a codec.
 */
public final class SimpleTrigger extends SimpleCriterionTrigger<SimpleTrigger.Instance> {

    private SimpleTrigger() {
    }

    /** A new trigger, registered as {@code mcheli:<shortName>}. Call while the mod is constructed. */
    public static SimpleTrigger register(String shortName) {
        SimpleTrigger trigger = new SimpleTrigger();
        Services.REGISTRY.register(Registries.TRIGGER_TYPE, shortName, () -> trigger);
        return trigger;
    }

    @Override
    public @NotNull Codec<Instance> codec() {
        return Instance.CODEC;
    }

    /** Grants the trigger to the player, where the player matches the criterion's player predicate. */
    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    record Instance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {

        static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player)
        ).apply(i, Instance::new));
    }
}
