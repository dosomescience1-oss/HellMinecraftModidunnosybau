package com.example.danteinfernus.limbo;

import com.example.danteinfernus.DanteInfernus;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.world.phys.Vec3;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** The Limbo dimension: its key and the list of spawn points taken from the black wool markers in the map. */
public class Limbo {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(DanteInfernus.MODID, "limbo"));

    private static int[][] spawns = null;

    /** A random spawn point as {x, y, z}: the block a player should stand in. */
    public static int[] randomSpawn(Random random) {
        int[][] all = spawns();
        return all[random.nextInt(all.length)];
    }

    private static synchronized int[][] spawns() {
        if (spawns == null) {
            try (Reader reader = new InputStreamReader(
                    Limbo.class.getResourceAsStream("/limbo/spawns.json"), StandardCharsets.UTF_8)) {
                spawns = new Gson().fromJson(reader, int[][].class);
            } catch (Exception e) {
                throw new IllegalStateException("Could not read Limbo spawn points", e);
            }
        }
        return spawns;
    }

    private static Vec3 bossSpawn = null;

    /** The middle of the red marker box in the map, on its floor: where Charon appears. */
    public static synchronized Vec3 bossSpawn() {
        if (bossSpawn == null) {
            try (Reader reader = new InputStreamReader(
                    Limbo.class.getResourceAsStream("/limbo/boss_spawn.json"), StandardCharsets.UTF_8)) {
                JsonObject json = new Gson().fromJson(reader, JsonObject.class);
                bossSpawn = new Vec3(json.get("x").getAsDouble(), json.get("y").getAsDouble(), json.get("z").getAsDouble());
            } catch (Exception e) {
                throw new IllegalStateException("Could not read Limbo boss spawn point", e);
            }
        }
        return bossSpawn;
    }
}
