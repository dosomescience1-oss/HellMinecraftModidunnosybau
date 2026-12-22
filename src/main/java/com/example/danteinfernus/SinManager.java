package com.example.danteinfernus;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class SinManager {
    public static final int MAX_SINS = 2;

    public static List<Sin> get(Player player) {
        return player.getData(ModAttachments.SINS);
    }

    public static boolean has(Player player, Sin sin) {
        return get(player).contains(sin);
    }

    /** Returns false if the player already has this sin or already has two. */
    public static boolean confess(ServerPlayer player, Sin sin) {
        List<Sin> current = get(player);
        if (current.size() >= MAX_SINS || current.contains(sin)) return false;

        List<Sin> updated = new ArrayList<>(current);
        updated.add(sin);
        player.setData(ModAttachments.SINS, List.copyOf(updated));
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ModItems.SIN_ITEMS.get(sin).get()));
        return true;
    }
}
