package net.mintyparadice.dust.healing;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.registry.ModAttributes;
import net.mintyparadice.dust.registry.ModSounds;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

import java.util.*;

/**
 * Scheduled player regeneration and temporary hunger/damage modifiers.
 */
public final class HealingService {

    private static final ResourceLocation HUNGER_MODIFIER = ResourceLocation.fromNamespaceAndPath("dust", "hunger_healing_penalty");
    private static final Map<UUID, State> STATES = new HashMap<>();


    private HealingService() {
    }


    public static void regenerate(ServerPlayer player) {
        State state = STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
        boolean stationary = Double.compare(state.x, player.getX()) == 0 && Double.compare(state.z, player.getZ()) == 0;
        state.x = player.getX();
        state.z = player.getZ();
        if (!player.isAlive() || player.getHealth() >= player.getMaxHealth()) {
            return;
        }
        if (state.pauses > 0) {
            state.pauses--;
            return;
        }
        float amount = HealingRules.regenerationAmount(player.getAttributeValue(ModAttributes.REGENERATION));
        if (stationary) {
            amount *= Config.STATIONARY_HEALING_MULTIPLIER.get().floatValue();
        }
        if (amount > 0) {
            player.heal(amount);
        }
    }


    public static void pauseAfterDamage(ServerPlayer player) {
        State state = STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
        state.pauses = Config.HEALING_DAMAGE_PAUSE_PASSES.get();
    }


    public static void onHeal(ServerPlayer player, LivingHealEvent event) {
        float scaled = HealingRules.multiplyHealing(event.getAmount(), player.getAttributeValue(ModAttributes.HEALING));
        event.setAmount(scaled);
        float actualHealing = Math.min(scaled, Math.max(0, player.getMaxHealth() - player.getHealth()));
        if (actualHealing > 0 && Config.HEALING_SOUND_ENABLED.get()) {
            player.playNotifySound(
                    HealingRules.isMinorHealing(actualHealing, player.getMaxHealth())
                            ? ModSounds.MINOR_HEALING.get() : ModSounds.MAJOR_HEALING.get(), net.minecraft.sounds.SoundSource.PLAYERS,
                    Config.HEALING_SOUND_VOLUME.get().floatValue(), 1.0F
            );
        }
    }


    public static void updateHungerPenalty(ServerPlayer player) {
        AttributeInstance healing = player.getAttribute(ModAttributes.HEALING);
        if (healing == null) {
            return;
        }
        double penalty = HealingRules.hungerPenalty(
                player.getFoodData().getFoodLevel(),
                Config.LOW_HUNGER_HEALING_THRESHOLD.get(), Config.ZERO_HUNGER_HEALING_PENALTY.get(),
                Config.LOW_HUNGER_HEALING_PENALTY.get()
        );
        AttributeModifier existing = healing.getModifier(HUNGER_MODIFIER);
        if (penalty == 0) {
            if (existing != null) {
                healing.removeModifier(HUNGER_MODIFIER);
            }
            return;
        }
        if (existing != null && existing.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL && Double.compare(existing.amount(), penalty) == 0) {
            return;
        }
        if (existing != null) {
            healing.removeModifier(HUNGER_MODIFIER);
        }
        healing.addTransientModifier(new AttributeModifier(HUNGER_MODIFIER, penalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }


    public static void remove(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }


    public static void clear() {
        STATES.clear();
    }


    private static final class State {

        int pauses;
        double x = Double.NaN, z = Double.NaN;

    }

}
