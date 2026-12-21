package com.example.danteinfernus;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Test command until the villager confession exists. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class SinCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> confess = Commands.literal("confess");
        for (Sin sin : Sin.values()) {
            confess.then(Commands.literal(sin.getSerializedName())
                    .executes(ctx -> confess(ctx.getSource(), sin)));
        }

        event.getDispatcher().register(Commands.literal("sin")
                .requires(source -> source.hasPermission(2))
                .then(confess)
                .then(Commands.literal("list").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ctx.getSource().sendSuccess(
                            () -> Component.literal("Sins: " + SinManager.get(player)), false);
                    return 1;
                }))
                .then(Commands.literal("clear").executes(ctx -> {
                    ctx.getSource().getPlayerOrException().removeData(ModAttachments.SINS);
                    return 1;
                })));
    }

    private static int confess(CommandSourceStack source, Sin sin) throws CommandSyntaxException {
        if (!SinManager.confess(source.getPlayerOrException(), sin)) {
            source.sendFailure(Component.literal("You already have this sin, or you have two."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Confessed: " + sin.getSerializedName()), false);
        return 1;
    }
}
