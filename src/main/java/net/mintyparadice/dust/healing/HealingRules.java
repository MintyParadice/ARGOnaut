package net.mintyparadice.dust.healing;

import net.minecraft.util.Mth;

public final class HealingRules {

    private HealingRules() {
    }


    public static double hungerPenalty(int hunger, int threshold, double zero, double low) {
        return hunger <= 0 ? zero : hunger < threshold ? low : 0;
    }


    public static float multiplyHealing(float amount, double factor) {
        return !Float.isFinite(amount) || amount <= 0 || !Double.isFinite(factor) ? 0
                : (float) (amount * Mth.clamp(factor, 0, 1024));
    }


    public static float regenerationAmount(double regeneration) {
        return Double.isFinite(regeneration) ? (float) (0.5 * Mth.clamp(regeneration, 0, 1024)) : 0;
    }


    public static boolean isMinorHealing(float actualHealing, float maximumHealth) {
        return maximumHealth > 0 && actualHealing <= maximumHealth * 0.3F;
    }

}
