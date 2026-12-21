package net.mintyparadice.dust.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.mintyparadice.dust.DUST;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registered player attributes used by survival gameplay.
 */
public final class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, DUST.MOD_ID);
    public static final DeferredHolder<Attribute, Attribute> MAX_HUNGER = register("max_hunger", 20, 7, 1024);
    public static final DeferredHolder<Attribute, Attribute> IDLE_EXHAUSTION_REDUCTION = register("idle_exhaustion_reduction", 0, -0.999, 1024);
    public static final DeferredHolder<Attribute, Attribute> EXHAUSTION_REDUCTION = register("exhaustion_reduction", 0, -0.999, 1024);
    public static final DeferredHolder<Attribute, Attribute> HUNGER_GAIN_MULTIPLIER = register("hunger_gain_multiplier", 1, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> SATURATION_GAIN_MULTIPLIER = register("saturation_gain_multiplier", 1, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> REGENERATION = register("regeneration", 0.5, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> HEALING = register("healing", 1, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> SPRINTING_SPEED = register("sprinting_speed", 1.425, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> WALKING_SPEED = register("walking_speed", 1, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> MAX_STAMINA = register("max_stamina", 30, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> STAMINA_REGEN = register("stamina_regen", 0.5, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> STAMINA_REDUCTION_SPRINTING = register("stamina_reduction_sprinting", 1, 0, 1024);
    public static final DeferredHolder<Attribute, Attribute> STAMINA_REDUCTION_SWIMMING = register("stamina_reduction_swimming", 1, 0, 1024);


    private ModAttributes() {
    }


    private static DeferredHolder<Attribute, Attribute> register(String name, double value, double min, double max) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute("attribute.dust." + name, value, min, max).setSyncable(true));
    }

}
