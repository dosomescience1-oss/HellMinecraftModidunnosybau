package com.example.danteinfernus.gate;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/** Removes {@link GateDecay#MISSING_COUNT} blocks from the gate while it is being placed. */
public class GateDecayProcessor extends StructureProcessor {
    public static final MapCodec<GateDecayProcessor> CODEC = MapCodec.unit(GateDecayProcessor::new);

    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructures.GATE_DECAY.get();
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos offset, BlockPos pos,
            List<StructureBlockInfo> original, List<StructureBlockInfo> processed, StructurePlaceSettings settings) {
        Set<BlockPos> missing = new HashSet<>();
        for (StructureBlockInfo info : GateDecay.pickMissing(processed, offset)) missing.add(info.pos());

        List<StructureBlockInfo> result = new ArrayList<>(processed.size());
        for (StructureBlockInfo info : processed) {
            // placed as air, so the gap is really empty even if the ground was there before
            result.add(missing.contains(info.pos())
                    ? new StructureBlockInfo(info.pos(), Blocks.AIR.defaultBlockState(), null)
                    : info);
        }
        return result;
    }
}
