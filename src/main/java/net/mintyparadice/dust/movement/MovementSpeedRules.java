package net.mintyparadice.dust.movement;

public final class MovementSpeedRules {

    private MovementSpeedRules() {
    }


    public static Action action(boolean sprinting, boolean sneaking) {
        if (sprinting) {
            return Action.SPRINTING;
        }
        if (sneaking) {
            return Action.NONE;
        }
        return Action.WALKING;
    }


    public static double modifierAmount(double multiplier) {
        return multiplier - 1.0;
    }


    public enum Action {NONE, WALKING, SPRINTING}

}
