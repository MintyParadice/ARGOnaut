package net.mintyparadice.dust.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.mintyparadice.dust.tooltip.FoodValueTooltipData;
import org.joml.Matrix4f;

/**
 * Renders adjusted food values with hunger and saturation icons.
 */
public final class ClientFoodValueTooltip implements ClientTooltipComponent {

    private static final int ICON = 9;
    private static final int GAP = 3;
    private final FoodValueTooltipData data;


    public ClientFoodValueTooltip(FoodValueTooltipData data) {
        this.data = data;
    }


    private static void drawSprite(GuiGraphics graphics, ResourceLocation id, int x, int y) {
        TextureAtlasSprite sprite = net.minecraft.client.Minecraft.getInstance().getGuiSprites().getSprite(id);
        graphics.blit(x, y, 0, ICON, ICON, sprite);
    }


    @Override
    public int getHeight() {
        return 20;
    }


    @Override
    public int getWidth(Font font) {
        return ICON + GAP + Math.max(
                font.width("+" + data.hunger() + " (Hunger)"),
                font.width("+" + data.saturation() + " (Saturation)")
        );
    }


    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        font.drawInBatch(
                FormattedCharSequence.forward("+" + data.hunger() + " (Hunger)", net.minecraft.network.chat.Style.EMPTY),
                x + ICON + GAP, y, 0xFFAAAAAA, true, matrix, buffer, Font.DisplayMode.NORMAL, 0, 15728880
        );
        font.drawInBatch(
                FormattedCharSequence.forward("+" + data.saturation() + " (Saturation)", net.minecraft.network.chat.Style.EMPTY),
                x + ICON + GAP, y + 10, 0xFFAAAAAA, true, matrix, buffer, Font.DisplayMode.NORMAL, 0, 15728880
        );
    }


    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        drawSprite(graphics, ResourceLocation.withDefaultNamespace("hud/food_full"), x, y);
        drawSprite(graphics, ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_and_saturation"), x, y + 10);
    }

}
