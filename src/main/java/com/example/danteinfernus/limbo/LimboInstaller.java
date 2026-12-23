package com.example.danteinfernus.limbo;

import com.example.danteinfernus.DanteInfernus;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Copies the pre-built Limbo map (Minecraft region files shipped inside the mod) into the world's Limbo
 * dimension folder the first time a world loads. An existing Limbo folder with region files is never touched.
 */
@EventBusSubscriber(modid = DanteInfernus.MODID)
public class LimboInstaller {
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Path root = event.getServer().getWorldPath(LevelResource.ROOT);
        Path regionDir = DimensionType.getStorageFolder(Limbo.DIMENSION, root).resolve("region");
        try {
            if (Files.isDirectory(regionDir)) {
                try (Stream<Path> files = Files.list(regionDir)) {
                    if (files.anyMatch(p -> p.getFileName().toString().endsWith(".mca"))) return;
                }
            }
            Files.createDirectories(regionDir);
            try (InputStream list = LimboInstaller.class.getResourceAsStream("/limbo/regions.txt")) {
                for (String name : new String(list.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                    if (name.isBlank()) continue;
                    try (InputStream in = LimboInstaller.class.getResourceAsStream("/limbo/region/" + name.trim())) {
                        Files.copy(in, regionDir.resolve(name.trim()), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not install the Limbo map", e);
        }
    }
}
