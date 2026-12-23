package com.example.danteinfernus;

import java.util.List;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DanteInfernus.MODID);

    // Saved with the player and kept after death
    public static final Supplier<AttachmentType<List<Sin>>> SINS = TYPES.register("sins",
            () -> AttachmentType.<List<Sin>>builder(() -> List.of())
                    .serialize(Sin.CODEC.listOf())
                    .copyOnDeath()
                    .build());

    // Scratch data for sin effects. Not saved, not copied on death.
    public static final Supplier<AttachmentType<SinState>> STATE = TYPES.register("sin_state",
            () -> AttachmentType.builder(() -> new SinState()).build());
}
