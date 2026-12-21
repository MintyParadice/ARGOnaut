package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.stamina.StaminaService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, remap = false)
public abstract class EntityStaminaMixin {

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true, remap = false)
    private void dust$blockExhaustedSwim(CallbackInfo ci) {
        if ((Object) this instanceof Player player && !StaminaService.canMoveExhaustively(player)) {
            player.setSwimming(false);
            ci.cancel();
        }
    }

}
