package com.example.danteinfernus.eye;

import dev.chocoboy.cascade.Vfx;
import dev.chocoboy.cascade.engine.effect.BlendMode;
import dev.chocoboy.cascade.engine.effect.SpriteId;
import dev.chocoboy.cascade.engine.emitter.ShapeSpec;
import dev.chocoboy.cascade.engine.math.Vec3f;
import dev.chocoboy.cascade.engine.tween.Easings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** All Cascade effects for the Infernum Eye in one place, so colours and sizes are easy to tune. */
public class EyeVfx {
    private static final int PALE = 0xCFF6FF;
    private static final int BLUE = 0x4FC3FF;
    private static final int DEEP = 0x2A1B8F;

    /** The Eye's call: a ring of light that spreads out around the player. */
    public static void call(ServerLevel level, Vec3 pos, float scale) {
        Vfx.emitter()
                .shape(ShapeSpec.ring(0.6f))
                .count((int) (70 * scale))
                .lifetime(28)
                .speed(0.22f * scale)
                .size(0.28f, 0f, Easings.EASE_OUT_QUAD)
                .alpha(0.9f * scale, 0f, Easings.LINEAR)
                .gradient(Easings.LINEAR, PALE, BLUE, DEEP)
                .sprite(SpriteId.RING)
                .play(level, pos.add(0, 0.2, 0));
    }

    /** The echo adds a faint light under the player; the quieter ring comes from {@link #call}. */
    public static void echo(ServerLevel level, Vec3 pos) {
        Vfx.light(level, pos, BLUE, 6f, 30);
    }

    /** One 5-second stretch of the gate marker: a pillar of blue fire with light and a small rumble. */
    public static void pillar(ServerLevel level, Vec3 base) {
        Vfx.shake(level, base, 0.08f, 40);
        Vfx.light(level, base, BLUE, 10f, 100);
        Vfx.effect()
                .add(Vfx.emitter() // the column itself
                        .shape(ShapeSpec.disc(1.2f))
                        .rate(4f, 100)
                        .lifetime(60)
                        .speed(0.9f)
                        .jet(0, 1, 0, 0.05f)
                        .size(0.45f, 0.05f, Easings.EASE_OUT_QUAD)
                        .alpha(0.8f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, PALE, BLUE, DEEP)
                        .blend(BlendMode.ADDITIVE)
                        .stretch(1.2f))
                .add(Vfx.emitter() // a slow swirl around the base
                        .shape(ShapeSpec.ring(2.5f))
                        .rate(2f, 100)
                        .lifetime(50)
                        .speed(0.12f)
                        .orbit()
                        .size(0.3f, 0f, Easings.EASE_OUT_QUAD)
                        .alpha(0.7f, 0f, Easings.LINEAR)
                        .gradient(Easings.LINEAR, BLUE, DEEP)
                        .sprite(SpriteId.SPARK))
                .play(level, base);
    }

    /**
     * An arrow of light floating in front of the player and pointing toward (dx, dz). Each call draws it for
     * about 8 ticks, so it is called every 4 ticks and follows the player as they move.
     */
    public static void arrow(ServerLevel level, Vec3 playerPos, double dx, double dz) {
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 4) return; // already at the gate
        double ux = dx / len, uz = dz / len;
        Vec3 start = playerPos.add(ux * 2.5, 1.1, uz * 2.5);
        Vec3 tip = start.add(ux * 4.5, 0, uz * 4.5);
        Vec3 shaftEnd = tip.subtract(start); // local to `start`
        Vec3f zero = new Vec3f(0, 0, 0);
        arrowLine(level, start, zero, new Vec3f((float) shaftEnd.x, 0, (float) shaftEnd.z), 36);
        for (double sign : new double[] {1, -1}) { // the two sides of the arrowhead, swept back from the tip
            double ang = Math.toRadians(150 * sign);
            double hx = ux * Math.cos(ang) - uz * Math.sin(ang);
            double hz = ux * Math.sin(ang) + uz * Math.cos(ang);
            arrowLine(level, start, new Vec3f((float) shaftEnd.x, 0, (float) shaftEnd.z),
                    new Vec3f((float) (shaftEnd.x + hx * 1.6), 0, (float) (shaftEnd.z + hz * 1.6)), 16);
        }
    }

    private static void arrowLine(ServerLevel level, Vec3 origin, Vec3f from, Vec3f to, int count) {
        Vfx.emitter()
                .shape(ShapeSpec.line(from, to))
                .count(count)
                .lifetime(8)
                .speed(0.01f)
                .size(0.16f, 0.06f, Easings.LINEAR)
                .alpha(1f, 0.2f, Easings.LINEAR)
                .gradient(Easings.LINEAR, PALE, BLUE)
                .blend(BlendMode.ADDITIVE)
                .play(level, origin);
    }
}
