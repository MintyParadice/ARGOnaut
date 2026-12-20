package net.mintyparadice.dust;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

// Configuration for DUST gameplay systems.
public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    public static final ModConfigSpec.IntValue HUNGER_DRAIN_INTERVAL = BUILDER.defineInRange("hungerDrainIntervalSeconds", 3, 1, 3600);
    public static final ModConfigSpec.DoubleValue HUNGER_EXHAUSTION = BUILDER.defineInRange("hungerExhaustionPerInterval", 0.15, 0.0, 1_000_000.0);
    public static final ModConfigSpec.IntValue HUNGER_ALERT_THRESHOLD = BUILDER.defineInRange("hungerAlertThreshold", 6, 0, 12);
    public static final ModConfigSpec.DoubleValue STARVATION_DAMAGE_PERCENT = BUILDER.defineInRange("starvationDamagePercent", 20.0, 0.0, 100.0);
    public static final ModConfigSpec.IntValue HEALING_INTERVAL_TICKS = BUILDER.defineInRange("healingIntervalTicks", 10, 1, 72000);
    public static final ModConfigSpec.IntValue HEALING_DAMAGE_PAUSE_PASSES = BUILDER.defineInRange("healingDamagePausePasses", 8, 0, 1024);
    public static final ModConfigSpec.DoubleValue STATIONARY_HEALING_MULTIPLIER = BUILDER.defineInRange("stationaryHealingMultiplier", 2.0, 0.0, 1024.0);
    public static final ModConfigSpec.IntValue LOW_HUNGER_HEALING_THRESHOLD = BUILDER.defineInRange("lowHungerHealingThreshold", 4, 0, 1024);
    public static final ModConfigSpec.DoubleValue LOW_HUNGER_HEALING_PENALTY = BUILDER.defineInRange("lowHungerHealingPenalty", -0.5, -1.0, 0.0);
    public static final ModConfigSpec.DoubleValue ZERO_HUNGER_HEALING_PENALTY = BUILDER.defineInRange("zeroHungerHealingPenalty", -1.0, -1.0, 0.0);
    public static final ModConfigSpec.DoubleValue SPRINTING_SPEED = BUILDER.defineInRange("sprintingSpeed", 1.425, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue WALKING_SPEED = BUILDER.defineInRange("walkingSpeed", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.IntValue WALKING_BOOST_INITIAL_SECONDS = BUILDER.defineInRange("walkingBoostInitialSeconds", 15, 1, 3600);
    public static final ModConfigSpec.IntValue WALKING_BOOST_STACK_SECONDS = BUILDER.defineInRange("walkingBoostStackSeconds", 10, 1, 3600);
    public static final ModConfigSpec.IntValue WALKING_BOOST_RESET_SECONDS = BUILDER.defineInRange("walkingBoostResetSeconds", 5, 1, 3600);
    public static final ModConfigSpec.DoubleValue WALKING_BOOST_PER_STACK = BUILDER.defineInRange("walkingBoostPerStack", 0.05, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue WALKING_BOOST_MAXIMUM = BUILDER.defineInRange("walkingBoostMaximum", 0.30, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_MAX_HUNGER = BUILDER.defineInRange("baseMaxHunger", 20.0, 7.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_EXHAUSTION_REDUCTION = BUILDER.defineInRange("baseExhaustionReduction", 0.0, -0.999, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_IDLE_EXHAUSTION_REDUCTION = BUILDER.defineInRange("baseIdleExhaustionReduction", 0.0, -0.999, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_HUNGER_GAIN = BUILDER.defineInRange("baseHungerGainMultiplier", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_SATURATION_GAIN = BUILDER.defineInRange("baseSaturationGainMultiplier", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_REGENERATION = BUILDER.defineInRange("baseRegeneration", 0.5, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_HEALING = BUILDER.defineInRange("baseHealing", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_MAX_STAMINA = BUILDER.defineInRange("baseMaxStamina", 30.0, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_STAMINA_REGEN = BUILDER.defineInRange("baseStaminaRegeneration", 0.5, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue SPRINT_STAMINA_REDUCTION = BUILDER.defineInRange("sprintingStaminaDivisor", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue SWIM_STAMINA_REDUCTION = BUILDER.defineInRange("swimmingStaminaDivisor", 1.0, 0.0, 1024.0);
    public static final ModConfigSpec.IntValue STAMINA_STOP_DELAY_TICKS = BUILDER.defineInRange("staminaStopDelayTicks", 80, 0, 36000);
    public static final ModConfigSpec.DoubleValue STAMINA_BAR_SCALE = BUILDER.defineInRange("staminaBarScale", 1.0, 0.1, 4.0);
    public static final ModConfigSpec.IntValue STAMINA_BAR_X_OFFSET = BUILDER.defineInRange("staminaBarXOffset", 0, -1000, 1000);
    public static final ModConfigSpec.IntValue STAMINA_BAR_Y_OFFSET = BUILDER.defineInRange("staminaBarYOffset", 0, -1000, 1000);
    public static final ModConfigSpec.BooleanValue HEALING_SOUND_ENABLED = BUILDER.define("healingSoundEnabled", true);
    public static final ModConfigSpec.DoubleValue HEALING_SOUND_VOLUME = BUILDER.defineInRange("healingSoundVolume", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue BASE_STEP_HEIGHT = BUILDER.defineInRange("baseStepHeight", 1.05, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue BASE_JUMP_STRENGTH = BUILDER.defineInRange("baseJumpStrength", 0.6, 0.0, 32.0);
    public static final ModConfigSpec.DoubleValue BASE_MOVEMENT_SPEED = BUILDER.defineInRange("baseMovementSpeed", 0.110, 0.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_SAFE_FALL_DISTANCE = BUILDER.defineInRange("baseSafeFallDistance", 5.0, -1024.0, 1024.0);
    public static final ModConfigSpec.DoubleValue BASE_SNEAKING_SPEED = BUILDER.defineInRange("baseSneakingSpeed", 0.45, 0.0, 1.0);
    public static final ModConfigSpec.IntValue DAMAGE_OVERLAY_FADE_IN_TICKS = BUILDER.defineInRange("damageOverlayFadeInTicks", 1, 0, 1200);
    public static final ModConfigSpec.IntValue DAMAGE_OVERLAY_FADE_OUT_TICKS = BUILDER.defineInRange("damageOverlayFadeOutTicks", 5, 0, 1200);
    public static final ModConfigSpec.DoubleValue DAMAGE_OVERLAY_MAX_OPACITY = BUILDER.defineInRange("damageOverlayMaxOpacity", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue LOW_HP_THRESHOLD_PERCENT = BUILDER.defineInRange("lowHealthThresholdPercent", 40.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue LOW_HP_CRITICAL_PERCENT = BUILDER.defineInRange("lowHealthCriticalPercent", 5.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue LOW_HP_INITIAL_OPACITY = BUILDER.defineInRange("lowHealthInitialOpacity", 0.05, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue LOW_HP_MAX_OPACITY = BUILDER.defineInRange("lowHealthMaxOpacity", 1.0, 0.0, 1.0);

    static final ModConfigSpec SPEC = BUILDER.build();


    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }

}
