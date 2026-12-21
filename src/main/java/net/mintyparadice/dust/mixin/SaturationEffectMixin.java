package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodData;
import net.mintyparadice.dust.hunger.FoodGainMath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.world.effect.SaturationMobEffect", remap = false)
public abstract class SaturationEffectMixin {

    @Redirect(method = "applyEffectTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(IF)V", remap = false), remap = false)
    private void dust$applyFoodAttributes(FoodData data, int nutrition, float modifier, LivingEntity entity, int amplifier) {
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            double saturation = player.getAttributeValue(net.mintyparadice.dust.registry.ModAttributes.SATURATION_GAIN_MULTIPLIER);
            data.eat(FoodGainMath.adjustedHunger(player, nutrition), (float) (modifier * Math.max(0, Math.min(1024, saturation))));
        }
        else {
            data.eat(nutrition, modifier);
        }
    }

}
