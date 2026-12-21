package net.mintyparadice.dust;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.mintyparadice.dust.client.HungerClientState;
import net.mintyparadice.dust.client.MovementOverlayState;
import net.mintyparadice.dust.event.ClientModEventBusEvents;
import net.mintyparadice.dust.hunger.FoodGainMath;
import net.mintyparadice.dust.tooltip.FoodValueTooltipData;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.mintyparadice.dust.entity.ModEntities;
import net.mintyparadice.dust.item.FelRevolver;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = DUST.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DUSTClient {

    public DUSTClient(IEventBus modEventBus, ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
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
        event.registerEntityRenderer(ModEntities.BULLET.get(), ThrownItemRenderer::new);
    }


    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(RELOAD_KEY);
    }

    @EventBusSubscriber(modid = DUST.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ClientGameEvents {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            while (RELOAD_KEY.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && (mc.player.getMainHandItem().getItem() instanceof FelRevolver
                        || mc.player.getOffhandItem().getItem() instanceof FelRevolver)) {
                    PacketDistributor.sendToServer(new ModNetworking.ReloadRevolverPayload());
                }
            }
        }
    }


    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        HungerClientState.tick(mc);
        MovementOverlayState.tick(mc.player != null && mc.player.isSprinting());
    }


    @SubscribeEvent
    static void addFoodTooltipValues(RenderTooltipEvent.GatherComponents event) {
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
    static void onClientLogout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        MovementOverlayState.reset();
        net.mintyparadice.dust.client.HealthOverlayState.reset();
    }

}
