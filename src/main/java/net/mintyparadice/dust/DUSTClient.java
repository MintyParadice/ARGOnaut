package net.mintyparadice.dust;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Axis;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.mintyparadice.dust.client.HealthOverlayState;
import net.mintyparadice.dust.client.HungerClientState;
import net.mintyparadice.dust.client.MovementOverlayState;
import net.mintyparadice.dust.entity.ModEntities;
import net.mintyparadice.dust.entity.client.BulletRenderer;
import net.mintyparadice.dust.event.ClientModEventBusEvents;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.item.FelRevolver;
import net.mintyparadice.dust.registry.ModAttachments;
import net.mintyparadice.dust.tooltip.FoodValueTooltipData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value = DUST.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = DUST.MOD_ID, value = Dist.CLIENT)
public class DUSTClient {

    public DUSTClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(ClientModEventBusEvents::register);
        modEventBus.addListener(ClientModEventBusEvents::registerFoodTooltipComponent);
    }

    public static final KeyMapping RELOAD_KEY = new KeyMapping(
            "key.dust.reload",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.dust"
    );

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        //event.registerEntityRenderer(ModEntities.BULLET.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BULLET.get(), BulletRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(RELOAD_KEY);
    }

    @EventBusSubscriber(modid = DUST.MOD_ID, value = Dist.CLIENT)
    public static class ClientGameEvents {

        @SubscribeEvent
        public static void onRenderHand(RenderHandEvent event) {
            if (event.getHand() != InteractionHand.MAIN_HAND) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (!Boolean.TRUE.equals(mc.player.getData(ModAttachments.SWORD_ANCHORED))) return;

            PoseStack pose = event.getPoseStack();
            pose.translate(0.0, 0.15, -0.2);          // Pull slightly up and forward into view
            pose.mulPose(Axis.XP.rotationDegrees(-35.0F)); // Tilt forward/down without dropping off-screen
            pose.mulPose(Axis.ZP.rotationDegrees(15.0F));
        }


        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            while (RELOAD_KEY.consumeClick()) {
                if (mc.player != null && (mc.player.getMainHandItem().getItem() instanceof FelRevolver
                        || mc.player.getOffhandItem().getItem() instanceof FelRevolver)) {
                    PacketDistributor.sendToServer(new ModNetworking.ReloadRevolverPayload());
                }
            }
            HungerClientState.tick(mc);
            MovementOverlayState.tick(mc.player != null && mc.player.isSprinting());
        }

        @SubscribeEvent
        public static void addFoodTooltipValues(RenderTooltipEvent.GatherComponents event) {
            FoodProperties food = event.getItemStack().get(DataComponents.FOOD);
            if (food == null) {
                return;
            }
            Player player = Minecraft.getInstance().player;
            int hunger = player == null ? food.nutrition() : FoodGainMath.adjustedHunger(player, food.nutrition());
            float saturation = player == null ? food.saturation() : FoodGainMath.adjustedSaturation(player, food.saturation());
            event.getTooltipElements().add(Either.right(new FoodValueTooltipData(hunger, Math.round(saturation))));
        }

        @SubscribeEvent
        public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            MovementOverlayState.reset();
            HealthOverlayState.reset();
        }
    }
}