package com.example.danteinfernus.limbo;

import com.example.danteinfernus.DanteInfernus;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Random;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Test commands until the gate and the Seal of Sins exist: /limbo sends you in, /limbo back sends you out. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LimboCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("limbo")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> enter(ctx.getSource()))
                .then(Commands.literal("back").executes(ctx -> leave(ctx.getSource()))));
    }

    private static int enter(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel limbo = source.getServer().getLevel(Limbo.DIMENSION);
        if (limbo == null) {
            source.sendFailure(Component.literal("The Limbo dimension is not loaded."));
            return 0;
        }
        int[] spawn = Limbo.randomSpawn(new Random());
        player.teleportTo(limbo, spawn[0] + 0.5, spawn[1], spawn[2] + 0.5, player.getYRot(), player.getXRot());
        return 1;
    }

    private static int leave(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel overworld = source.getServer().overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, player.getYRot(), player.getXRot());
        return 1;
    }
}
