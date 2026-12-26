package com.example.danteinfernus.layer;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.eye.Scheduler;
import com.example.danteinfernus.vfx.LayerEntryVfx;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Shown when a player arrives in a circle: the name of the circle in the big title and a short description of the circle under it,
 * both in the font danteinfernus:layer_title, plus the arrival effect. To change the font, replace
 * assets/danteinfernus/font/title.ttf, or point font/layer_title.json at another file.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LayerEntry {
    public static final ResourceLocation FONT = ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "layer_title");
    private static final int FADE_IN = 25, STAY = 70, FADE_OUT = 35; // ticks

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Layer.ofDimension(event.getTo().location()).ifPresent(layer -> show(player, layer));
    }

    /** Title, subtitle and effect. Also used by /infernumvfx layer. */
    public static void show(ServerPlayer player, Layer layer) {
        // a short wait, so the client has the new world loaded before the effect and title start
        Scheduler.schedule(player.server, 10, () -> {
            if (player.isRemoved() || !(player.level() instanceof ServerLevel level)) return;
            player.connection.send(new ClientboundSetTitlesAnimationPacket(FADE_IN, STAY, FADE_OUT));
            player.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal(layer.subtitle).withStyle(Style.EMPTY.withFont(FONT).withColor(layer.effectColor))));
            player.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal(layer.displayName()).withStyle(Style.EMPTY.withFont(FONT).withColor(layer.titleColor))));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WARDEN_EMERGE, SoundSource.AMBIENT, 0.5f, 0.6f);
            LayerEntryVfx.play(level, player.position(), layer);
            LayerSfx.playOne(level, player, layer); // one of the circle's own sounds right away
        });
    }
}
