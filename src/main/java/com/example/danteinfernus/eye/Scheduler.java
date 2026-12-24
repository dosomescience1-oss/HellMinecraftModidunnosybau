package com.example.danteinfernus.eye;

import com.example.danteinfernus.DanteInfernus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Runs a task a given number of server ticks from now. Tasks are lost when the server stops. */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class Scheduler {
    private record Task(int tick, Runnable action) {}

    private static final List<Task> TASKS = new ArrayList<>();

    public static void schedule(MinecraftServer server, int delayTicks, Runnable action) {
        TASKS.add(new Task(server.getTickCount() + delayTicks, action));
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        for (Task task : new ArrayList<>(TASKS)) {
            if (task.tick() <= now) {
                TASKS.remove(task);
                task.action().run();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TASKS.clear();
    }
}
