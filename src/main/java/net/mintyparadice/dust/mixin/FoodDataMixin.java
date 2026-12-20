package net.mintyparadice.dust.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.mintyparadice.dust.healing.HealingService;
import net.mintyparadice.dust.hunger.*;
import net.mintyparadice.dust.registry.ModAttributes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FoodData.class, remap = false)
public abstract class FoodDataMixin implements FoodDataOwner {

    @Shadow(remap = false)
    private int foodLevel;
    @Shadow(remap = false)
    private float saturationLevel;
    @Unique
    private Player dust$owner;


    @Override
    public void dust$setOwner(Player player) {
        dust$owner = player;
    }


    @Override
    public Player dust$getOwner() {
        return dust$owner;
    }


    @Inject(method = "add(IF)V", at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$capFoodAndSaturation(int food, float saturation, CallbackInfo ci) {
        int maximum = dust$owner == null ? HungerCapacity.DEFAULT_HUNGER : HungerCapacity.getMaxHunger(dust$owner);
        foodLevel = HungerCapacity.clampFoodLevel((long) foodLevel + food, maximum);
        saturationLevel = Math.max(0, Math.min(saturationLevel + saturation, foodLevel));
        dust$updateHealingPenalty();
        ci.cancel();
    }


    @Inject(method = "setFoodLevel(I)V", at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$capDirectFoodLevel(int level, CallbackInfo ci) {
        int maximum = dust$owner == null ? HungerCapacity.DEFAULT_HUNGER : HungerCapacity.getMaxHunger(dust$owner);
        foodLevel = HungerCapacity.clampFoodLevel(level, maximum);
        dust$updateHealingPenalty();
        ci.cancel();
    }


    @Inject(method = "needsFood()Z", at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$needsFood(CallbackInfoReturnable<Boolean> cir) {
        int maximum = dust$owner == null ? HungerCapacity.DEFAULT_HUNGER : HungerCapacity.getMaxHunger(dust$owner);
        cir.setReturnValue(foodLevel < maximum);
    }


    @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At(value = "TAIL", remap = false), remap = false)
    private void dust$clampLoadedFood(CompoundTag tag, CallbackInfo ci) {
        if (dust$owner != null) {
            foodLevel = HungerCapacity.clampFoodLevel(foodLevel, HungerCapacity.getMaxHunger(dust$owner));
            saturationLevel = Math.min(saturationLevel, foodLevel);
            dust$updateHealingPenalty();
        }
    }


    @Inject(method = "eat(IF)V", at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$scaleFoodGain(int food, float saturationModifier, CallbackInfo ci) {
        if (dust$owner == null) {
            return;
        }
        double hunger = dust$owner.getAttributeValue(ModAttributes.HUNGER_GAIN_MULTIPLIER);
        double saturation = dust$owner.getAttributeValue(ModAttributes.SATURATION_GAIN_MULTIPLIER);
        int adjustedFood = (int) Math.round(food * Math.max(0, Math.min(1024, hunger)));
        float adjustedSaturation = (float) (adjustedFood * saturationModifier * 2.0 * Math.max(0, Math.min(1024, saturation)));
        add(adjustedFood, adjustedSaturation);
        ci.cancel();
    }


    @Inject(method = "eat(Lnet/minecraft/world/food/FoodProperties;)V", at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$scaleFoodProperties(FoodProperties food, CallbackInfo ci) {
        if (dust$owner == null) {
            return;
        }
        FoodProperties adjusted = FoodGainMath.adjustedFood(dust$owner, food);
        add(adjusted.nutrition(), adjusted.saturation());
        ci.cancel();
    }


    @Shadow(remap = false)
    private void add(int food, float saturation) {
    }


    @Redirect(method = "tick(Lnet/minecraft/world/entity/player/Player;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V", remap = false), remap = false)
    private void dust$disableVanillaRegeneration(Player player, float amount) {
    }


    @Redirect(method = "tick(Lnet/minecraft/world/entity/player/Player;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V", remap = false), remap = false)
    private void dust$disableVanillaHealingExhaustion(FoodData data, float amount) {
    }


    @Unique
    private void dust$updateHealingPenalty() {
        if (dust$owner instanceof ServerPlayer player) {
            HealingService.updateHungerPenalty(player);
        }
    }

}
