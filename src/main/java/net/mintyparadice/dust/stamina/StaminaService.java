package net.mintyparadice.dust.stamina;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.registry.ModAttachments;
import net.mintyparadice.dust.registry.ModAttributes;
import net.mintyparadice.dust.serverclock.ServerClock;

public final class StaminaService {

    private StaminaService() {
    }


    public static double maximum(Player player) {
        return Math.max(0, player.getAttributeValue(ModAttributes.MAX_STAMINA));
    }


    public static boolean canMoveExhaustively(Player player) {
        return player.isCreative() || player.isSpectator() || player.getData(ModAttachments.STAMINA).current() > 0;
    }


    public static void initialize(ServerPlayer player) {
        StaminaData d = player.getData(ModAttachments.STAMINA);
        if (!d.initialized()) {
            setIfChanged(player, new StaminaData(maximum(player), -1, true, false, false));
        }
        else {
            setIfChanged(player, new StaminaData(StaminaRules.clamp(d.current(), maximum(player)), d.lastStopTick(), true, d.delay(), d.draining(), d.waterBob()));
        }
    }


    public static void tick(ServerPlayer player, long tick) {
        if (!player.getData(ModAttachments.STAMINA).initialized()) {
            initialize(player);
        }
        StaminaData d = player.getData(ModAttachments.STAMINA);
        if (player.isCreative() || player.isSpectator()) {
            setIfChanged(player, new StaminaData(maximum(player), -1, true, false, false));
            return;
        }
        boolean swim = player.isSwimming(), sprint = player.isSprinting();
        double divisor = swim ? player.getAttributeValue(ModAttributes.STAMINA_REDUCTION_SWIMMING)
                : sprint ? player.getAttributeValue(ModAttributes.STAMINA_REDUCTION_SPRINTING) : 0;
        double value = d.current();
        boolean delay = d.delay() && tick - d.lastStopTick() < Config.STAMINA_STOP_DELAY_TICKS.get();
        if (swim || sprint) {
            value = StaminaRules.drain(value, maximum(player), divisor);
            boolean depletedSprint = value <= 0 && sprint;
            setIfChanged(
                    player, new StaminaData(
                            value, depletedSprint ? tick : d.lastStopTick(), true,
                            depletedSprint || delay, divisor > 0 && Double.isFinite(divisor), d.waterBob()
                    )
            );
            if (depletedSprint) {
                player.setSprinting(false);
            }
            return;
        }
        else if (!d.waterBob() && !delay) {
            value = StaminaRules.regen(value, maximum(player), player.getAttributeValue(ModAttributes.STAMINA_REGEN));
        }
        setIfChanged(player, new StaminaData(value, d.lastStopTick(), true, delay, false, d.waterBob()));
    }


    public static void stopSprinting(ServerPlayer player) {
        StaminaData d = player.getData(ModAttachments.STAMINA);
        setIfChanged(player, new StaminaData(d.current(), ServerClock.get(player.getServer()).getServerTick(), true, true, false, d.waterBob()));
    }


    public static boolean isWaterBobEligible(ServerPlayer player) {
        return player.isInWater() || player.level().getBlockState(player.blockPosition().below()).is(Blocks.WATER);
    }


    public static void onWaterBob(ServerPlayer player) {
        if (!player.isCreative() && !player.isSpectator()) {
            StaminaData d = player.getData(ModAttachments.STAMINA);
            double cost = player.getAttributeValue(ModAttributes.STAMINA_REDUCTION_SWIMMING);
            double value = StaminaRules.drain(d.current(), maximum(player), cost);
            setIfChanged(player, new StaminaData(value, d.lastStopTick(), true, false, cost > 0, true));
            if (value <= 0) {
                player.setJumping(false);
            }
        }
    }


    public static void onWaterBobStopped(ServerPlayer player) {
        StaminaData d = player.getData(ModAttachments.STAMINA);
        if (d.waterBob()) {
            setIfChanged(player, new StaminaData(d.current(), ServerClock.get(player.getServer()).getServerTick(), true, true, false, false));
        }
    }


    public static void remove(ServerPlayer player) {
    }


    public static void clonePlayer(Player original, ServerPlayer replacement, boolean death) {
        setIfChanged(replacement, death ? new StaminaData() : original.getData(ModAttachments.STAMINA));
        initialize(replacement);
    }


    private static void setIfChanged(ServerPlayer player, StaminaData state) {
        if (!state.equals(player.getData(ModAttachments.STAMINA))) {
            player.setData(ModAttachments.STAMINA, state);
        }
    }

}
