package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The mod's own sound events. Some point at a fitting vanilla sound through {@code sounds.json}
 * ({@code "type": "event"} entries); the creature sounds are Nico's recordings in {@code assets/sanguinaire/sounds/entity/}.
 * Replacing a placeholder only needs a new .ogg file and a change to {@code sounds.json}, no code.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Sanguinaire.MOD_ID);

    /** The needle going in when any serum is injected, into yourself or another player (Nico's recording). */
    public static final DeferredHolder<SoundEvent, SoundEvent> SERUM_INJECT = register("serum_inject");
    /** The heart racing as the serum spreads (played several times, faster and higher each time). */
    public static final DeferredHolder<SoundEvent, SoundEvent> SERUM_HEARTBEAT = register("serum_heartbeat");
    /** Bones cracking and shifting just before the change (Nico's three bone-break recordings, picked at random). */
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSFORMATION_CRACK = register("transformation_crack");
    /** The moment the body gives way and the transformation completes (the same bone breaks, deeper and louder). */
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSFORMATION_BURST = register("transformation_burst");

    /** A Goatman's claws landing: a heavy, low swipe. */
    public static final DeferredHolder<SoundEvent, SoundEvent> GOATMAN_SWIPE = register("goatman_swipe");

    /** Goatman breathing, looped for as long as the transformation lasts. */
    public static final DeferredHolder<SoundEvent, SoundEvent> GOATMAN_IDLE = register("goatman_idle");
    /** Goatman footstep. */
    public static final DeferredHolder<SoundEvent, SoundEvent> GOATMAN_STEP = register("goatman_step");
    /** Rotting Abomination groaning, looped for as long as the transformation lasts. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ABOMINATION_IDLE = register("abomination_idle");
    /** Rotting Abomination footstep. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ABOMINATION_STEP = register("abomination_step");
    /** Fade Hound ambient sound, played now and then like a vanilla mob's. */
    public static final DeferredHolder<SoundEvent, SoundEvent> FADEHOUND_AMBIENT = register("fadehound_ambient");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Sanguinaire.id(name)));
    }
}
