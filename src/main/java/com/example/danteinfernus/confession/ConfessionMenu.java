package com.example.danteinfernus.confession;

import com.example.danteinfernus.ModItems;
import com.example.danteinfernus.Sin;
import com.example.danteinfernus.SinManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A chest-style menu where the player picks a sin. Runs on the server only; the client just shows a normal chest.
 * Nothing in it can be taken out.
 *
 * Confession mode: the first click selects a sin, a second click on the same sin confesses it.
 * Atonement mode (player holds an Atonement item): only the player's own sins are shown, and one click
 * spends the Atonement for a replacement Sin item, if the player is not already carrying that item.
 */
public class ConfessionMenu extends ChestMenu {
    private static final int FIRST_SIN_SLOT = 9;
    private final boolean atonement;
    private Sin pending = null;

    public ConfessionMenu(int containerId, Inventory playerInventory, ServerPlayer player, boolean atonement) {
        super(MenuType.GENERIC_9x3, containerId, playerInventory, buildContainer(player, atonement), 3);
        this.atonement = atonement;
    }

    private static Container buildContainer(ServerPlayer player, boolean atonement) {
        SimpleContainer container = new SimpleContainer(27);
        ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
        filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
        for (int i = 0; i < 27; i++) container.setItem(i, filler.copy());
        for (Sin sin : Sin.values()) {
            if (atonement && !SinManager.has(player, sin)) continue; // only your own sins in atonement mode
            container.setItem(FIRST_SIN_SLOT + sin.ordinal(), icon(player, sin, false, atonement));
        }
        return container;
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(color).withItalic(false));
    }

    private static ItemStack icon(ServerPlayer player, Sin sin, boolean selected, boolean atonement) {
        ItemStack stack = new ItemStack(ModItems.SIN_ITEMS.get(sin).get());
        List<Component> lore = new ArrayList<>();
        lore.add(line("Punishment: " + sin.punishment, ChatFormatting.RED));
        lore.add(line("Reward: " + sin.reward, ChatFormatting.GREEN));
        if (atonement) {
            if (carries(player, sin)) {
                lore.add(line("You already carry this Sin item", ChatFormatting.GRAY));
            } else {
                lore.add(line("Click to spend an Atonement for a new Sin item", ChatFormatting.YELLOW));
                stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            }
        } else if (SinManager.has(player, sin)) {
            lore.add(line("Already confessed", ChatFormatting.GRAY));
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        } else if (selected) {
            lore.add(line("Click again to confess. This is permanent.", ChatFormatting.YELLOW));
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        } else {
            lore.add(line("Click to choose", ChatFormatting.GRAY));
        }
        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private static boolean carries(ServerPlayer player, Sin sin) {
        return player.getInventory().contains(new ItemStack(ModItems.SIN_ITEMS.get(sin).get()));
    }

    private void refresh(ServerPlayer player, Sin sin) {
        if (sin != null) {
            getContainer().setItem(FIRST_SIN_SLOT + sin.ordinal(), icon(player, sin, sin == pending, atonement));
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        // Every click is swallowed; only a plain click on a sin icon does anything.
        if (clickType != ClickType.PICKUP || !(player instanceof ServerPlayer serverPlayer)) return;
        int index = slotId - FIRST_SIN_SLOT;
        if (index < 0 || index >= Sin.values().length) return;
        Sin sin = Sin.values()[index];

        if (atonement) {
            atone(serverPlayer, sin);
            return;
        }

        if (SinManager.has(serverPlayer, sin)) {
            serverPlayer.displayClientMessage(Component.literal("You have already confessed this sin."), true);
            return;
        }
        if (pending != sin) {
            Sin previous = pending;
            pending = sin;
            refresh(serverPlayer, previous);
            refresh(serverPlayer, sin);
            serverPlayer.displayClientMessage(
                    Component.literal("Click again to confess the Sin of " + sin.displayName() + ". This is permanent."), true);
            return;
        }
        if (SinManager.confess(serverPlayer, sin)) {
            serverPlayer.closeContainer();
            serverPlayer.sendSystemMessage(Component.literal("You confessed the Sin of " + sin.displayName() + "."));
            serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.VILLAGER_YES,
                    SoundSource.NEUTRAL, 1.0f, 1.0f);
        } else {
            serverPlayer.displayClientMessage(Component.literal("You cannot confess any more sins."), true);
        }
    }

    private void atone(ServerPlayer player, Sin sin) {
        if (!SinManager.has(player, sin)) return; // the icon is not even shown
        if (carries(player, sin)) {
            player.displayClientMessage(Component.literal("You already carry the Sin of " + sin.displayName() + "."), true);
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.is(ModItems.ATONEMENT.get())) {
            player.closeContainer();
            player.displayClientMessage(Component.literal("You need an Atonement in your hand."), true);
            return;
        }
        held.shrink(1);
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ModItems.SIN_ITEMS.get(sin).get()));
        player.closeContainer();
        player.sendSystemMessage(Component.literal("You atoned and received the Sin of " + sin.displayName() + " again."));
        player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0f, 1.0f);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
