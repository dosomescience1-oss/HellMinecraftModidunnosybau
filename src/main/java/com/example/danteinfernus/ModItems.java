package com.example.danteinfernus;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DanteInfernus.MODID);
    public static final Map<Sin, DeferredItem<Item>> SIN_ITEMS = new EnumMap<>(Sin.class);

    /** Fills the inventory slots locked by the Sin of Greed. Never droppable, removed if it leaves those slots. */
    public static final DeferredItem<Item> SEALED_SLOT =
            ITEMS.registerSimpleItem("sealed_slot", new Item.Properties().stacksTo(1));

    /** Crafted. Given to a Cleric to get a replacement Sin item for a sin the player already has. */
    public static final DeferredItem<Item> ATONEMENT =
            ITEMS.registerSimpleItem("atonement", new Item.Properties());

    static {
        for (Sin sin : Sin.values()) {
            SIN_ITEMS.put(sin, ITEMS.registerSimpleItem("sin_" + sin.getSerializedName(),
                    new Item.Properties().stacksTo(1)));
        }
    }
}
