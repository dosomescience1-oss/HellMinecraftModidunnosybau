package com.example.danteinfernus.effect;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.Sin;
import com.example.danteinfernus.SinManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** Effects that change damage, knockback or how mobs see the player. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class SinCombatEffects {
    /** Frost ticks given to a target on hit. Just under the 140 that causes freeze damage. */
    private static final int FREEZE_ON_HIT_TICKS = 130;

    /** Damage amounts, before armor. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        LivingEntity victim = event.getEntity();
        if (victim == attacker) return;

        float amount = event.getAmount();

        if (SinManager.has(attacker, Sin.WRATH)) {
            amount *= 0.875f; // punishment: -12.5% damage
            if (attacker.getHealth() < attacker.getMaxHealth() / 3.0f) amount += 4.0f; // reward: +4 below a third of max health
        }

        // Treachery reward: +2 damage to a target that is already freezing
        if (SinManager.has(attacker, Sin.TREACHERY) && victim.getTicksFrozen() > 0) amount += 2.0f;

        event.setAmount(amount);
    }

    /** Things that happen after damage went through. */
    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        LivingEntity victim = event.getEntity();
        if (victim == attacker) return;
        float dealt = event.getNewDamage();
        if (dealt <= 0.0f) return;

        if (SinManager.has(attacker, Sin.VIOLENCE)) {
            // reward: whatever you hit is poisoned (level 1, 3 seconds)
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), attacker);
            // punishment: you take 10% of the damage you dealt
            attacker.hurt(attacker.damageSources().generic(), dealt * 0.1f);
        }

        // Treachery reward: hits freeze the target
        if (SinManager.has(attacker, Sin.TREACHERY) && victim.canFreeze()) {
            victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), FREEZE_ON_HIT_TICKS));
        }
    }

    /** Lust punishment: +50% knockback taken. */
    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player player && SinManager.has(player, Sin.LUST)) {
            event.setStrength(event.getStrength() * 1.5f);
        }
    }

    /** Fraud reward: mobs notice you from half as far. */
    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && SinManager.has(player, Sin.FRAUD)) {
            event.modifyVisibility(0.5);
        }
    }
}
