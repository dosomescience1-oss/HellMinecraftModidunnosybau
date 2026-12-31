package com.example.danteinfernus.boss;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Which bosses are already defeated in this world. Saved with the world. */
public class BossProgress extends SavedData {
    private final Set<String> defeated = new HashSet<>();

    public static BossProgress get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(BossProgress::new, BossProgress::load, null), "danteinfernus_bosses");
    }

    public boolean isDefeated(String boss) {
        return defeated.contains(boss);
    }

    public void setDefeated(String boss, boolean value) {
        if (value ? defeated.add(boss) : defeated.remove(boss)) setDirty();
    }

    private static BossProgress load(CompoundTag tag, HolderLookup.Provider registries) {
        BossProgress progress = new BossProgress();
        for (Tag t : tag.getList("defeated", Tag.TAG_STRING)) progress.defeated.add(t.getAsString());
        return progress;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        defeated.forEach(name -> list.add(StringTag.valueOf(name)));
        tag.put("defeated", list);
        return tag;
    }
}
