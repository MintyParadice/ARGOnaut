package net.mintyparadice.dust.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.mintyparadice.dust.entity.BulletEntity;
import net.mintyparadice.dust.entity.ModEntities;
import net.mintyparadice.dust.registry.ModSounds;

import java.util.List;

public class FelRevolver extends Item {

    public static final int MAX_AMMO = 6;
    private static final int FIRE_COOLDOWN_TICKS = 5;       // 0.5 seconds between shots
    private static final int EMPTY_COOLDOWN_TICKS = 30;      // 1.5 seconds after the final shot
    private static final int LOAD_BULLET_COOLDOWN_TICKS = 4; // 0.2 seconds per bullet loaded

    public FelRevolver(Properties properties) {
        super(properties);
    }

    public static int getAmmo(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.AMMO.get(), MAX_AMMO);
    }

    public static void setAmmo(ItemStack stack, int ammo) {
        stack.set(ModDataComponents.AMMO.get(), Math.clamp(ammo, 0, MAX_AMMO));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int currentAmmo = getAmmo(stack);

        // Right-Click ONLY fires; if empty, play a dry-fire click instead of reloading
        if (currentAmmo <= 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 1.0F, 1.5F);
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Empty! Press [R] to load")
                        .withStyle(ChatFormatting.RED), true);
            }
            player.getCooldowns().addCooldown(this, 6);
            return InteractionResultHolder.fail(stack);
        }

        // Fire shot
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.REVOLVER_SHOT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

        int remaining = currentAmmo - 1;

        if (!level.isClientSide) {
            BulletEntity bullet = new BulletEntity(ModEntities.BULLET.get(), player, level);
            bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 5.0F, 0.5F);
            bullet.setNoGravity(true);
            level.addFreshEntity(bullet);

            setAmmo(stack, remaining);
            player.displayClientMessage(
                    Component.literal("Ammo: " + remaining + " / " + MAX_AMMO)
                            .withStyle(remaining == 0 ? ChatFormatting.RED : ChatFormatting.GOLD),
                    true
            );
        }

        int cooldown = (remaining == 0) ? EMPTY_COOLDOWN_TICKS : FIRE_COOLDOWN_TICKS;
        player.getCooldowns().addCooldown(this, cooldown);
        player.awardStat(Stats.ITEM_USED.get(this));

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // Called on the server when the player presses the R keybind
    public static void tryLoadSingleBullet(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof FelRevolver revolver)) return;
        if (player.getCooldowns().isOnCooldown(revolver)) return;

        int currentAmmo = getAmmo(stack);
        if (currentAmmo >= MAX_AMMO) return;

        Level level = player.level();

        if (player.getAbilities().instabuild) {
            int newAmmo = currentAmmo + 1;
            setAmmo(stack, newAmmo);
            player.displayClientMessage(
                    Component.literal("Loaded (" + newAmmo + " / " + MAX_AMMO + ")")
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.REVOLVER_RELOAD.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(revolver, LOAD_BULLET_COOLDOWN_TICKS);
            return;
        }

        if (!hasBullet(player)) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 1.0F, 1.5F);
            player.displayClientMessage(Component.literal("Out of bullets!").withStyle(ChatFormatting.RED), true);
            player.getCooldowns().addCooldown(revolver, 6);
            return;
        }

        int newAmmo = currentAmmo + 1;
        consumeOneBullet(player);
        setAmmo(stack, newAmmo);
        player.displayClientMessage(
                Component.literal("Loaded (" + newAmmo + " / " + MAX_AMMO + ")")
                        .withStyle(ChatFormatting.GREEN),
                true
        );

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.REVOLVER_RELOAD.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.getCooldowns().addCooldown(revolver, LOAD_BULLET_COOLDOWN_TICKS);
    }

    private static boolean hasBullet(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.BULLET.get())) {
                return true;
            }
        }
        return false;
    }

    private static void consumeOneBullet(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (invStack.is(ModItems.BULLET.get())) {
                invStack.shrink(1);
                return;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int ammo = getAmmo(stack);
        tooltip.add(Component.literal("Cylinder: " + ammo + " / " + MAX_AMMO)
                .withStyle(ammo > 0 ? ChatFormatting.GRAY : ChatFormatting.RED));
        tooltip.add(Component.literal("Press [R] to load 1 bullet")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}