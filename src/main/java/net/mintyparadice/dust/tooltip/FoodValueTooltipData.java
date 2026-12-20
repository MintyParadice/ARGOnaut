package net.mintyparadice.dust.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

/**
 * Adjusted hunger and saturation values shown in food tooltips.
 */
public record FoodValueTooltipData(int hunger, int saturation) implements TooltipComponent {

}
