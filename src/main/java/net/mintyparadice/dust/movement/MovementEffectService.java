package net.mintyparadice.dust.movement;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.mintyparadice.dust.registry.ModSounds;

import java.util.*;

/**
 * Emits lightweight sprint and jump feedback on the server.
 */
public final class MovementEffectService {

    private static final Set<UUID> SPRINTING = new HashSet<>();


    private MovementEffectService() {
    }


    public static void tick(ServerPlayer player, boolean trailTick) {
        boolean was = SPRINTING.contains(player.getUUID());
        if (player.isSprinting() && player.isAlive() && !player.isSpectator()) {
            SPRINTING.add(player.getUUID());
            if (!was) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SPRINT_START.get(), SoundSource.PLAYERS, 0.2F, 1.0F);
                if (player.onGround() && !player.isSwimming()) {
                    player.serverLevel().sendParticles(
                            ParticleTypes.DUST_PLUME, player.getX(), player.getY(), player.getZ(),
                            Math.max(1, Math.round(10 * player.getBbWidth() * player.getBbHeight())),
                            player.getBbWidth() * 0.5, player.getBbHeight() * 0.5, player.getBbWidth() * 0.5, 0.01
                    );
                }
            }
        }
        else {
            SPRINTING.remove(player.getUUID());
        }
        if (trailTick && player.isAlive() && !player.isSpectator() && player.isSprinting() && player.onGround() && !player.isSwimming()) {
            player.serverLevel().sendParticles(
                    ParticleTypes.DUST_PLUME, player.getX(), player.getY() + 0.1, player.getZ(),
                    1, player.getBbWidth() * 0.4, 0.08, player.getBbWidth() * 0.4, 0.01
            );
        }
    }


    public static void jump(ServerPlayer player) {
        double spread = player.getBbWidth() * 0.5;
        player.serverLevel().sendParticles(
                ParticleTypes.DUST_PLUME, player.getX(), player.getY() + 0.1, player.getZ(),
                Math.max(1, Math.round(10 * player.getBbWidth())), spread, 0, spread, 0.01
        );
        player.level().playSound(
                null, player.getX(), player.getY(), player.getZ(),
                ModSounds.JUMP.get(), SoundSource.PLAYERS, 0.2F, 1.0F
        );
    }


    public static void remove(ServerPlayer player) {
        SPRINTING.remove(player.getUUID());
    }

}
