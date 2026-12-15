package net.mintyparadice.dust;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mintyparadice.dust.item.FelRevolver;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = DUST.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    public record ReloadRevolverPayload() implements CustomPacketPayload {
        public static final Type<ReloadRevolverPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "reload_revolver"));

        public static final StreamCodec<ByteBuf, ReloadRevolverPayload> STREAM_CODEC =
                StreamCodec.unit(new ReloadRevolverPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                ReloadRevolverPayload.TYPE,
                ReloadRevolverPayload.STREAM_CODEC,
                ModNetworking::handleReloadOnServer
        );
    }

    private static void handleReloadOnServer(ReloadRevolverPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack mainHand = player.getMainHandItem();
            ItemStack offHand = player.getOffhandItem();

            if (mainHand.getItem() instanceof FelRevolver) {
                FelRevolver.tryLoadSingleBullet(player, mainHand);
            } else if (offHand.getItem() instanceof FelRevolver) {
                FelRevolver.tryLoadSingleBullet(player, offHand);
            }
        });
    }
}