package com.example.danteinfernus.vfx;

import dev.chocoboy.cascade.Vfx;
import dev.chocoboy.cascade.VfxEmitter;
import dev.chocoboy.cascade.VfxSequence;
import dev.chocoboy.cascade.engine.effect.BlendMode;
import dev.chocoboy.cascade.engine.effect.SpriteId;
import dev.chocoboy.cascade.engine.emitter.ShapeSpec;
import dev.chocoboy.cascade.engine.tween.Easings;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The entrance of each boss: a short charge-up, a signature effect that suits the boss, then a burst, shake
 * and light. All nine bosses from the mind map are here. Call {@link #play} when the boss spawns.
 */
public enum BossIntroVfx {
    CHARON(0xD6FFF0, 0x5FD6B0, 0x103A33),        // Limbo: cold green mist off the water
    MINOS(0xF3D1FF, 0xB04BFF, 0x3A0F5C),         // Lust: violet storm and lightning
    CERBERUS(0xFFE8A8, 0xFF7A1A, 0x6B1A00),      // Gluttony: three jets of fire
    PLUTUS(0xFFF2A0, 0xFFC21F, 0x7A4A00),        // Greed: gold coins
    PHLEGYAS(0xC9D9C0, 0x4D6B45, 0x0D1A12),      // Wrath: black swamp water and bubbles
    FURIES(0xFFD0D0, 0xE02A2A, 0x4A0000),        // Heresy: red swarm
    MINOTAUR(0xE6D6C2, 0xA07A55, 0x3A2A1B),      // Violence: dust and rock
    GERYON(0xE3FFB0, 0x8CCB2E, 0x2B4A0C),        // Fraud: poison green
    SATAN(0xF0FBFF, 0x66B8FF, 0x14123A);         // Treachery: ice, wings of cold

    private final int bright, mid, dark;

    BossIntroVfx(int bright, int mid, int dark) {
        this.bright = bright;
        this.mid = mid;
        this.dark = dark;
    }

    public static BossIntroVfx byName(String name) {
        return valueOf(name.toUpperCase(Locale.ROOT));
    }

    public String commandName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Plays the intro with {@code pos} being where the boss stands. */
    public void play(ServerLevel level, Vec3 pos) {
        Vec3 sky = pos.add(0, 26, 0);
        float big = this == SATAN ? 2f : 1f; // the final boss gets a larger version of everything

        VfxSequence seq = Vfx.at(level)
                .light(pos, mid, 6f * big, 60)
                .parallel(
                        // charge: colour is pulled in from the sides
                        s -> s.emit(pos.add(0, 1, 0), charge(big)),
                        s -> s.shake(pos, 0.04f * big, 30).delay(30).shake(pos, 0.2f * big, 30))
                .delay(10);

        signature(seq, pos, sky);

        seq.delay(20)
                // the reveal, the same for all of them: burst, ring, dome, light
                .shake(pos, 0.45f * big, 25)
                .emit(pos.add(0, 1, 0), reveal(big))
                .emit(pos.add(0, 0.2, 0), ring(big))
                .dome(pos.add(0, -0.5, 0), 7f * big, mid, 40)
                .light(pos, bright, 12f * big, 50)
                .play();
    }

    private VfxEmitter charge(float big) {
        return Vfx.emitter()
                .shape(ShapeSpec.sphere(6f * big))
                .count((int) (220 * big))
                .lifetime(40)
                .speed(0.16f * big)
                .implode()
                .size(0.25f, 0.05f, Easings.EASE_OUT_QUAD)
                .alpha(0.1f, 1f, Easings.LINEAR)
                .gradient(Easings.LINEAR, dark, mid, bright);
    }

    private VfxEmitter reveal(float big) {
        return Vfx.emitter()
                .shape(ShapeSpec.sphere(0.8f))
                .count((int) (300 * big))
                .lifetime(40)
                .speed(0.45f * big)
                .gravity(0, -0.02f, 0)
                .size(0.3f, 0f, Easings.EASE_OUT_QUAD)
                .alpha(1f, 0f, Easings.LINEAR)
                .gradient(Easings.LINEAR, bright, mid, dark);
    }

    private VfxEmitter ring(float big) {
        return Vfx.emitter()
                .shape(ShapeSpec.ring(0.5f))
                .count((int) (100 * big))
                .lifetime(30)
                .speed(0.8f * big)
                .size(0.45f, 0f, Easings.EASE_OUT_QUAD)
                .alpha(0.9f, 0f, Easings.LINEAR)
                .gradient(Easings.LINEAR, bright, mid)
                .sprite(SpriteId.RING);
    }

    /** The part that is different for every boss. */
    private void signature(VfxSequence seq, Vec3 pos, Vec3 sky) {
        switch (this) {
            case CHARON -> seq.emit(pos, Vfx.emitter() // a wall of cold mist rolling out
                    .shape(ShapeSpec.disc(5f)).rate(10f, 30).lifetime(60).speed(0.05f).orbit()
                    .size(1.4f, 2.4f, Easings.LINEAR).alpha(0.5f, 0f, Easings.LINEAR)
                    .gradient(Easings.LINEAR, bright, mid).sprite(SpriteId.SMOKE).blend(BlendMode.ALPHA).lit().soft());
            case MINOS -> seq
                    .emit(pos, Vfx.emitter() // a violet whirlwind
                            .shape(ShapeSpec.ring(5f)).rate(10f, 30).lifetime(40).speed(0.45f).orbit().vortex(0, 0, 0, 1.2f)
                            .size(0.35f, 0f, Easings.EASE_OUT_QUAD).alpha(1f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.SPARK).stretch(1.5f))
                    .beam(sky.add(4, 0, 0), pos, Vfx.beam().color(bright).width(0.5f).arc(3f).duration(6).segments(14))
                    .beam(sky.add(-4, 0, 3), pos.add(2, 0, 0), Vfx.beam().color(mid).width(0.5f).arc(3f).duration(6).segments(14));
            case CERBERUS -> {
                for (int i = 0; i < 3; i++) { // three jets, one for each head
                    double a = i * Math.PI * 2 / 3;
                    seq.emit(pos.add(Math.cos(a) * 2.2, 0.5, Math.sin(a) * 2.2), Vfx.emitter()
                            .shape(ShapeSpec.disc(0.5f)).rate(12f, 25).lifetime(30).speed(0.5f).jet(0, 1, 0, 0.2f)
                            .gravity(0, 0.01f, 0).size(0.5f, 0f, Easings.EASE_OUT_QUAD).alpha(1f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, bright, mid, dark));
                }
            }
            case PLUTUS -> seq.emit(pos.add(0, 3, 0), Vfx.emitter() // a shower of gold coins
                    .shape(ShapeSpec.disc(3.5f)).count(90).lifetime(50).speed(0.05f).gravity(0, -0.05f, 0)
                    .item(Items.GOLD_NUGGET).spin(0.4f).collide(0.4f, 0.2f).size(0.3f, 0.3f, Easings.LINEAR));
            case PHLEGYAS -> seq.emit(pos, Vfx.emitter() // black water and rising bubbles
                    .shape(ShapeSpec.disc(4f)).rate(10f, 30).lifetime(50).speed(0.12f).jet(0, 1, 0, 0.3f)
                    .size(0.3f, 0.05f, Easings.EASE_OUT_QUAD).alpha(0.8f, 0f, Easings.LINEAR)
                    .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.RING));
            case FURIES -> seq.emit(pos.add(0, 5, 0), Vfx.emitter() // a swarm diving to the centre
                    .shape(ShapeSpec.sphere(6f)).count(150).lifetime(45).speed(0.12f)
                    .flock(2.5f, 0.6f, 0.4f, 0.2f, 0.7f).attractor(0, -4f, 0, 0.8f)
                    .size(0.22f, 0f, Easings.EASE_OUT_QUAD).alpha(1f, 0f, Easings.LINEAR)
                    .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.SPARK).stretch(1.2f));
            case MINOTAUR -> seq // he slams down twice: rock thrown up, a dust ring, and the ground shakes
                    .shake(pos, 0.7f, 20)
                    .emit(pos.add(0, 0.5, 0), Vfx.emitter() // big chunks of stone
                            .shape(ShapeSpec.disc(3f)).count(160).lifetime(55).speed(0.7f).jet(0, 1, 0, 0.8f)
                            .gravity(0, -0.08f, 0).block(Blocks.STONE).spin(0.6f).collide(0.3f, 0.3f)
                            .size(0.45f, 0.45f, Easings.LINEAR))
                    .emit(pos.add(0, 0.5, 0), Vfx.emitter() // dark deepslate rubble, a smaller second layer
                            .shape(ShapeSpec.disc(2f)).count(90).lifetime(50).speed(0.55f).jet(0, 1, 0, 1.0f)
                            .gravity(0, -0.08f, 0).block(Blocks.DEEPSLATE).spin(0.6f)
                            .size(0.3f, 0.3f, Easings.LINEAR))
                    .emit(pos.add(0, 0.3, 0), Vfx.emitter() // dust ring racing outward along the ground
                            .shape(ShapeSpec.ring(1f)).count(110).lifetime(40).speed(0.9f)
                            .size(1.2f, 2.6f, Easings.LINEAR).alpha(0.7f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.SMOKE).blend(BlendMode.ALPHA).lit().soft())
                    .delay(10)
                    .shake(pos, 0.9f, 25)
                    .emit(pos.add(0, 0.3, 0), Vfx.emitter() // second, wider ring
                            .shape(ShapeSpec.ring(1f)).count(140).lifetime(45).speed(1.2f)
                            .size(1.4f, 3.2f, Easings.LINEAR).alpha(0.6f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.SMOKE).blend(BlendMode.ALPHA).lit().soft())
                    .emit(pos.add(0, 0.5, 0), Vfx.emitter() // low red embers, his rage
                            .shape(ShapeSpec.sphere(1.5f)).count(80).lifetime(35).speed(0.4f)
                            .gravity(0, -0.02f, 0).size(0.3f, 0f, Easings.EASE_OUT_QUAD).alpha(1f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, 0xFFE0A0, 0xFF5A1F, 0x5A0A00).sprite(SpriteId.SPARK));
            case GERYON -> seq.emit(pos, Vfx.emitter() // drifting poison cloud
                    .shape(ShapeSpec.sphere(3.5f)).rate(10f, 30).lifetime(55).speed(0.04f).curl(0.15f, 0.4f)
                    .size(0.9f, 1.8f, Easings.LINEAR).alpha(0.45f, 0f, Easings.LINEAR)
                    .gradient(Easings.LINEAR, bright, mid, dark).sprite(SpriteId.SMOKE).blend(BlendMode.ALPHA).lit().soft());
            case SATAN -> seq // the final boss: ice shards, a pillar of cold, lightning from several sides
                    .emit(pos, Vfx.emitter()
                            .shape(ShapeSpec.disc(9f)).count(160).lifetime(60).speed(0.4f).jet(0, 1, 0, 0.5f)
                            .gravity(0, -0.03f, 0).shard().spin(0.4f).size(0.5f, 0f, Easings.EASE_OUT_QUAD))
                    .emit(pos, Vfx.emitter()
                            .shape(ShapeSpec.disc(2f)).rate(10f, 30).lifetime(60).speed(1.0f).jet(0, 1, 0, 0.05f)
                            .size(0.7f, 0.1f, Easings.EASE_OUT_QUAD).alpha(0.8f, 0f, Easings.LINEAR)
                            .gradient(Easings.LINEAR, bright, mid, dark).stretch(1.5f))
                    .beam(sky.add(8, 0, 0), pos, Vfx.beam().color(bright).width(0.9f).arc(5f).duration(10).segments(16))
                    .beam(sky.add(-8, 0, 4), pos, Vfx.beam().color(mid).width(0.9f).arc(5f).duration(10).segments(16))
                    .beam(sky.add(0, 0, -9), pos, Vfx.beam().color(bright).width(0.9f).arc(5f).duration(10).segments(16));
        }
    }
}
