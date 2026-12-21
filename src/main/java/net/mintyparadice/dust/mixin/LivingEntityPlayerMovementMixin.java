package net.mintyparadice.dust.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.mintyparadice.dust.movement.MovementSpeedModifierService;
import net.mintyparadice.dust.stamina.StaminaService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntity.class, remap = false)
public abstract class LivingEntityPlayerMovementMixin {

    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true, remap = false)
    private void dust$gateSprint(boolean sprinting, CallbackInfo ci) {
        if (!((Object) this instanceof Player p)) {
            return;
        }
        if (sprinting && !StaminaService.canMoveExhaustively(p)) {
            ci.cancel();
            return;
        }
        if (!sprinting && p.isSprinting() && p instanceof ServerPlayer serverPlayer) {
            StaminaService.stopSprinting(serverPlayer);
        }
    }


    @Inject(method = "setSprinting", at = @At("TAIL"), remap = false)
    private void dust$reconcile(boolean sprinting, CallbackInfo ci) {
        if ((Object) this instanceof Player p) {
            MovementSpeedModifierService.reconcile(p);
        }
    }


    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true, remap = false)
    private void dust$gateJump(CallbackInfo ci) {
        if ((Object) this instanceof Player p && !StaminaService.canMoveExhaustively(p)) {
            ci.cancel();
        }
    }


    @Redirect(method = "jumpFromGround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"), remap = false)
    private void dust$removeSprintJumpBoost(LivingEntity entity, Vec3 delta) {
        if (!(entity instanceof Player)) {
            entity.addDeltaMovement(delta);
        }
    }

}
