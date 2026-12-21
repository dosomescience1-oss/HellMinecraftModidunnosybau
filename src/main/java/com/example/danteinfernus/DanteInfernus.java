package com.example.danteinfernus;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DanteInfernus.MODID)
public class DanteInfernus {
    public static final String MODID = "danteinfernus";

    public DanteInfernus(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModAttachments.TYPES.register(modBus);
    }
}
