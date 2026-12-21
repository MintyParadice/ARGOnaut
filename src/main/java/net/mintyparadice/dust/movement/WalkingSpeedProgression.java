package net.mintyparadice.dust.movement;

/**
 * Tracks sampled walking and inactivity intervals for momentum stacks.
 */
final class WalkingSpeedProgression {

    private int walkingSeconds, inactiveSeconds, stacks;


    double sample(boolean walking, int initialSeconds, int stackSeconds, int resetSeconds, double perStack, double maximum) {
        if (walking) {
            inactiveSeconds = 0;
            if (boost(perStack, maximum) < Math.max(0, maximum) && ++walkingSeconds >= Math.max(1, stacks == 0 ? initialSeconds : stackSeconds)) {
                walkingSeconds = 0;
                stacks++;
            }
        }
        else if (++inactiveSeconds >= Math.max(1, resetSeconds)) {
            reset();
        }
        return boost(perStack, maximum);
    }


    void reset() {
        walkingSeconds = inactiveSeconds = stacks = 0;
    }


    private double boost(double perStack, double maximum) {
        return Math.min(stacks * Math.max(0, perStack), Math.max(0, maximum));
    }

}
