package com.example.danteinfernus.confession;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.ModItems;
import com.example.danteinfernus.SinManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Sneak + right-click an adult Cleric villager to confess. A normal right-click still trades.
 * Holding an Atonement item switches the menu to atonement mode (replacement Sin items).
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class ConfessionEvents {
    @SubscribeEvent
    public static void onInteractVillager(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !player.isShiftKeyDown()
                || !(event.getTarget() instanceof Villager villager)
                || villager.isBaby()
                || villager.getVillagerData().getProfession() != VillagerProfession.CLERIC) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        boolean atonement = player.getMainHandItem().is(ModItems.ATONEMENT.get());
        if (atonement && SinManager.get(player).isEmpty()) {
            player.displayClientMessage(Component.literal("You have no sins to atone for."), true);
            return;
        }
        if (!atonement && SinManager.get(player).size() >= SinManager.MAX_SINS) {
            player.displayClientMessage(Component.literal("You have nothing left to confess."), true);
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new ConfessionMenu(id, inventory, player, atonement),
                Component.literal(atonement ? "Atone for your sins" : "Confess your sin")));
    }
}
