package net.mintyparadice.dust.mixin;

import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.mintyparadice.dust.stamina.StaminaService;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerGamePacketListenerImpl.class, remap = false)
public abstract class ServerPlayerInputMixin {

    @Shadow(remap = false)
    public ServerPlayer player;
    @Unique
    private boolean dust$wasJumping;
    @Unique
    private int dust$waterContact = -10;
    @Unique
    private boolean dust$waterBob;


    @Inject(method = "handlePlayerInput", at = @At("HEAD"), remap = false)
    private void dust$chargeWaterBob(ServerboundPlayerInputPacket packet, CallbackInfo ci) {
        boolean touching = StaminaService.isWaterBobEligible(player);
        if (touching) {
            dust$waterContact = player.tickCount;
        }
        boolean recent = player.tickCount - dust$waterContact <= 2;
        if (packet.isJumping() && !dust$wasJumping && recent) {
            StaminaService.onWaterBob(player);
            dust$waterBob = true;
        }
        if (dust$waterBob && (!packet.isJumping() || !recent)) {
            StaminaService.onWaterBobStopped(player);
            dust$waterBob = false;
        }
        dust$wasJumping = packet.isJumping();
    }

}
