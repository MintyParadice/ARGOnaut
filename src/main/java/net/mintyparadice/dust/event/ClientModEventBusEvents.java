package net.mintyparadice.dust.event;

import net.minecraft.resources.ResourceLocation;
import net.mintyparadice.dust.DUST;
import net.mintyparadice.dust.client.ClientFoodValueTooltip;
import net.mintyparadice.dust.client.SurvivalOverlays;
import net.mintyparadice.dust.tooltip.FoodValueTooltipData;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Mod-bus client registrations kept separate from server gameplay events.
 */
public final class ClientModEventBusEvents {

    private ClientModEventBusEvents() {
    }


    public static void register(RegisterGuiLayersEvent event) {
        event.registerBelowAll(ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "survival_overlays"), SurvivalOverlays::render);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "stamina_bar"), SurvivalOverlays::renderStamina);
    }


    public static void registerFoodTooltipComponent(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(FoodValueTooltipData.class, ClientFoodValueTooltip::new);
    }

}
