package com.example.danteinfernus.gate;

import com.example.danteinfernus.DanteInfernus;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModStructures {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, DanteInfernus.MODID);

    public static final Supplier<StructureProcessorType<GateDecayProcessor>> GATE_DECAY =
            PROCESSORS.register("gate_decay", () -> () -> GateDecayProcessor.CODEC);

    /** The overworld gate structure (defined in data/danteinfernus/worldgen/structure/gate.json). */
    public static final ResourceKey<Structure> GATE = ResourceKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "gate"));
}
