package com.example.danteinfernus.vfx;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.layer.Layer;
import com.example.danteinfernus.layer.LayerEntry;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import java.util.Arrays;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Test commands for the effects, until the gate activation and the bosses exist:
 * /infernumvfx gate, /infernumvfx layer limbo (title and arrival effect of a circle), and /infernumvfx boss charon (or minos, cerberus, plutus, phlegyas, furies, minotaur, geryon, satan).
 * The effect plays about 8 blocks in front of you.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class VfxCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("infernumvfx")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("gate").executes(ctx -> gate(ctx.getSource())))
                .then(Commands.literal("layer")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(Layer.values()).map(Layer::id), builder))
                                .executes(ctx -> layer(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(Commands.literal("boss")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(BossIntroVfx.values()).map(BossIntroVfx::commandName), builder))
                                .executes(ctx -> boss(ctx.getSource(), StringArgumentType.getString(ctx, "name"))))));
    }

    private static Vec3 inFront(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        return new Vec3(player.getX() + look.x * 8, player.getY(), player.getZ() + look.z * 8);
    }

    private static int gate(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        GateVfx.activate((ServerLevel) player.level(), inFront(player).add(0, 3, 0));
        return 1;
    }

    private static int layer(CommandSourceStack source, String name) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        var layer = Layer.byName(name);
        if (layer.isEmpty()) {
            source.sendFailure(Component.literal("Unknown layer: " + name));
            return 0;
        }
        LayerEntry.show(player, layer.get());
        return 1;
    }

    private static int boss(CommandSourceStack source, String name) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BossIntroVfx boss;
        try {
            boss = BossIntroVfx.byName(name);
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("Unknown boss: " + name));
            return 0;
        }
        boss.play((ServerLevel) player.level(), inFront(player));
        return 1;
    }
}
