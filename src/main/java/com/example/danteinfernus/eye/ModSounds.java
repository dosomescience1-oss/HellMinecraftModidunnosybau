package com.example.danteinfernus.eye;

import com.example.danteinfernus.DanteInfernus;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, DanteInfernus.MODID);

    /** The Infernum Eye's call. Which sound file it plays is set in assets/danteinfernus/sounds.json. */
    public static final Supplier<SoundEvent> EYE_CALL = SOUNDS.register("eye_call",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "eye_call")));
}
