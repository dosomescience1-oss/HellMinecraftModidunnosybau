package com.example.danteinfernus.eye;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Right-click: the Eye calls out. Three seconds later it calls again, quieter and with an echo,
 * and a pillar of soul fire shows where the nearest gate is. The Eye is not used up.
 */
public class InfernumEyeItem extends Item {
    private static final int COOLDOWN_TICKS = 200;
    private static final int ECHO_DELAY_TICKS = 60;
    private static final int BEAM_REPEATS = 24;      // every 10 ticks, so about 12 seconds
    private static final int BEAM_HEIGHT = 96;
    private static final String[] COMPASS = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};

    public InfernumEyeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        ServerLevel serverLevel = (ServerLevel) level;
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

        call(serverLevel, serverPlayer, 1.0f, 1.0f); // first call, full volume

        if (serverLevel.dimension() != Level.OVERWORLD) {
            serverPlayer.displayClientMessage(Component.literal("The Eye is silent here."), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        Scheduler.schedule(serverLevel.getServer(), ECHO_DELAY_TICKS, () -> echoAndHighlight(serverPlayer));
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private static void call(ServerLevel level, ServerPlayer player, float volume, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.EYE_CALL.get(), SoundSource.PLAYERS, volume, pitch);
    }

    private static void echoAndHighlight(ServerPlayer player) {
        if (player.isRemoved() || !(player.level() instanceof ServerLevel level)) return;

        // second call, quieter and lower, with two fading taps after it as the echo
        call(level, player, 0.5f, 0.8f);
        Scheduler.schedule(level.getServer(), 6, () -> call(level, player, 0.25f, 0.7f));
        Scheduler.schedule(level.getServer(), 12, () -> call(level, player, 0.12f, 0.65f));

        GateLocator.Result gate = GateLocator.findNearest(level, player.blockPosition());
        if (gate == null) {
            player.displayClientMessage(Component.literal("The Eye finds nothing."), true);
            return;
        }
        BlockPos center = gate.center();
        double dx = center.getX() + 0.5 - player.getX();
        double dz = center.getZ() + 0.5 - player.getZ();
        int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        double bearing = Math.toDegrees(Math.atan2(dx, -dz));               // 0 = north, 90 = east
        String direction = COMPASS[Math.floorMod((int) Math.round(bearing / 45.0), 8)];
        player.displayClientMessage(
                Component.literal("A gate lies " + distance + " blocks to the " + direction + "."), true);

        int baseY = gate.box() != null ? gate.box().minY() : center.getY();
        for (int i = 0; i < BEAM_REPEATS; i++) {
            Scheduler.schedule(level.getServer(), i * 10, () -> beam(level, player, center, baseY));
        }
    }

    private static void beam(ServerLevel level, ServerPlayer player, BlockPos center, int baseY) {
        if (player.isRemoved() || player.level() != level) return;
        for (int y = 0; y < BEAM_HEIGHT; y += 2) {
            level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true,
                    center.getX() + 0.5, baseY + y, center.getZ() + 0.5, 2, 0.15, 0.0, 0.15, 0.0);
        }
    }
}
