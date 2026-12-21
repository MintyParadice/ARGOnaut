package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.movement.MovementSpeedModifierService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMovementSpeedMixin {

    @Inject(method = "aiStep", at = @At(value = "HEAD", remap = false), remap = false)
    private void dust$reconcileMovement(CallbackInfo ci) {
        MovementSpeedModifierService.reconcile((Player) (Object) this);
    }

}
