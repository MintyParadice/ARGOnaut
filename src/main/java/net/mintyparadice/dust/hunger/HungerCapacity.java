package net.mintyparadice.dust.hunger;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.registry.ModAttributes;

public final class HungerCapacity {

    public static final int FOOD_POINTS_PER_ICON = 2;
    public static final int ICONS_PER_ROW = 10;

    public static final int DEFAULT_HUNGER = 20;


    private HungerCapacity() {
    }


    public static int getMaxHunger(Player player) {
        double value = player.getAttributeValue(ModAttributes.MAX_HUNGER);
        if (!Double.isFinite(value)) {
            return DEFAULT_HUNGER;
        }
        return normalizeMaxHunger(value);
    }


    public static int normalizeMaxHunger(double value) {
        return Double.isFinite(value) ? Math.max(7, Math.min(1024, (int) Math.floor(value))) : DEFAULT_HUNGER;
    }


    public static int normalizeMaxHunger(int value) {
        return normalizeMaxHunger((double) value);
    }


    public static int getIconCount(int maximum) {
        return (normalizeMaxHunger(maximum) + 1) / 2;
    }


    public static int getRowCount(int maximum) {
        return (getIconCount(maximum) + ICONS_PER_ROW - 1) / ICONS_PER_ROW;
    }


    public static int getRowSpacing(int rows) {
        return Math.max(10 - (Math.max(rows, 1) - 2), 3);
    }


    public static int clampFoodLevel(long food, int maximum) {
        return (int) Math.max(0, Math.min(normalizeMaxHunger(maximum), food));
    }

}
