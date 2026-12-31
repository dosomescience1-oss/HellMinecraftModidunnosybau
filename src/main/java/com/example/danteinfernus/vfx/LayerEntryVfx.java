package com.example.danteinfernus.vfx;

import com.example.danteinfernus.layer.Layer;
import dev.chocoboy.cascade.Vfx;
import dev.chocoboy.cascade.VfxEmitter;
import dev.chocoboy.cascade.engine.effect.BlendMode;
import dev.chocoboy.cascade.engine.effect.SpriteId;
import dev.chocoboy.cascade.engine.emitter.ShapeSpec;
import dev.chocoboy.cascade.engine.tween.Easings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** The effect around a player who has just arrived in a circle: a ring, light, and weather of the layer's colour. */
public class LayerEntryVfx {
    public static void play(ServerLevel level, Vec3 pos, Layer layer) {
        int c = layer.effectColor;
        int dark = ((c >> 16 & 0xFF) / 4) << 16 | ((c >> 8 & 0xFF) / 4) << 8 | (c & 0xFF) / 4;
        Vec3 eye = pos.add(0, 1, 0);

        VfxEmitter weather = Vfx.emitter().size(0.3f, 0f, Easings.EASE_OUT_QUAD).alpha(0.9f, 0f, Easings.LINEAR)
                .gradient(Easings.LINEAR, 0xFFFFFF, c, dark);
        switch (layer.style) {
            case MIST -> weather.shape(ShapeSpec.disc(6f)).rate(8f, 40).lifetime(60).speed(0.04f).orbit()
                    .size(1.3f, 2.2f, Easings.LINEAR).alpha(0.4f, 0f, Easings.LINEAR)
                    .sprite(SpriteId.SMOKE).blend(BlendMode.ALPHA).lit().soft();
            case SWIRL -> weather.shape(ShapeSpec.ring(4f)).rate(8f, 40).lifetime(40).speed(0.4f).orbit()
                    .vortex(0, 0, 0, 1f).sprite(SpriteId.SPARK).stretch(1.4f);
            case RISE -> weather.shape(ShapeSpec.disc(5f)).rate(8f, 40).lifetime(50).speed(0.2f).jet(0, 1, 0, 0.3f)
                    .sprite(SpriteId.GLOW);
            case FALL -> weather.shape(ShapeSpec.disc(6f)).rate(10f, 40).lifetime(45).speed(0.05f)
                    .gravity(0, -0.05f, 0).sprite(SpriteId.GLOW);
        }

        Vfx.at(level)
                .light(pos, c, 8f, 80)
                .shake(pos, 0.12f, 30)
                .emit(pos.add(0, layer.style == Layer.Style.FALL ? 6 : 0.2, 0), weather)
                .emit(pos.add(0, 0.2, 0), Vfx.emitter()
                        .shape(ShapeSpec.ring(0.5f)).count(90).lifetime(30).speed(0.6f)
                        .size(0.4f, 0f, Easings.EASE_OUT_QUAD).alpha(0.9f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, 0xFFFFFF, c).sprite(SpriteId.RING))
                .emit(eye, Vfx.emitter() // colour pulled in around the player, then it settles
                        .shape(ShapeSpec.sphere(4f)).count(120).lifetime(30).speed(0.12f).implode()
                        .size(0.2f, 0.04f, Easings.EASE_OUT_QUAD).alpha(0.2f, 1f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, dark, c))
                .play();
    }
}
