package net.mintyparadice.dust.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.mintyparadice.dust.DUST;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, DUST.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> HUNGER_DRAIN = register("hunger_drain");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOW_HUNGER = register("low_hunger");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPRINT_START = register("sprint_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> JUMP = register("jump");
    public static final DeferredHolder<SoundEvent, SoundEvent> MINOR_HEALING = register("minor_healing");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJOR_HEALING = register("major_healing");
    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_SHOT =
            register("revolver_shot");
    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_RELOAD =
            register("revolver_reload");


    private ModSounds() {
    }


    public static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, name)));
    }

}
