package net.mintyparadice.dust.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.client.HungerClientState;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.hunger.HungerCapacity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the fixed vanilla food row with an attribute-sized hunger bar.
 */
@Mixin(value = Gui.class, remap = false)
public abstract class HudFoodMixin {

    @Shadow(remap = false)
    private int rightHeight;


    private static void blitPreview(GuiGraphics graphics, ResourceLocation id, int x, int y, float alpha) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(id);
        graphics.blit(x, y, 0, 9, 9, sprite, 1.0F, 1.0F, 1.0F, alpha);
    }


    @Inject(method = "renderFood(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;II)V",
            at = @At(value = "HEAD", remap = false), cancellable = true, remap = false)
    private void dust$renderVariableFoodBar(GuiGraphics graphics, Player player, int y, int xRight, CallbackInfo ci) {
        int maximum = HungerCapacity.getMaxHunger(player);
        int count = HungerCapacity.getIconCount(maximum);
        int rows = HungerCapacity.getRowCount(maximum);
        int spacing = HungerCapacity.getRowSpacing(rows);
        ResourceLocation empty = ResourceLocation.withDefaultNamespace("hud/food_empty");
        ResourceLocation full = ResourceLocation.withDefaultNamespace("hud/food_full");
        ResourceLocation half = ResourceLocation.withDefaultNamespace("hud/food_half");
        if (player.hasEffect(MobEffects.HUNGER)) {
            empty = ResourceLocation.withDefaultNamespace("hud/food_empty_hunger");
            full = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
            half = ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
        }
        ResourceLocation saturationFull = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_saturation");
        ResourceLocation saturationHalf = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_saturation_half");
        ResourceLocation restoreFull = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_restore");
        ResourceLocation restoreHalf = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_restore_half");
        ResourceLocation lossFull = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_loss");
        ResourceLocation lossHalf = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_loss_half");
        ResourceLocation saturationRestoreFull = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_saturation_restore");
        ResourceLocation saturationRestoreHalf = ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_saturation_restore_half");
        int food = player.getFoodData().getFoodLevel();
        int saturation = Math.min(food, (int) player.getFoodData().getSaturationLevel());
        FoodProperties held = player.getMainHandItem().get(DataComponents.FOOD);
        if (held == null) {
            held = player.getOffhandItem().get(DataComponents.FOOD);
        }
        FoodGainMath.Preview preview = held != null && player.canEat(held.canAlwaysEat()) ? FoodGainMath.preview(player, held) : null;
        int previewFood = preview == null ? food : Math.min(maximum, food + preview.addedHunger());
        int previewSaturation = preview == null ? saturation : Math.min(previewFood, (int) preview.resultingSaturation());
        long previewPhase = System.currentTimeMillis() % 2000L;
        float previewAlpha = previewPhase <= 1000L ? previewPhase / 1000.0F : (2000L - previewPhase) / 1000.0F;
        for (int i = 0; i < count; i++) {
            int row = i / 10, col = i % 10;
            int x = xRight - col * 8 - 9, yy = y - row * spacing;
            graphics.blitSprite(empty, x, yy, 9, 9);
            int points = Math.max(0, Math.min(2, food - i * 2));
            if (points == 2) {
                graphics.blitSprite(full, x, yy, 9, 9);
            }
            else if (points == 1) {
                graphics.blitSprite(half, x, yy, 9, 9);
            }
            int projected = Math.max(0, Math.min(2, previewFood - i * 2));
            int sat = Math.max(0, Math.min(2, saturation - i * 2));
            if (sat > 0) {
                graphics.blitSprite(sat == 1 ? saturationHalf : saturationFull, x, yy, 9, 9);
            }
            float saturationFlash = HungerClientState.saturationRestoreAlpha(i);
            if (saturationFlash > 0) {
                blitPreview(graphics, sat == 1 ? saturationRestoreHalf : saturationRestoreFull, x, yy, saturationFlash);
            }
            int projectedSat = Math.max(0, Math.min(2, previewSaturation - i * 2));
            float restoreAlpha = HungerClientState.restoreAlpha(i);
            if (restoreAlpha > 0) {
                blitPreview(graphics, points == 1 ? restoreHalf : restoreFull, x, yy, restoreAlpha);
            }
            float lossAlpha = HungerClientState.lossAlpha(i);
            if (lossAlpha > 0) {
                blitPreview(graphics, points == 1 ? lossHalf : lossFull, x, yy, lossAlpha);
            }
            if (previewAlpha > 0 && (projected > points || projectedSat > sat)) {
                if (projected > points) {
                    blitPreview(graphics, projected == 1 ? half : full, x, yy, previewAlpha);
                }
                if (projectedSat > sat) {
                    blitPreview(graphics, projectedSat == 1 ? saturationHalf : saturationFull, x, yy, previewAlpha);
                }
            }
            if (player.level().getGameTime() % 40 < 20 && food <= Config.HUNGER_ALERT_THRESHOLD.get()) {
                graphics.blitSprite(ResourceLocation.fromNamespaceAndPath("dust", "hud/hunger_alert"), x, yy, 9, 9);
            }
        }
        this.rightHeight += (rows - 1) * spacing;
        ci.cancel();
    }

}
