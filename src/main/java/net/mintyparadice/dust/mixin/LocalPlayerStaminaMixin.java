package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.stamina.StaminaService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.minecraft.client.player.LocalPlayer", remap = false)
public abstract class LocalPlayerStaminaMixin {

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = org.spongepowered.asm.mixin.injection.At.Shift.AFTER), remap = false)
    private void dust$clearExhaustedJump(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (!StaminaService.canMoveExhaustively(player)) {
            player.setJumping(false);
        }
    }

}
