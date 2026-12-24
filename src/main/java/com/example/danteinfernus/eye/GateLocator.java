package com.example.danteinfernus.eye;

import com.example.danteinfernus.gate.ModStructures;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class GateLocator {
    /** The nearest gate: a position in it, and its exact bounding box when that can be found. */
    public record Result(BlockPos pos, BoundingBox box) {
        public BlockPos center() {
            return box != null ? box.getCenter() : pos;
        }
    }

    public static Result findNearest(ServerLevel level, BlockPos from) {
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Optional<Holder.Reference<Structure>> holder = registry.getHolder(ModStructures.GATE);
        if (holder.isEmpty()) return null;

        Pair<BlockPos, Holder<Structure>> found = level.getChunkSource().getGenerator()
                .findNearestMapStructure(level, HolderSet.direct(holder.get()), from, 100, false);
        if (found == null) return null;

        Structure structure = holder.get().value();
        for (StructureStart start : level.structureManager()
                .startsForStructure(new ChunkPos(found.getFirst()), s -> s == structure)) {
            if (start.isValid()) return new Result(found.getFirst(), start.getBoundingBox());
        }
        return new Result(found.getFirst(), null);
    }
}
