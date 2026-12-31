package com.example.danteinfernus.layer;

import com.example.danteinfernus.DanteInfernus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Quiet ambient sounds for each circle, played now and then a few blocks from the player, from the vanilla
 * sound list. To change them, edit the table below: a sound id, a volume, and a pitch range.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LayerSfx {
    private record Sfx(String id, float volume, float pitchMin, float pitchMax) {}

    private static final Map<Layer, List<Sfx>> SOUNDS = new EnumMap<>(Layer.class);
    /** Every player makes one of these on average once per this many ticks (20 ticks is one second). */
    private static final int AVERAGE_GAP_TICKS = 260;

    static {
        SOUNDS.put(Layer.LIMBO, List.of(new Sfx("ambient.cave", 0.5f, 0.8f, 1.0f), new Sfx("entity.vex.ambient", 0.15f, 0.5f, 0.7f)));
        SOUNDS.put(Layer.LUST, List.of(new Sfx("entity.lightning_bolt.thunder", 0.25f, 1.1f, 1.4f), new Sfx("ambient.basalt_deltas.additions", 0.5f, 0.8f, 1.0f)));
        SOUNDS.put(Layer.GLUTTONY, List.of(new Sfx("block.mud.step", 0.7f, 0.6f, 0.9f), new Sfx("entity.slime.squish", 0.25f, 0.5f, 0.7f)));
        // chains: metal clinking
        SOUNDS.put(Layer.GREED, List.of(new Sfx("block.chain.hit", 0.6f, 0.8f, 1.3f), new Sfx("block.chain.place", 0.5f, 0.9f, 1.4f), new Sfx("block.chain.step", 0.5f, 0.8f, 1.2f)));
        SOUNDS.put(Layer.WRATH, List.of(new Sfx("block.lava.pop", 0.5f, 0.6f, 0.9f), new Sfx("block.lava.ambient", 0.5f, 0.7f, 1.0f)));
        SOUNDS.put(Layer.HERESY, List.of(new Sfx("block.fire.ambient", 0.7f, 0.8f, 1.0f), new Sfx("block.iron_trapdoor.close", 0.3f, 0.5f, 0.7f)));
        SOUNDS.put(Layer.VIOLENCE, List.of(new Sfx("block.pointed_dripstone.drip_lava", 0.6f, 0.7f, 1.0f), new Sfx("block.lava.ambient", 0.4f, 0.6f, 0.8f)));
        SOUNDS.put(Layer.FRAUD, List.of(new Sfx("block.gravel.break", 0.4f, 0.5f, 0.8f), new Sfx("entity.silverfish.ambient", 0.4f, 0.6f, 0.9f)));
        // ice breaking: ice uses the glass sounds
        SOUNDS.put(Layer.TREACHERY, List.of(new Sfx("block.glass.break", 0.3f, 0.5f, 0.8f), new Sfx("block.powder_snow.break", 0.4f, 0.6f, 0.9f), new Sfx("entity.player.hurt_freeze", 0.15f, 0.7f, 1.0f)));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) return;
        if (player.getRandom().nextInt(AVERAGE_GAP_TICKS) != 0) return;
        Layer.ofDimension(level.dimension().location()).ifPresent(layer -> playOne(level, player, layer));
    }

    /** One random sound of the circle, 6 to 16 blocks from the player in a random direction. */
    public static void playOne(ServerLevel level, ServerPlayer player, Layer layer) {
        List<Sfx> list = SOUNDS.get(layer);
        if (list == null || list.isEmpty()) return;
        Sfx sfx = list.get(player.getRandom().nextInt(list.size()));
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(sfx.id()));
        if (sound == null) return; // an unknown id is skipped instead of crashing
        double angle = player.getRandom().nextDouble() * Math.PI * 2;
        double dist = 6 + player.getRandom().nextDouble() * 10;
        float pitch = sfx.pitchMin() + player.getRandom().nextFloat() * (sfx.pitchMax() - sfx.pitchMin());
        level.playSound(null, player.getX() + Math.cos(angle) * dist, player.getY(), player.getZ() + Math.sin(angle) * dist,
                sound, SoundSource.AMBIENT, sfx.volume(), pitch);
    }
}
