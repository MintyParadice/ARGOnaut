package net.mintyparadice.dust.stamina;

public final class StaminaRules {

    private StaminaRules() {
    }


    public static double clamp(double value, double max) {
        return Double.isFinite(value) ? Math.max(0, Math.min(Math.max(0, max), value)) : 0;
    }


    public static double drain(double value, double max, double divisor) {
        return divisor <= 0 || !Double.isFinite(divisor) ? clamp(value, max) : clamp(value - 0.5 / divisor, max);
    }


    public static double regen(double value, double max, double regeneration) {
        return clamp(value + Math.max(0, regeneration) * 0.5, max);
    }

}
