package com.example.danteinfernus.effect;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.ModAttachments;
import com.example.danteinfernus.ModItems;
import com.example.danteinfernus.Sin;
import com.example.danteinfernus.SinManager;
import com.example.danteinfernus.SinState;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Effects that need to be checked every tick or every second. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class SinTickEffects {
    /** Greed: the five locked slots (bottom row of the main inventory, right side). */
    private static final int[] LOCKED_SLOTS = {31, 32, 33, 34, 35};
    /** Treachery: constant frost. 60 of 140 ticks gives a visible overlay and a mild slowdown, no freeze damage. */
    private static final int FROZEN_TICKS = 60;
    private static final ResourceLocation GLUTTONY_SPEED =
            ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "gluttony_speed");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Level level = player.level();
        long time = level.getGameTime();
        SinState state = player.getData(ModAttachments.STATE);

        // Limbo punishment: no regeneration from beacons (ambient effect) or totems (just used)
        if (SinManager.has(player, Sin.LIMBO)) {
            MobEffectInstance regen = player.getEffect(MobEffects.REGENERATION);
            if (regen != null && (regen.isAmbient() || time - state.lastTotemTick <= 5)) {
                player.removeEffect(MobEffects.REGENERATION);
            }
        }

        // Gluttony punishment: hunger drains 50% faster
        if (SinManager.has(player, Sin.GLUTTONY)) {
            FoodData food = player.getFoodData();
            if (state.lastExhaustion >= 0f) {
                float now = food.getExhaustionLevel();
                // exhaustion wraps around when it reaches 4 and turns into lost hunger
                float gained = now >= state.lastExhaustion ? now - state.lastExhaustion : now + 4.0f - state.lastExhaustion;
                if (gained > 0f && gained <= 1.0f) food.addExhaustion(gained * 0.5f);
            }
            state.lastExhaustion = food.getExhaustionLevel();
        } else {
            state.lastExhaustion = -1f;
        }

        // Gluttony reward: end the speed bonus from eating
        if (state.speedExpire > 0 && time >= state.speedExpire) {
            AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.removeModifier(GLUTTONY_SPEED);
            state.speedExpire = 0L;
        }

        // Greed punishment: five sealed slots
        tickGreed(player, SinManager.has(player, Sin.GREED));

        // Treachery punishment: constant frost, and frost damage at night in the overworld
        if (SinManager.has(player, Sin.TREACHERY)) {
            if (player.getTicksFrozen() < FROZEN_TICKS) player.setTicksFrozen(FROZEN_TICKS);
            if (time % 1200 == 0 && level.dimension() == Level.OVERWORLD && isNight(level)) {
                player.hurt(player.damageSources().freeze(), 1.0f);
            }
        }

        // Once per second
        if (time % 20 != 0) return;

        // Lust reward: constant Speed I (re-applied, so milk only removes it for a second)
        if (SinManager.has(player, Sin.LUST)) keepEffect(player, MobEffects.MOVEMENT_SPEED);

        // Heresy reward: constant fire resistance
        if (SinManager.has(player, Sin.HERESY)) keepEffect(player, MobEffects.FIRE_RESISTANCE);

        // Fraud punishment: neutral mobs nearby have a 1 in 50 chance each second to turn on the player
        if (SinManager.has(player, Sin.FRAUD) && !player.isCreative() && !player.isSpectator()) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0),
                    m -> m instanceof NeutralMob && m.isAlive())) {
                if (player.getRandom().nextInt(50) != 0) continue;
                NeutralMob neutral = (NeutralMob) mob;
                neutral.setPersistentAngerTarget(player.getUUID());
                neutral.startPersistentAngerTimer();
                mob.setTarget(player);
            }
        }
    }

    /** Gluttony reward: +10% speed for every 2 points of saturation in the food, for 10 seconds. */
    public static void applyGluttonySpeed(ServerPlayer player, float saturation) {
        if (saturation <= 0f) return;
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        speed.removeModifier(GLUTTONY_SPEED);
        speed.addTransientModifier(new AttributeModifier(GLUTTONY_SPEED, 0.10 * (saturation / 2.0),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        player.getData(ModAttachments.STATE).speedExpire = player.level().getGameTime() + 200L;
    }

    private static void keepEffect(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || (current.getAmplifier() == 0 && current.getDuration() < 100)) {
            player.addEffect(new MobEffectInstance(effect, 220, 0, true, false, true));
        }
    }

    private static boolean isNight(Level level) {
        long t = level.getDayTime() % 24000L;
        return t >= 13000L && t < 23000L;
    }

    private static boolean isSealed(ItemStack stack) {
        return stack.is(ModItems.SEALED_SLOT.get());
    }

    private static boolean isLocked(int slot) {
        for (int locked : LOCKED_SLOTS) {
            if (locked == slot) return true;
        }
        return false;
    }

    /**
     * Fills the locked slots with sealed-slot markers (throwing out whatever was there) and removes
     * markers from everywhere else: inventory, cursor and any open container.
     */
    private static void tickGreed(ServerPlayer player, boolean greedy) {
        Inventory inv = player.getInventory();

        if (greedy) {
            for (int slot : LOCKED_SLOTS) {
                ItemStack stack = inv.getItem(slot);
                if (isSealed(stack)) continue;
                if (!stack.isEmpty()) player.drop(stack.copy(), false);
                inv.setItem(slot, new ItemStack(ModItems.SEALED_SLOT.get()));
            }
        }

        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isSealed(inv.getItem(i)) && !(greedy && isLocked(i))) inv.setItem(i, ItemStack.EMPTY);
        }

        AbstractContainerMenu menu = player.containerMenu;
        if (isSealed(menu.getCarried())) menu.setCarried(ItemStack.EMPTY);
        for (Slot slot : menu.slots) {
            if (!isSealed(slot.getItem())) continue;
            boolean ownLockedSlot = slot.container == inv && greedy && isLocked(slot.getContainerSlot());
            if (!ownLockedSlot) slot.set(ItemStack.EMPTY);
        }
    }
}
