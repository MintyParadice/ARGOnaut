package net.mintyparadice.dust.client;

public final class MovementOverlayState {

    private static float opacity, previous;


    private MovementOverlayState() {
    }


    public static void tick(boolean sprinting) {
        previous = opacity;
        opacity = sprinting ? Math.min(0.5F, opacity + 0.5F / 60) : Math.max(0, opacity - 0.5F / 20);
    }


    public static void reset() {
        opacity = previous = 0;
    }


    public static float opacity(float partial) {
        return previous + (opacity - previous) * Math.max(0, Math.min(1, partial));
    }

}
