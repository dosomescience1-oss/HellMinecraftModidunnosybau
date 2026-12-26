package com.example.danteinfernus.eye;

import net.minecraft.core.BlockPos;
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
        EyeVfx.call(level, player.position(), volume);
    }

    private static void echoAndHighlight(ServerPlayer player) {
        if (player.isRemoved() || !(player.level() instanceof ServerLevel level)) return;

        // second call, quieter and lower, with two fading taps after it as the echo
        call(level, player, 0.5f, 0.8f);
        EyeVfx.echo(level, player.position());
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
        // Cascade only sends effects to players within 64 blocks, so the pillar is replayed in 5-second pieces
        // (about 15 seconds) and anyone who walks closer starts seeing it.
        net.minecraft.world.phys.Vec3 base = new net.minecraft.world.phys.Vec3(center.getX() + 0.5, baseY, center.getZ() + 0.5);
        for (int i = 0; i < 3; i++) {
            Scheduler.schedule(level.getServer(), i * 100, () -> EyeVfx.pillar(level, base));
        }
        // an arrow of light in front of the player, pointing to the gate, for the next 5 seconds
        for (int t = 0; t < 100; t += 4) {
            Scheduler.schedule(level.getServer(), t, () -> {
                if (player.isRemoved() || player.level() != level) return;
                EyeVfx.arrow(level, player.position(), center.getX() + 0.5 - player.getX(), center.getZ() + 0.5 - player.getZ());
            });
        }
    }
}
