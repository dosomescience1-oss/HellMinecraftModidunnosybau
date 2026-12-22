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

/**
 * A chest-style menu where the player picks a sin. Runs on the server only; the client just shows a normal chest.
 * Nothing in it can be taken out. The first click selects a sin, a second click on the same sin confesses it.
 */
public class ConfessionMenu extends ChestMenu {
    private static final int FIRST_SIN_SLOT = 9;
    private Sin pending = null;

    public ConfessionMenu(int containerId, Inventory playerInventory, ServerPlayer player) {
        super(MenuType.GENERIC_9x3, containerId, playerInventory, buildContainer(player), 3);
    }

    private static Container buildContainer(ServerPlayer player) {
        SimpleContainer container = new SimpleContainer(27);
        ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
        filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
        for (int i = 0; i < 27; i++) container.setItem(i, filler.copy());
        for (Sin sin : Sin.values()) container.setItem(FIRST_SIN_SLOT + sin.ordinal(), icon(player, sin, false));
        return container;
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(color).withItalic(false));
    }

    private static ItemStack icon(ServerPlayer player, Sin sin, boolean selected) {
        ItemStack stack = new ItemStack(ModItems.SIN_ITEMS.get(sin).get());
        List<Component> lore = new ArrayList<>();
        lore.add(line("Punishment: " + sin.punishment, ChatFormatting.RED));
        lore.add(line("Reward: " + sin.reward, ChatFormatting.GREEN));
        if (SinManager.has(player, sin)) {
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

    private void refresh(ServerPlayer player, Sin sin) {
        if (sin != null) getContainer().setItem(FIRST_SIN_SLOT + sin.ordinal(), icon(player, sin, sin == pending));
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        // Every click is swallowed; only a plain click on a sin icon does anything.
        if (clickType != ClickType.PICKUP || !(player instanceof ServerPlayer serverPlayer)) return;
        int index = slotId - FIRST_SIN_SLOT;
        if (index < 0 || index >= Sin.values().length) return;
        Sin sin = Sin.values()[index];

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

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
