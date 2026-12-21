package net.mintyparadice.dust.client;

import net.minecraft.util.Mth;

/**
 * Tracks recent damage for the full screen damage flash.
 */
public final class HealthOverlayState {

    private static float previousHealth = Float.NaN;
    private static float opacity;
    private static float previousOpacity;
    private static boolean fadingIn;


    private HealthOverlayState() {
    }


    public static void tick(float health, int fadeInTicks, int fadeOutTicks, float maximumOpacity) {
        float cap = Mth.clamp(maximumOpacity, 0, 1);
        previousOpacity = Math.min(opacity, cap);
        if (!Float.isFinite(previousHealth)) {
            previousHealth = health;
            return;
        }
        if (health < previousHealth) {
            fadingIn = true;
        }
        previousHealth = health;
        opacity = Math.min(opacity, cap);
        if (fadingIn) {
            opacity = fadeInTicks <= 0 ? cap : Math.min(cap, opacity + cap / fadeInTicks);
            if (opacity >= cap) {
                fadingIn = false;
            }
        }
        else {
            opacity = fadeOutTicks <= 0 ? 0 : Math.max(0, opacity - cap / fadeOutTicks);
        }
    }


    public static float damageOpacity(float partialTick) {
        return Mth.lerp(Mth.clamp(partialTick, 0, 1), previousOpacity, opacity);
    }


    public static float lowHealthOpacity(
            float health, float maximumHealth, double thresholdPercent,
            double criticalPercent, double initialOpacity, double maximumOpacity
    ) {
        if (!Float.isFinite(health) || !Float.isFinite(maximumHealth) || maximumHealth <= 0) {
            return 0;
        }
        double threshold = Mth.clamp((float) thresholdPercent, 0, 100);
        double critical = Mth.clamp((float) criticalPercent, 0, (float) threshold);
        double maxOpacity = Mth.clamp((float) maximumOpacity, 0, 1);
        double percent = Mth.clamp((double) health / maximumHealth * 100, 0, 100);
        if (percent > threshold) {
            return 0;
        }
        if (percent <= critical || threshold <= critical) {
            return (float) maxOpacity;
        }
        double progress = (threshold - percent) / (threshold - critical);
        double startOpacity = Mth.clamp((float) initialOpacity, 0, 1);
        return (float) (startOpacity + (maxOpacity - startOpacity) * progress);
    }


    public static void reset() {
        previousHealth = Float.NaN;
        opacity = previousOpacity = 0;
        fadingIn = false;
    }

}
