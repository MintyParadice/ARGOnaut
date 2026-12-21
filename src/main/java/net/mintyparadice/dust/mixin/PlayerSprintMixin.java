package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.stamina.StaminaService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.player.LocalPlayer", remap = false)
@Pseudo
public abstract class PlayerSprintMixin {

    @Inject(method = "hasEnoughFoodToStartSprinting()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void dust$staminaGate(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(StaminaService.canMoveExhaustively((Player) (Object) this));
    }

}
