package com.example.danteinfernus.vfx;

import dev.chocoboy.cascade.Vfx;
import dev.chocoboy.cascade.engine.effect.BlendMode;
import dev.chocoboy.cascade.engine.effect.SpriteId;
import dev.chocoboy.cascade.engine.emitter.ShapeSpec;
import dev.chocoboy.cascade.engine.tween.Easings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** The effect that plays when the Seal of Sins opens a completed gate. */
public class GateVfx {
    private static final int EMBER = 0xFFD27A;
    private static final int FIRE = 0xFF5A1F;
    private static final int BLOOD = 0x8A0F0F;
    private static final int PALE = 0xFFF3D6;

    /**
     * @param center middle of the gate's opening
     * Takes about 4 seconds: light is pulled in, the ground shakes harder and harder, then the gate flares,
     * sends lightning up and out, and a dome of red light blooms and fades.
     */
    public static void activate(ServerLevel level, Vec3 center) {
        Vec3 sky = center.add(0, 24, 0);

        Vfx.at(level)
                // 1. charge: light is pulled into the gate
                .light(center, FIRE, 8f, 70)
                .parallel(
                        s -> s.emit(center, Vfx.emitter()
                                .shape(ShapeSpec.sphere(7f))
                                .count(260)
                                .lifetime(40)
                                .speed(0.18f)
                                .implode()
                                .size(0.25f, 0.05f, Easings.EASE_OUT_QUAD)
                                .alpha(0.1f, 1f, Easings.LINEAR)
                                .gradient(Easings.LINEAR, BLOOD, FIRE, EMBER)),
                        s -> s.shake(center, 0.05f, 20).delay(20).shake(center, 0.15f, 20))
                .delay(10)
                // 2. flare: swirl round the gate
                .emit(center, Vfx.emitter()
                        .shape(ShapeSpec.ring(4f))
                        .rate(8f, 30)
                        .lifetime(35)
                        .speed(0.3f)
                        .orbit()
                        .vortex(0, 0, 0, 0.6f)
                        .size(0.35f, 0f, Easings.EASE_OUT_QUAD)
                        .alpha(1f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, PALE, EMBER, FIRE)
                        .sprite(SpriteId.SPARK))
                .delay(30)
                // 3. release: lightning from above, burst, shockwave, dome
                .shake(center, 0.5f, 30)
                .beam(sky, center, Vfx.beam().color(FIRE).width(0.6f).arc(3f).duration(8).segments(14))
                .beam(sky.add(6, 0, 3), center, Vfx.beam().color(EMBER).width(0.4f).arc(4f).duration(8).segments(12))
                .beam(sky.add(-5, 0, -4), center, Vfx.beam().color(PALE).width(0.4f).arc(4f).duration(8).segments(12))
                .emit(center, Vfx.emitter()
                        .shape(ShapeSpec.sphere(1f))
                        .count(400)
                        .lifetime(45)
                        .speed(0.55f)
                        .gravity(0, -0.02f, 0)
                        .size(0.3f, 0f, Easings.EASE_OUT_QUAD)
                        .alpha(1f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, PALE, EMBER, FIRE, BLOOD))
                .emit(center.add(0, 0.2, 0), Vfx.emitter()
                        .shape(ShapeSpec.ring(0.5f))
                        .count(120)
                        .lifetime(30)
                        .speed(0.9f)
                        .size(0.5f, 0f, Easings.EASE_OUT_QUAD)
                        .alpha(0.9f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, PALE, FIRE)
                        .sprite(SpriteId.RING)
                        .blend(BlendMode.ADDITIVE))
                .dome(center.add(0, -1, 0), 10f, FIRE, 50)
                .light(center, EMBER, 14f, 60)
                .play();
    }
}
