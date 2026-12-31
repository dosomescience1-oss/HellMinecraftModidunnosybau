package com.example.danteinfernus.boss;

import com.example.danteinfernus.DanteInfernus;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Test commands: /infernumboss charon spawn (at your feet, any dimension), /infernumboss charon reset
 * (forget that he was defeated and remove him, so the arena trigger works again).
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class BossCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("infernumboss")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("charon")
                        .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource())))
                        .then(Commands.literal("reset").executes(ctx -> reset(ctx.getSource())))));
    }

    private static int spawn(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        LimboBoss.spawnAt((ServerLevel) player.level(), player.position());
        return 1;
    }

    private static int reset(CommandSourceStack source) {
        ServerLevel level = source.getServer().getLevel(com.example.danteinfernus.limbo.Limbo.DIMENSION);
        BossProgress.get(source.getLevel()).setDefeated(CharonEntity.ID, false);
        if (level != null) {
            CharonEntity charon = LimboBoss.find(level);
            if (charon != null) charon.discard();
        }
        source.sendSuccess(() -> Component.literal("Charon reset."), true);
        return 1;
    }
}
