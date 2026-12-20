package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.registry.ModAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerExhaustionMixin {

    @ModifyVariable(method = "causeFoodExhaustion(F)V", at = @At(value = "HEAD", remap = false), argsOnly = true, remap = false)
    private float dust$reduceExhaustion(float amount) {
        Player player = (Player) (Object) this;
        return (float) (amount / FoodGainMath.safeDivisor(player.getAttributeValue(ModAttributes.EXHAUSTION_REDUCTION)));
    }


    @Redirect(method = "jumpFromGround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V", ordinal = 0, remap = false), remap = false)
    private void dust$ignoreSprintJumpExhaustion(Player player, float amount) {
    }


    @Redirect(method = "jumpFromGround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V", ordinal = 1, remap = false), remap = false)
    private void dust$ignoreJumpExhaustion(Player player, float amount) {
    }


    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V", remap = false), remap = false)
    private void dust$ignoreDamageExhaustion(Player player, float amount) {
    }


    @Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V", remap = false), remap = false)
    private void dust$ignoreAttackExhaustion(Player player, float amount) {
    }

}
