package net.mintyparadice.dust.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.registry.ModSounds;

/**
 * Per-client food-bar transition and low-hunger feedback state.
 */
public final class HungerClientState {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final int[] restore = new int[512];
    private static final int[] loss = new int[512];
    private static final int[] saturationRestore = new int[512];
    private static Player player;
    private static int food, lowTicks, nextLowDelay = 400;
    private static float saturation;


    private HungerClientState() {
    }


    public static void tick(Minecraft mc) {
        Player p = mc.player;
        if (p == null || mc.level == null) {
            player = null;
            lowTicks = 0;
            return;
        }
        int value = p.getFoodData().getFoodLevel();
        if (p != player) {
            HealthOverlayState.reset();
        }
        HealthOverlayState.tick(
                p.getHealth(), Config.DAMAGE_OVERLAY_FADE_IN_TICKS.get(),
                Config.DAMAGE_OVERLAY_FADE_OUT_TICKS.get(), Config.DAMAGE_OVERLAY_MAX_OPACITY.get().floatValue()
        );
        float currentSaturation = p.getFoodData().getSaturationLevel();
        if (p != player) {
            player = p;
            food = value;
            saturation = currentSaturation;
            java.util.Arrays.fill(restore, 0);
            java.util.Arrays.fill(loss, 0);
            java.util.Arrays.fill(saturationRestore, 0);
        }
        else if (value != food) {
            int low = Math.min(food, value), high = Math.max(food, value);
            for (int point = low + 1; point <= high; point++) {
                int icon = (point - 1) / 2;
                if (icon < restore.length) {
                    if (value > food) {
                        restore[icon] = 10;
                        loss[icon] = 0;
                    }
                    else {
                        loss[icon] = 60;
                        restore[icon] = 0;
                    }
                }
            }
            if (value < food) {
                sound(mc, ModSounds.HUNGER_DRAIN.get());
            }
            food = value;
        }
        if (currentSaturation > saturation) {
            int before = Math.max(0, (int) saturation), after = Math.max(0, (int) currentSaturation);
            for (int point = before + 1; point <= after; point++) {
                int icon = (point - 1) / 2;
                if (icon < saturationRestore.length) {
                    saturationRestore[icon] = 10;
                }
            }
        }
        saturation = currentSaturation;
        for (int i = 0; i < restore.length; i++) {
            if (restore[i] > 0) {
                restore[i]--;
            }
            if (loss[i] > 0) {
                loss[i]--;
            }
            if (saturationRestore[i] > 0) {
                saturationRestore[i]--;
            }
        }
        if (value <= Config.HUNGER_ALERT_THRESHOLD.get()) {
            if (++lowTicks >= nextLowDelay) {
                sound(mc, ModSounds.LOW_HUNGER.get());
                lowTicks = 0;
                nextLowDelay = 240 + RANDOM.nextInt(561);
            }
        }
        else {
            lowTicks = 0;
        }
    }


    private static void sound(Minecraft mc, net.minecraft.sounds.SoundEvent event) {
        if (mc.player != null) {
            mc.getSoundManager().play(new SimpleSoundInstance(event, SoundSource.PLAYERS, 0.45F, 0.8F + RANDOM.nextFloat() * 0.4F, RANDOM, mc.player.blockPosition()));
        }
    }


    public static float restoreAlpha(int i) {
        return i >= 0 && i < restore.length ? restore[i] / 10.0F : 0;
    }


    public static float lossAlpha(int i) {
        return i >= 0 && i < loss.length ? Math.min(1, loss[i] / 40.0F) : 0;
    }


    public static float saturationRestoreAlpha(int i) {
        return i >= 0 && i < saturationRestore.length ? saturationRestore[i] / 10.0F : 0;
    }

}
