package com.example.danteinfernus.layer;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.eye.Scheduler;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Atmosphere effects made in the Photon editor (assets/danteinfernus/fx/*.fx) that follow the player while they
 * are in a circle. Photon is optional: without it nothing happens. We start the effect with Photon's own command,
 * so this mod does not need Photon's code to compile.
 *
 * An effect attached to a player disappears when the client rebuilds that player (a dimension change, respawn, or
 * rejoin), so it is started again after each of those.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LayerFx {
    /** The effect for each circle. Add a line when an effect for another circle is ready. */
    private static final Map<Layer, ResourceLocation> FX = new EnumMap<>(Layer.class);
    private static final int START_DELAY_TICKS = 20;

    static {
        FX.put(Layer.LIMBO, ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "limbo_fog"));
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) start(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) start(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) start(player);
    }

    /** Starts the effect of the circle the player is in, shortly after, so the client has loaded the world. */
    public static void start(ServerPlayer player) {
        if (!ModList.get().isLoaded("photon")) return;
        Scheduler.schedule(player.server, START_DELAY_TICKS, () -> {
            if (player.isRemoved() || !(player.level() instanceof ServerLevel level)) return;
            Layer.ofDimension(level.dimension().location()).map(FX::get).ifPresent(fx -> {
                var source = player.createCommandSourceStack().withPermission(2).withSuppressedOutput();
                player.server.getCommands().performPrefixedCommand(source, "photon fx " + fx + " entity @s");
            });
        });
    }
}
