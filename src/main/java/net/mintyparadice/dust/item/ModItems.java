package net.mintyparadice.dust.item;

import net.minecraft.world.item.Item;
import net.mintyparadice.dust.DUST;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DUST.MOD_ID);

    public static final DeferredItem<Item> FELSHALE = ITEMS.register(
            "felshale",
            () -> new Item(new Item.Properties())
    );


    public static final DeferredItem<Item> FEL_REVOLVER = ITEMS.register("fel_revolver",
            () -> new FelRevolver(new Item.Properties()
                    .stacksTo(1)
                    .component(ModDataComponents.AMMO.get(), FelRevolver.MAX_AMMO)));

    public static final DeferredItem<Item> BULLET = ITEMS.register("bullet",
            () -> new Item(new Item.Properties()
                    .stacksTo(16)));

    public static final DeferredItem<Item> BULLET_HOLE = ITEMS.register("bullet_hole",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

}


