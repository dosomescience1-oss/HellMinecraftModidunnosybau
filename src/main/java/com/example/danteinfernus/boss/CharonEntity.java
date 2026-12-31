package com.example.danteinfernus.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Charon, boss of Limbo. Placeholder version of the fight from the mind map:
 *  - Phase 1: oar sweep (a short wind-up, then a hit with knockback in front of him) and chain hook
 *    (pulls a far player to him).
 *  - Phase 2, below half health: the same attacks, faster, and he calls pale shades (short-lived vexes).
 */
public class CharonEntity extends Monster {
    public static final String ID = "charon";
    private static final double SWEEP_RANGE = 5.5;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.danteinfernus.charon"), BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private boolean phaseTwo = false;
    private int introTicks = 0;
    private int windup = 0;
    private int sweepCooldown = 60;
    private int hookCooldown = 120;
    private int shadeCooldown = 100;

    public CharonEntity(EntityType<? extends CharonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 24f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** The boss cannot act or be hurt for this many ticks, while the entrance effect plays. */
    public void startIntro(int ticks) {
        this.introTicks = ticks;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (introTicks > 0 && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        return super.isInvulnerableTo(source);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossEvent.setProgress(getHealth() / getMaxHealth());

        if (introTicks > 0) {
            introTicks--;
            getNavigation().stop();
            return;
        }
        if (!phaseTwo && getHealth() <= getMaxHealth() / 2f) enterPhaseTwo();

        LivingEntity target = getTarget();
        if (target == null || !(level() instanceof ServerLevel level)) return;

        if (windup > 0) { // the oar is being raised: stand still and show where it will hit
            getNavigation().stop();
            lookAt(target, 60f, 60f);
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 6, SWEEP_RANGE / 2, 0.3, SWEEP_RANGE / 2, 0.01);
            if (--windup == 0) sweep(level);
            return;
        }

        double distance = distanceTo(target);
        if (--sweepCooldown <= 0 && distance < SWEEP_RANGE) {
            windup = phaseTwo ? 14 : 20;
            sweepCooldown = phaseTwo ? 50 : 70;
            level.playSound(null, blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.5f, 0.6f);
        }
        if (--hookCooldown <= 0 && distance > 7 && distance < 26 && hasLineOfSight(target)) {
            hook(level, target);
            hookCooldown = phaseTwo ? 100 : 160;
        }
        if (phaseTwo && --shadeCooldown <= 0) {
            summonShades(level);
            shadeCooldown = 360;
        }
    }

    private void enterPhaseTwo() {
        phaseTwo = true;
        bossEvent.setColor(BossEvent.BossBarColor.RED);
        if (level() instanceof ServerLevel level) {
            level.playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5f, 1.4f);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 120, 1.5, 1.5, 1.5, 0.15);
            summonShades(level);
        }
    }

    /** Hits every player in front of him within reach, and throws them back. */
    private void sweep(ServerLevel level) {
        level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2f, 0.5f);
        Vec3 look = getLookAngle().multiply(1, 0, 1).normalize();
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(SWEEP_RANGE, 1.5, SWEEP_RANGE))) {
            Vec3 to = player.position().subtract(position()).multiply(1, 0, 1);
            if (to.lengthSqr() < 0.01 || to.normalize().dot(look) < -0.2) continue; // only the half in front
            player.hurt(damageSources().mobAttack(this), phaseTwo ? 16f : 12f);
            player.knockback(1.6, getX() - player.getX(), getZ() - player.getZ());
            player.setDeltaMovement(player.getDeltaMovement().add(0, 0.4, 0));
            player.hurtMarked = true;
        }
        for (int i = 0; i < 24; i++) { // an arc of cold flame in front of him
            double a = Math.atan2(look.z, look.x) + (i - 12) * Math.PI / 24;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 3.5, getY() + 1.2,
                    getZ() + Math.sin(a) * 3.5, 2, 0.1, 0.1, 0.1, 0.02);
        }
    }

    /** A chain flies out, hurts the target a little and pulls it to him. */
    private void hook(ServerLevel level, LivingEntity target) {
        level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2f, 0.7f);
        Vec3 from = position().add(0, 1.6, 0);
        Vec3 to = target.position().add(0, target.getBbHeight() / 2, 0);
        for (int i = 0; i <= 24; i++) {
            Vec3 p = from.lerp(to, i / 24.0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        target.hurt(damageSources().mobAttack(this), 6f);
        Vec3 pull = position().subtract(target.position()).normalize().scale(1.7).add(0, 0.35, 0);
        target.setDeltaMovement(pull);
        target.hurtMarked = true;
    }

    /** Pale shades: vexes that disappear after 10 seconds. At most 6 are alive at once. */
    private void summonShades(ServerLevel level) {
        AABB area = getBoundingBox().inflate(40);
        int alive = level.getEntitiesOfClass(Vex.class, area, vex -> vex.getOwner() == this).size();
        for (int i = 0; i < 2 && alive + i < 6; i++) {
            Vex vex = net.minecraft.world.entity.EntityType.VEX.create(level);
            if (vex == null) continue;
            BlockPos at = blockPosition().offset(random.nextInt(7) - 3, 2, random.nextInt(7) - 3);
            vex.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360f, 0f);
            vex.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null);
            vex.setOwner(this);
            vex.setBoundOrigin(at);
            vex.setLimitedLife(200);
            level.addFreshEntity(vex);
            level.sendParticles(ParticleTypes.SOUL, vex.getX(), vex.getY() + 0.5, vex.getZ(), 15, 0.3, 0.3, 0.3, 0.05);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) BossProgress.get(level).setDefeated(ID, true);
    }

    // Boss bar: shown to players that can see the boss.
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
