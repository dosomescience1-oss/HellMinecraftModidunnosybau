package com.example.danteinfernus.boss;

import com.example.danteinfernus.DanteInfernus;
import com.example.danteinfernus.eye.Scheduler;
import com.example.danteinfernus.limbo.Limbo;
import com.example.danteinfernus.vfx.BossIntroVfx;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The fight in Limbo: when a player walks into the arena and Charon is not yet defeated, he appears on the
 * red marker spot with his entrance effect.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LimboBoss {
    /** A player closer than this (flat distance, in blocks) to the marker starts the fight. Change it to fit the arena. */
    public static final double TRIGGER_RADIUS = 28;
    private static final double TRIGGER_HEIGHT = 12;
    private static final int INTRO_TICKS = 90;

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 10 != 0) return;
        ServerLevel level = server.getLevel(Limbo.DIMENSION);
        if (level == null || level.players().isEmpty()) return;
        if (BossProgress.get(level).isDefeated(CharonEntity.ID)) return;

        Vec3 spot = Limbo.bossSpawn();
        boolean someoneInside = false;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            double dx = player.getX() - spot.x, dz = player.getZ() - spot.z;
            if (dx * dx + dz * dz < TRIGGER_RADIUS * TRIGGER_RADIUS && Math.abs(player.getY() - spot.y) < TRIGGER_HEIGHT) {
                someoneInside = true;
                break;
            }
        }
        if (someoneInside && find(level) == null) spawn(level);
    }

    public static CharonEntity find(ServerLevel level) {
        Vec3 spot = Limbo.bossSpawn();
        List<CharonEntity> found = level.getEntitiesOfClass(CharonEntity.class,
                new AABB(spot.x - 80, spot.y - 40, spot.z - 80, spot.x + 80, spot.y + 40, spot.z + 80));
        return found.isEmpty() ? null : found.get(0);
    }

    /** Spawns Charon on the marker, with the entrance effect. Does nothing if he is already there. */
    public static CharonEntity spawn(ServerLevel level) {
        return spawnAt(level, Limbo.bossSpawn());
    }

    public static CharonEntity spawnAt(ServerLevel level, Vec3 pos) {
        CharonEntity charon = ModEntities.CHARON.get().create(level);
        if (charon == null) return null;
        charon.moveTo(pos.x, pos.y, pos.z, 0f, 0f);
        charon.finalizeSpawn(level, level.getCurrentDifficultyAt(charon.blockPosition()), MobSpawnType.EVENT, null);
        charon.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SHOVEL)); // placeholder oar
        charon.setDropChance(EquipmentSlot.MAINHAND, 0f);
        charon.startIntro(INTRO_TICKS);
        level.addFreshEntity(charon);
        BossIntroVfx.CHARON.play(level, pos);
        return charon;
    }
}
