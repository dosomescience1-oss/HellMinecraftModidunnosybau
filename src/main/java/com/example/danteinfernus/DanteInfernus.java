package com.example.danteinfernus;

import com.example.danteinfernus.boss.ModEntities;
import com.example.danteinfernus.eye.ModSounds;
import com.example.danteinfernus.gate.ModStructures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DanteInfernus.MODID)
public class DanteInfernus {
    public static final String MODID = "danteinfernus";

    public DanteInfernus(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModAttachments.TYPES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModStructures.PROCESSORS.register(modBus);
    }
}
