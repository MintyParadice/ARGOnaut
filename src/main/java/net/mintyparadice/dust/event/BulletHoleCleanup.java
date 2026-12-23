package net.mintyparadice.dust.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.mintyparadice.dust.DUST;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

@EventBusSubscriber(modid = DUST.MOD_ID)
public class BulletHoleCleanup {

    private static final int MAX_LIFETIME_TICKS = 400; // 20 seconds (20 ticks = 1 second)

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        // Only run the check once per second (every 20 ticks) so it stays super lightweight
        if (serverLevel.getGameTime() % 20 != 0) return;

        List<? extends Display.ItemDisplay> decals = serverLevel.getEntities(
                EntityType.ITEM_DISPLAY,
                entity -> entity.getTags().contains("dust_bullet_hole") && entity.tickCount >= MAX_LIFETIME_TICKS
        );

        for (Display.ItemDisplay decal : decals) {
            decal.discard();
        }
    }
}