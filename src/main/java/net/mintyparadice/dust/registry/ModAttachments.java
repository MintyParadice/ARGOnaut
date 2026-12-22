package net.mintyparadice.dust.registry;

import net.minecraft.network.codec.ByteBufCodecs;
import net.mintyparadice.dust.DUST;
import net.mintyparadice.dust.hunger.ConfigAttributeBaseData;
import net.mintyparadice.dust.stamina.StaminaData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;

import java.util.function.Supplier;

import static net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES;

public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DUST.MOD_ID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<StaminaData>> STAMINA = ATTACHMENTS.register(
            "stamina", () -> AttachmentType.builder(StaminaData::new)
                    .serialize(StaminaData.CODEC).sync(StaminaData.STREAM_CODEC).build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ConfigAttributeBaseData>> CONFIG_ATTRIBUTE_BASES = ATTACHMENTS.register(
            "config_attribute_bases", () -> AttachmentType.builder(ConfigAttributeBaseData::new)
                    .serialize(ConfigAttributeBaseData.CODEC).copyOnDeath().build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SWORD_ANCHORED =
            ATTACHMENTS.register("sword_anchor", () -> AttachmentType.builder(() -> false)
                    .sync(ByteBufCodecs.BOOL)
                    .build());


    private ModAttachments() {

    }

}
