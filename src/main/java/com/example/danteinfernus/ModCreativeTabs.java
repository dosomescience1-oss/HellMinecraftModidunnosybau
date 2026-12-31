package com.example.danteinfernus;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DanteInfernus.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> INFERNUM = TABS.register("infernum",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.danteinfernus"))
                    .icon(() -> new ItemStack(ModItems.INFERNUM_EYE.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.INFERNUM_EYE.get());
                        output.accept(ModItems.ATONEMENT.get());
                        ModItems.SIN_ITEMS.values().forEach(sin -> output.accept(sin.get())); // in the order of the nine layers
                    })
                    .build());
}
