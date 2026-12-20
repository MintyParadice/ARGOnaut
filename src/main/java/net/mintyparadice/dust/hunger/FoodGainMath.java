package net.mintyparadice.dust.hunger;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.mintyparadice.dust.registry.ModAttributes;

public final class FoodGainMath {

    private FoodGainMath() {
    }


    public static int adjustedHunger(Player player, int nutrition) {
        double multiplier = player.getAttributeValue(ModAttributes.HUNGER_GAIN_MULTIPLIER);
        if (!Double.isFinite(multiplier)) {
            return 0;
        }
        return Math.max(0, (int) Math.round(nutrition * Math.max(0, Math.min(1024, multiplier))));
    }


    public static float adjustedSaturation(Player player, float saturation) {
        double multiplier = player.getAttributeValue(ModAttributes.SATURATION_GAIN_MULTIPLIER);
        if (!Double.isFinite(multiplier)) {
            return 0;
        }
        return Math.max(0, saturation * (float) Math.max(0, Math.min(1024, multiplier)));
    }


    public static double safeDivisor(double reduction) {
        return Double.isFinite(reduction) ? Math.max(0.001, 1.0 + reduction) : 1.0;
    }


    public static Preview preview(Player player, FoodProperties food) {
        int current = player.getFoodData().getFoodLevel();
        int projected = HungerCapacity.clampFoodLevel((long) current + adjustedHunger(player, food.nutrition()), HungerCapacity.getMaxHunger(player));
        int added = Math.max(0, projected - current);
        float saturation = Math.min(projected, player.getFoodData().getSaturationLevel() + adjustedSaturation(player, food.saturation()));
        return new Preview(added, saturation);
    }


    public static FoodProperties adjustedFood(Player player, FoodProperties food) {
        return new FoodProperties(
                adjustedHunger(player, food.nutrition()),
                adjustedSaturation(player, food.saturation()), food.canAlwaysEat(), food.eatSeconds(),
                food.usingConvertsTo(), food.effects()
        );
    }


    public record Preview(int addedHunger, float resultingSaturation) {

    }

}
