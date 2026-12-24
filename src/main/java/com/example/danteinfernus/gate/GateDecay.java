package com.example.danteinfernus.gate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Decides which blocks of a freshly generated gate are missing. The choice depends only on the gate's blocks
 * and its position, so it can be recomputed at any time for any gate and never has to be stored.
 */
public class GateDecay {
    public static final int MISSING_COUNT = 10;

    /** Slabs, walls and fences are never removed; full blocks and stairs can be. */
    public static boolean removable(BlockState state) {
        return !state.isAir()
                && !(state.getBlock() instanceof SlabBlock)
                && !(state.getBlock() instanceof WallBlock)
                && !(state.getBlock() instanceof FenceBlock);
    }

    /** The blocks that are missing, with their positions and the state they should have. */
    public static List<StructureBlockInfo> pickMissing(List<StructureBlockInfo> blocks, BlockPos origin) {
        List<StructureBlockInfo> candidates = new ArrayList<>();
        for (StructureBlockInfo info : blocks) {
            if (removable(info.state())) candidates.add(info);
        }
        // fixed order first, so the same seed always gives the same result
        candidates.sort(Comparator.<StructureBlockInfo>comparingInt(i -> i.pos().getY())
                .thenComparingInt(i -> i.pos().getX())
                .thenComparingInt(i -> i.pos().getZ()));
        Collections.shuffle(candidates, new java.util.Random(Mth.getSeed(origin) ^ 0x5DEECE66DL));
        return new ArrayList<>(candidates.subList(0, Math.min(MISSING_COUNT, candidates.size())));
    }
}
