package net.mintyparadice.dust.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.config.ConfigAttributeUpdater;
import net.mintyparadice.dust.healing.HealingService;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.movement.MovementEffectService;
import net.mintyparadice.dust.movement.WalkingSpeedService;
import net.mintyparadice.dust.registry.ModAttributes;
import net.mintyparadice.dust.serverclock.ServerClock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Server event wiring for the three survival overhauls.
 */
public final class SurvivalEvents {

    public static void modifyPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.MAX_HUNGER);
        event.add(EntityType.PLAYER, ModAttributes.IDLE_EXHAUSTION_REDUCTION);
        event.add(EntityType.PLAYER, ModAttributes.EXHAUSTION_REDUCTION);
        event.add(EntityType.PLAYER, ModAttributes.HUNGER_GAIN_MULTIPLIER);
        event.add(EntityType.PLAYER, ModAttributes.SATURATION_GAIN_MULTIPLIER);
        event.add(EntityType.PLAYER, ModAttributes.REGENERATION);
        event.add(EntityType.PLAYER, ModAttributes.HEALING);
        event.add(EntityType.PLAYER, ModAttributes.SPRINTING_SPEED);
        event.add(EntityType.PLAYER, ModAttributes.WALKING_SPEED);
        event.add(EntityType.PLAYER, ModAttributes.MAX_STAMINA);
        event.add(EntityType.PLAYER, ModAttributes.STAMINA_REGEN);
        event.add(EntityType.PLAYER, ModAttributes.STAMINA_REDUCTION_SPRINTING);
        event.add(EntityType.PLAYER, ModAttributes.STAMINA_REDUCTION_SWIMMING);
    }


    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        ServerClock clock = ServerClock.get(event.getServer());
        clock.advance();
        boolean regen = clock.passesTickThreshold(Config.HEALING_INTERVAL_TICKS.get());
        boolean stamina = clock.passesTickThreshold(10);
        boolean walking = clock.passesVolatileTickThreshold(20);
        boolean movementFeedback = clock.passesVolatileTickThreshold(2);
        boolean healingPenalty = clock.passesVolatileTickThreshold(20);
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (healingPenalty) {
                HealingService.updateHungerPenalty(player);
            }
            if (regen) {
                HealingService.regenerate(player);
            }
            if (stamina) {
                net.mintyparadice.dust.stamina.StaminaService.tick(player, clock.getServerTick());
            }
            if (walking) {
                if (player.isAlive() && !player.isSpectator()) {
                    WalkingSpeedService.sample(player);
                }
                else {
                    WalkingSpeedService.reset(player);
                }
            }
            MovementEffectService.tick(player, movementFeedback);
        }
        long drainInterval = (long) Config.HUNGER_DRAIN_INTERVAL.get() * 20;
        if (clock.passesTickThreshold(drainInterval)) {
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                if (!player.isCreative() && !player.isSpectator()) {
                    double reduction = player.getAttributeValue(ModAttributes.IDLE_EXHAUSTION_REDUCTION);
                    player.causeFoodExhaustion((float) (Config.HUNGER_EXHAUSTION.get() / FoodGainMath.safeDivisor(reduction)));
                }
            }
        }
    }


    @SubscribeEvent
    public void onStarvationDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.player.Player player
                && event.getSource().is(DamageTypes.STARVE)) {
            event.setNewDamage((float) (player.getMaxHealth() * Config.STARVATION_DAMAGE_PERCENT.get() / 100.0));
        }
    }


    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0) {
            HealingService.pauseAfterDamage(player);
            if (event.getSource().getEntity() != null) {
                WalkingSpeedService.reset(player);
            }
        }
    }


    @SubscribeEvent
    public void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            HealingService.onHeal(player, event);
        }
    }


    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ConfigAttributeUpdater.update(player);
            HealingService.updateHungerPenalty(player);
            WalkingSpeedService.initialize(player);
            net.mintyparadice.dust.stamina.StaminaService.initialize(player);
        }
    }


    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HealingService.remove(player);
            WalkingSpeedService.reset(player);
            MovementEffectService.remove(player);
            net.mintyparadice.dust.stamina.StaminaService.remove(player);
        }
    }


    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ConfigAttributeUpdater.update(player);
            net.mintyparadice.dust.stamina.StaminaService.clonePlayer(event.getOriginal(), player, event.isWasDeath());
        }
    }


    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        HealingService.clear();
        WalkingSpeedService.clear(event.getServer().getPlayerList().getPlayers());
    }


    @SubscribeEvent
    public void onJump(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!net.mintyparadice.dust.stamina.StaminaService.canMoveExhaustively(player)) {
                return;
            }
            MovementEffectService.jump(player);
        }
    }

}
