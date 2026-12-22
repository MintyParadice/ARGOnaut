package net.mintyparadice.dust.event;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.state.BlockState;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.config.ConfigAttributeUpdater;
import net.mintyparadice.dust.healing.HealingService;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.movement.MovementEffectService;
import net.mintyparadice.dust.movement.WalkingSpeedService;
import net.mintyparadice.dust.registry.ModAttachments;
import net.mintyparadice.dust.registry.ModAttributes;
import net.mintyparadice.dust.serverclock.ServerClock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.world.phys.Vec3;
import net.mintyparadice.dust.DUST;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.server.level.ServerLevel;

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
    public static void onServerTick(ServerTickEvent.Post event) {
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
    public static void onStarvationDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.player.Player player
                && event.getSource().is(DamageTypes.STARVE)) {
            event.setNewDamage((float) (player.getMaxHealth() * Config.STARVATION_DAMAGE_PERCENT.get() / 100.0));
        }
    }


    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0) {
            HealingService.pauseAfterDamage(player);
            if (event.getSource().getEntity() != null) {
                WalkingSpeedService.reset(player);
            }
        }
    }


    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            HealingService.onHeal(player, event);
        }
    }


    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ConfigAttributeUpdater.update(player);
            HealingService.updateHungerPenalty(player);
            WalkingSpeedService.initialize(player);
            net.mintyparadice.dust.stamina.StaminaService.initialize(player);
        }
    }


    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HealingService.remove(player);
            WalkingSpeedService.reset(player);
            MovementEffectService.remove(player);
            net.mintyparadice.dust.stamina.StaminaService.remove(player);
        }
    }


    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ConfigAttributeUpdater.update(player);
            net.mintyparadice.dust.stamina.StaminaService.clonePlayer(event.getOriginal(), player, event.isWasDeath());
        }
    }


    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("fling")
                        .requires(src -> src.hasPermission(2)) // Ops/creative only
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            flingBackward(player, 2.0F);
                            return 1;
                        })
                        .then(Commands.argument("strength", FloatArgumentType.floatArg(0.1F, 10.0F))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    float strength = FloatArgumentType.getFloat(ctx, "strength");
                                    flingBackward(player, strength);
                                    return 1;
                                }))
        );
    }



    private static final java.util.Map<java.util.UUID, Integer> GOUGE_TICKS = new java.util.HashMap<>();

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (!(event.getItemStack().getItem() instanceof SwordItem)) return;

        // Keep refreshing the timer while right-click is held on a block
        GOUGE_TICKS.put(player.getUUID(), 5);

        if (!Boolean.TRUE.equals(player.getData(ModAttachments.SWORD_ANCHORED))) {
            player.setData(ModAttachments.SWORD_ANCHORED, true);
            applyAnchorModifiers(player, true);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (!Boolean.TRUE.equals(player.getData(ModAttachments.SWORD_ANCHORED))) return;

        int remaining = GOUGE_TICKS.getOrDefault(player.getUUID(), 0) - 1;
        boolean holdingSword = player.getMainHandItem().getItem() instanceof SwordItem;

        // Release when right-click is let go (timer hits 0), sword swapped, or airborne
        if (remaining <= 0 || !holdingSword || (!player.onGround() && !player.horizontalCollision)) {
            GOUGE_TICKS.remove(player.getUUID());
            player.setData(ModAttachments.SWORD_ANCHORED, false);
            applyAnchorModifiers(player, false);
            return;
        }

        GOUGE_TICKS.put(player.getUUID(), remaining);

        // Smooth horizontal gouge drag
        Vec3 vel = player.getDeltaMovement();
        if (Math.abs(vel.x) > 0.01 || Math.abs(vel.z) > 0.01) {
            if (player.level() instanceof ServerLevel serverLevel) {
                BlockPos below = player.blockPosition().below();
                BlockState state = serverLevel.getBlockState(below);

                if (!state.isAir()) {
                    // Spawn ground chunks flying up behind you
                    serverLevel.sendParticles(
                            new BlockParticleOption(ParticleTypes.BLOCK, state),
                            player.getX(), player.getY() + 0.05, player.getZ(),
                            4,          // particle count per tick
                            0.2, 0.05, 0.2, // spread
                            0.15        // speed
                    );

                    // Scrape sound every 4 ticks so it doesn't spam
                    if (player.tickCount % 4 == 0) {
                        serverLevel.playSound(
                                null,
                                below,
                                state.getSoundType(serverLevel, below, player).getHitSound(),
                                SoundSource.PLAYERS,
                                0.5F,
                                0.85F
                        );
                    }
                }
            }
            double drag = 0.92;
            player.setDeltaMovement(vel.x * drag, vel.y, vel.z * drag);
            player.hurtMarked = true;
        }
    }

    private static void flingBackward(ServerPlayer player, float strength) {
        Vec3 look = player.getLookAngle();
        // 0.0 Y velocity so the player stays on the ground for the drag test
        Vec3 push = new Vec3(-look.x * strength, 0.0, -look.z * strength);
        player.setDeltaMovement(player.getDeltaMovement().add(push));
        player.hurtMarked = true;
    }
    private static final ResourceLocation ANCHOR_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "sword_anchor_speed");
    private static final ResourceLocation ANCHOR_KB_ID =
            ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "sword_anchor_knockback");
    public static void applyAnchorModifiers(Player player, boolean anchored) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance kb = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);

        if (speed != null) {
            speed.removeModifier(ANCHOR_SPEED_ID);
            if (anchored) {
                // -0.75 = heavy drag instead of complete freeze
                speed.addTransientModifier(new AttributeModifier(
                        ANCHOR_SPEED_ID, -0.75, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                ));
            }
        }
        if (kb != null) {
            kb.removeModifier(ANCHOR_KB_ID);
            if (anchored) {
                kb.addTransientModifier(new AttributeModifier(
                        ANCHOR_KB_ID, 0.85, AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }
    }


    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        HealingService.clear();
        WalkingSpeedService.clear(event.getServer().getPlayerList().getPlayers());
    }


    @SubscribeEvent
    public static void onJump(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!net.mintyparadice.dust.stamina.StaminaService.canMoveExhaustively(player)) {
                return;
            }
            MovementEffectService.jump(player);
        }
    }

}
