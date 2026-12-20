package net.mintyparadice.dust.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.mintyparadice.dust.hunger.FoodDataOwner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerFoodDataMixin {

    @Shadow(remap = false)
    protected FoodData foodData;


    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;FLcom/mojang/authlib/GameProfile;)V", at = @At(value = "TAIL", remap = false), remap = false)
    private void dust$bindFoodData(Level level, net.minecraft.core.BlockPos position, float yRot, GameProfile profile, CallbackInfo ci) {
        ((FoodDataOwner) foodData).dust$setOwner((Player) (Object) this);
    }

}
