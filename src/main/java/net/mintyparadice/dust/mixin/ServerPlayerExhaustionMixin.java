package net.mintyparadice.dust.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ServerPlayer.class, remap = false)
public abstract class ServerPlayerExhaustionMixin {

    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 0, remap = false), remap = false)
    private void dust$ignoreSwim1(ServerPlayer p, float amount) {
    }


    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 1, remap = false), remap = false)
    private void dust$ignoreSwim2(ServerPlayer p, float amount) {
    }


    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 2, remap = false), remap = false)
    private void dust$ignoreWaterWalk(ServerPlayer p, float amount) {
    }


    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 3, remap = false), remap = false)
    private void dust$ignoreSprint(ServerPlayer p, float amount) {
    }


    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 4, remap = false), remap = false)
    private void dust$ignoreCrouch(ServerPlayer p, float amount) {
    }


    @Redirect(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 5, remap = false), remap = false)
    private void dust$ignoreWalk(ServerPlayer p, float amount) {
    }

}
