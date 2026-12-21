package net.mintyparadice.dust.hunger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Remembers the last configured base so other mods' changes are preserved.
 */
public final class ConfigAttributeBaseData {

    public static final Codec<ConfigAttributeBaseData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).fieldOf("values").forGetter(data -> data.values)
    ).apply(instance, ConfigAttributeBaseData::new));

    private final Map<String, Double> values;


    public ConfigAttributeBaseData() {
        this(new HashMap<>());
    }


    private ConfigAttributeBaseData(Map<String, Double> values) {
        this.values = new HashMap<>(values);
    }


    public Double get(String key) {
        return values.get(key);
    }


    public void put(String key, double value) {
        values.put(key, value);
    }

}
