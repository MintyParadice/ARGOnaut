package net.mintyparadice.dust.config;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.hunger.ConfigAttributeBaseData;
import net.mintyparadice.dust.registry.ModAttachments;
import net.mintyparadice.dust.registry.ModAttributes;

import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * Applies configured defaults to registered player attributes.
 */
public final class ConfigAttributeUpdater {

    private ConfigAttributeUpdater() {
    }


    public static void update(Player player) {
        ConfigAttributeBaseData history = player.getData(ModAttachments.CONFIG_ATTRIBUTE_BASES);
        for (ConfiguredAttribute configured : List.of(
                new ConfiguredAttribute(Attributes.STEP_HEIGHT, Config.BASE_STEP_HEIGHT::get),
                new ConfiguredAttribute(Attributes.JUMP_STRENGTH, Config.BASE_JUMP_STRENGTH::get),
                new ConfiguredAttribute(Attributes.MOVEMENT_SPEED, Config.BASE_MOVEMENT_SPEED::get),
                new ConfiguredAttribute(Attributes.SAFE_FALL_DISTANCE, Config.BASE_SAFE_FALL_DISTANCE::get),
                new ConfiguredAttribute(Attributes.SNEAKING_SPEED, Config.BASE_SNEAKING_SPEED::get),
                new ConfiguredAttribute(ModAttributes.MAX_HUNGER, Config.BASE_MAX_HUNGER::get),
                new ConfiguredAttribute(ModAttributes.EXHAUSTION_REDUCTION, Config.BASE_EXHAUSTION_REDUCTION::get),
                new ConfiguredAttribute(ModAttributes.IDLE_EXHAUSTION_REDUCTION, Config.BASE_IDLE_EXHAUSTION_REDUCTION::get),
                new ConfiguredAttribute(ModAttributes.HUNGER_GAIN_MULTIPLIER, Config.BASE_HUNGER_GAIN::get),
                new ConfiguredAttribute(ModAttributes.SATURATION_GAIN_MULTIPLIER, Config.BASE_SATURATION_GAIN::get),
                new ConfiguredAttribute(ModAttributes.REGENERATION, Config.BASE_REGENERATION::get),
                new ConfiguredAttribute(ModAttributes.HEALING, Config.BASE_HEALING::get),
                new ConfiguredAttribute(ModAttributes.SPRINTING_SPEED, Config.SPRINTING_SPEED::get),
                new ConfiguredAttribute(ModAttributes.WALKING_SPEED, Config.WALKING_SPEED::get),
                new ConfiguredAttribute(ModAttributes.MAX_STAMINA, Config.BASE_MAX_STAMINA::get),
                new ConfiguredAttribute(ModAttributes.STAMINA_REGEN, Config.BASE_STAMINA_REGEN::get),
                new ConfiguredAttribute(ModAttributes.STAMINA_REDUCTION_SPRINTING, Config.SPRINT_STAMINA_REDUCTION::get),
                new ConfiguredAttribute(ModAttributes.STAMINA_REDUCTION_SWIMMING, Config.SWIM_STAMINA_REDUCTION::get)
        )) {
            String key = configured.attribute.unwrapKey().orElseThrow().location().toString();
            AttributeInstance instance = player.getAttribute(configured.attribute);
            double next = configured.value.getAsDouble();
            Double previous = history.get(key);
            if (instance != null && (previous == null || Math.abs(instance.getBaseValue() - previous) <= 1.0E-6)) {
                instance.setBaseValue(next);
            }
            history.put(key, next);
        }
        player.setData(ModAttachments.CONFIG_ATTRIBUTE_BASES, history);
    }


    private record ConfiguredAttribute(Holder<Attribute> attribute, DoubleSupplier value) {

    }

}
