package net.mintyparadice.dust.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.mintyparadice.dust.Config;
import net.mintyparadice.dust.registry.ModAttachments;
import net.mintyparadice.dust.stamina.StaminaService;

/**
 * Source-aligned hunger, sprint fade, and stamina presentation.
 */
public final class SurvivalOverlays {

    private SurvivalOverlays() {
    }


    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        var player = minecraft.player;
        int food = player.getFoodData().getFoodLevel();
        renderTexture(
                graphics, ResourceLocation.fromNamespaceAndPath("dust", "textures/overlay/damage.png"),
                HealthOverlayState.damageOpacity(delta.getGameTimeDeltaPartialTick(false))
        );
        renderTexture(
                graphics, ResourceLocation.fromNamespaceAndPath("dust", "textures/overlay/low_hp.png"),
                HealthOverlayState.lowHealthOpacity(
                        player.getHealth(), player.getMaxHealth(), Config.LOW_HP_THRESHOLD_PERCENT.get(),
                        Config.LOW_HP_CRITICAL_PERCENT.get(), Config.LOW_HP_INITIAL_OPACITY.get(), Config.LOW_HP_MAX_OPACITY.get()
                )
        );
        int threshold = Config.HUNGER_ALERT_THRESHOLD.get();
        if (food <= threshold) {
            float opacity = threshold == 0 ? 0.6F : 0.03F + 0.57F * (threshold - food) / threshold;
            renderSprite(graphics, "overlay_hunger", opacity);
        }
        double walkingBoost = Math.max(0, player.getAttributeValue(net.mintyparadice.dust.registry.ModAttributes.WALKING_SPEED) - Config.WALKING_SPEED.get());
        float walkingOpacity = Config.WALKING_BOOST_MAXIMUM.get() <= 0 ? 0
                : (float) (Math.min(1, walkingBoost / Config.WALKING_BOOST_MAXIMUM.get()) * 0.5);
        float sprintOpacity = Math.max(MovementOverlayState.opacity(delta.getGameTimeDeltaPartialTick(false)), walkingOpacity);
        if (sprintOpacity > 0) {
            renderSprite(graphics, "overlay_sprinting", sprintOpacity);
        }
    }


    private static void renderTexture(GuiGraphics graphics, ResourceLocation texture, float opacity) {
        if (opacity <= 0) {
            return;
        }
        renderSprite(graphics, texture.getPath().endsWith("damage.png") ? "overlay_damage" : "overlay_low_hp", opacity);
    }


    public static void renderSprite(GuiGraphics graphics, String spriteName, float opacity) {
        if (opacity <= 0) {
            return;
        }
        ResourceLocation spriteId = ResourceLocation.fromNamespaceAndPath("dust", "hud/" + spriteName);
        TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(spriteId);
        graphics.blit(
                0, 0, 0, graphics.guiWidth(), graphics.guiHeight(), sprite,
                1.0F, 1.0F, 1.0F, Math.max(0.0F, Math.min(1.0F, opacity))
        );
    }


    public static void renderStamina(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        var player = minecraft.player;
        int width = graphics.guiWidth(), height = graphics.guiHeight();
        var stamina = player.getData(ModAttachments.STAMINA);
        double maximum = StaminaService.maximum(player);
        if (stamina.initialized() && maximum > 0 && stamina.current() < maximum) {
            int barWidth = Math.max(1, Math.round(32 * Config.STAMINA_BAR_SCALE.get().floatValue() * 0.6F));
            int barHeight = Math.max(1, Math.round(5 * Config.STAMINA_BAR_SCALE.get().floatValue() * 0.6F));
            int x = (width - barWidth) / 2 + Config.STAMINA_BAR_X_OFFSET.get();
            int y = height / 2 + 13 + Config.STAMINA_BAR_Y_OFFSET.get();
            int fill = (int) (barWidth * Math.max(0, Math.min(1, stamina.current() / maximum)));
            ResourceLocation background = ResourceLocation.fromNamespaceAndPath("dust", "hud/stamina_bar_background");
            ResourceLocation fillSprite = ResourceLocation.fromNamespaceAndPath(
                    "dust", stamina.draining() ? "hud/stamina_bar_fill_drain"
                            : stamina.delay() && !player.isSprinting() ? "hud/stamina_bar_fill_stop" : "hud/stamina_bar_fill"
            );
            graphics.blitSprite(background, x, y, barWidth, barHeight);
            if (fill > 0) {
                graphics.enableScissor(x, y, x + fill, y + barHeight);
                graphics.blitSprite(fillSprite, x, y, barWidth, barHeight);
                graphics.disableScissor();
            }
        }
    }

}
