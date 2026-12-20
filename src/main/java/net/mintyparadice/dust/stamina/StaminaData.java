package net.mintyparadice.dust.stamina;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StaminaData(double current, long lastStopTick, boolean initialized, boolean delay, boolean draining,
                          boolean waterBob) {

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.DOUBLE.fieldOf("current").forGetter(StaminaData::current),
            Codec.LONG.fieldOf("last_stop_tick").forGetter(StaminaData::lastStopTick),
            Codec.BOOL.fieldOf("initialized").forGetter(StaminaData::initialized),
            Codec.BOOL.fieldOf("delay").forGetter(StaminaData::delay),
            Codec.BOOL.optionalFieldOf("draining", false).forGetter(StaminaData::draining),
            Codec.BOOL.optionalFieldOf("water_bob", false).forGetter(StaminaData::waterBob)
    ).apply(i, StaminaData::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaminaData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, StaminaData::current, ByteBufCodecs.VAR_LONG, StaminaData::lastStopTick,
            ByteBufCodecs.BOOL, StaminaData::initialized, ByteBufCodecs.BOOL, StaminaData::delay,
            ByteBufCodecs.BOOL, StaminaData::draining,
            ByteBufCodecs.BOOL, StaminaData::waterBob, StaminaData::new
    );


    public StaminaData() {
        this(0, -1, false, false, false, false);
    }


    public StaminaData(double current, long lastStopTick, boolean initialized, boolean delay, boolean waterBob) {
        this(current, lastStopTick, initialized, delay, false, waterBob);
    }

}
