package net.mintyparadice.dust.hunger;

import net.minecraft.world.entity.player.Player;

public interface FoodDataOwner {

    void dust$setOwner(Player player);

    Player dust$getOwner();

}
