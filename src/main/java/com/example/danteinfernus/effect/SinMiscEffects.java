package com.example.danteinfernus.effect;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.ModAttachments;
import com.example.danteinfernus.ModItems;
import com.example.danteinfernus.Sin;
import com.example.danteinfernus.SinManager;
import com.example.danteinfernus.SinState;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Effects tied to items, XP, trading, menus and mining. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class SinMiscEffects {
    /** Greed: the player whose pickaxe gets +1 Fortune for the block being broken right now. */
    private static ServerPlayer fortunePlayer = null;

    // ---- Limbo ----

    /** Limbo punishment (totem part): remember when a totem was used so its regeneration can be removed. */
    @SubscribeEvent
    public static void onTotem(LivingUseTotemEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getData(ModAttachments.STATE).lastTotemTick = player.level().getGameTime();
        }
    }

    /** Limbo reward: +25% XP. The fractional part is rounded randomly so small amounts still gain. */
    @SubscribeEvent
    public static void onXp(PlayerXpEvent.XpChange event) {
        Player player = event.getEntity();
        int amount = event.getAmount();
        if (amount <= 0 || !SinManager.has(player, Sin.LIMBO)) return;
        float boosted = amount * 1.25f;
        int whole = (int) boosted;
        if (player.getRandom().nextFloat() < boosted - whole) whole++;
        event.setAmount(whole);
    }

    // ---- Gluttony ----

    /** Gluttony reward: food can be eaten with a full hunger bar. */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.isUsingItem() || !SinManager.has(player, Sin.GLUTTONY)) return;
        FoodProperties food = event.getItemStack().get(DataComponents.FOOD);
        if (food == null || player.canEat(food.canAlwaysEat())) return; // vanilla already allows it
        player.startUsingItem(event.getHand());
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    /** Remember the saturation of the food being eaten, because the stack is already used up when eating finishes. */
    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !SinManager.has(player, Sin.GLUTTONY)) return;
        FoodProperties food = event.getItem().get(DataComponents.FOOD);
        player.getData(ModAttachments.STATE).pendingSaturation = food == null ? 0f : food.saturation();
    }

    @SubscribeEvent
    public static void onUseStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getData(ModAttachments.STATE).pendingSaturation = 0f;
        }
    }

    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SinState state = player.getData(ModAttachments.STATE);
        float saturation = state.pendingSaturation;
        state.pendingSaturation = 0f;
        if (SinManager.has(player, Sin.GLUTTONY)) SinTickEffects.applyGluttonySpeed(player, saturation);
    }

    // ---- Greed ----

    /** The sealed-slot marker can never exist as a dropped item. */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item && item.getItem().is(ModItems.SEALED_SLOT.get())) {
            event.setCanceled(true);
        }
    }

    /** Greed reward: remember who is mining so the pickaxe can get +1 Fortune for this block. */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player
                && SinManager.has(player, Sin.GREED)
                && player.getMainHandItem().is(ItemTags.PICKAXES)) {
            fortunePlayer = player;
        }
    }

    @SubscribeEvent
    public static void onServerTickEnd(ServerTickEvent.Post event) {
        fortunePlayer = null;
    }

    @SubscribeEvent
    public static void onEnchantmentLevel(GetEnchantmentLevelEvent event) {
        ServerPlayer player = fortunePlayer;
        if (player == null) return;
        ItemStack stack = event.getStack();
        if (!stack.is(ItemTags.PICKAXES) || !ItemStack.isSameItem(stack, player.getMainHandItem())) return;

        Holder<Enchantment> fortune = player.level().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FORTUNE);
        if (!event.isTargetting(fortune)) return;
        event.getEnchantments().set(fortune, event.getEnchantments().getLevel(fortune) + 1);
    }

    // ---- Heresy ----

    /** Heresy punishment: no enchanting tables, no brewing stands. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!SinManager.has(player, Sin.HERESY)) return;
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(Blocks.ENCHANTING_TABLE) && !state.is(Blocks.BREWING_STAND)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (!event.getLevel().isClientSide) {
            player.displayClientMessage(Component.translatable("message.danteinfernus.heresy_denied"), true);
        }
    }

    /** Heresy punishment: anvils will not apply enchantments (enchanted books or enchanted items on the right). */
    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        if (!SinManager.has(event.getPlayer(), Sin.HERESY)) return;
        ItemStack right = event.getRight();
        boolean hasEnchantments = right.isEnchanted()
                || !right.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
        if (hasEnchantments) event.setCanceled(true);
    }

    // ---- Fraud ----

    /** Fraud punishment: villagers charge double for the first payment item. Prices reset when the trade window closes. */
    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getContainer() instanceof MerchantMenu)
                || !SinManager.has(player, Sin.FRAUD)) return;
        for (Villager villager : player.level().getEntitiesOfClass(Villager.class,
                player.getBoundingBox().inflate(8.0), v -> v.getTradingPlayer() == player)) {
            for (MerchantOffer offer : villager.getOffers()) {
                offer.addToSpecialPriceDiff(offer.getBaseCostA().getCount());
            }
        }
    }
}
