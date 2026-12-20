package net.mintyparadice.dust.movement;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.registry.ModAttributes;

import java.util.*;

/**
 * Samples walking statistics on the shared server clock and grants momentum stacks.
 */
public final class WalkingSpeedService {

    private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath("dust", "walking_momentum");
    private static final Map<UUID, State> STATES = new HashMap<>();


    private WalkingSpeedService() {
    }


    public static void initialize(ServerPlayer player) {
        STATES.put(player.getUUID(), new State(walkDistance(player)));
        removeModifier(player);
    }


    public static void sample(ServerPlayer player) {
        int current = walkDistance(player);
        State state = STATES.computeIfAbsent(player.getUUID(), ignored -> new State(current));
        boolean walked = current > state.lastDistance;
        state.lastDistance = current;
        double boost = state.progression.sample(
                walked, Config.WALKING_BOOST_INITIAL_SECONDS.get(),
                Config.WALKING_BOOST_STACK_SECONDS.get(), Config.WALKING_BOOST_RESET_SECONDS.get(),
                Config.WALKING_BOOST_PER_STACK.get(), Config.WALKING_BOOST_MAXIMUM.get()
        );
        AttributeInstance attribute = player.getAttribute(ModAttributes.WALKING_SPEED);
        if (attribute == null) {
            return;
        }
        AttributeModifier existing = attribute.getModifier(MODIFIER);
        if (boost <= 0) {
            if (existing != null) {
                attribute.removeModifier(MODIFIER);
            }
        }
        else if (existing == null || Double.compare(existing.amount(), boost) != 0) {
            if (existing != null) {
                attribute.removeModifier(MODIFIER);
            }
            attribute.addTransientModifier(new AttributeModifier(MODIFIER, boost, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }


    public static void reset(ServerPlayer player) {
        STATES.remove(player.getUUID());
        removeModifier(player);
    }


    public static void clear(Iterable<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            removeModifier(player);
        }
        STATES.clear();
    }


    private static int walkDistance(ServerPlayer player) {
        return player.getStats().getValue(Stats.CUSTOM, Stats.WALK_ONE_CM);
    }


    private static void removeModifier(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(ModAttributes.WALKING_SPEED);
        if (attribute != null && attribute.getModifier(MODIFIER) != null) {
            attribute.removeModifier(MODIFIER);
        }
    }


    private static final class State {

        final WalkingSpeedProgression progression = new WalkingSpeedProgression();
        int lastDistance;


        State(int distance) {
            lastDistance = distance;
        }

    }

}
