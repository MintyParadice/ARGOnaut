package net.mintyparadice.dust.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Block.class, remap = false)
public abstract class BlockExhaustionMixin {

    @Redirect(method = "playerDestroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V", remap = false), remap = false)
    private void dust$ignoreMiningExhaustion(Player player, float amount) {
    }

}
