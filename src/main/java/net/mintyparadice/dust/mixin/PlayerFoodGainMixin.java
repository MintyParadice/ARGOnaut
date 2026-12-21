package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.hunger.HungerCapacity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerFoodGainMixin {

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V", remap = false), remap = false)
    private void dust$disablePeacefulHealing(Player player, float amount) {
    }


    @ModifyArg(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;setFoodLevel(I)V", remap = false), index = 0, remap = false)
    private int dust$adjustPeacefulFood(int value) {
        Player player = (Player) (Object) this;
        int old = player.getFoodData().getFoodLevel();
        return HungerCapacity.clampFoodLevel((long) old + FoodGainMath.adjustedHunger(player, value - old), HungerCapacity.getMaxHunger(player));
    }


    @ModifyArg(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;setSaturation(F)V", remap = false), index = 0, remap = false)
    private float dust$adjustPeacefulSaturation(float value) {
        Player player = (Player) (Object) this;
        float old = player.getFoodData().getSaturationLevel();
        return Math.max(0, Math.min(player.getFoodData().getFoodLevel(), old + FoodGainMath.adjustedSaturation(player, value - old)));
    }

}
