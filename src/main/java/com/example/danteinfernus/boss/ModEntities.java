package com.example.danteinfernus.boss;

import com.example.danteinfernus.DanteInfernus;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, DanteInfernus.MODID);

    /** The hitbox is 1.4 wide and 3.0 tall, about the size of the red marker box in the map. */
    public static final Supplier<EntityType<CharonEntity>> CHARON = ENTITIES.register("charon",
            () -> EntityType.Builder.of(CharonEntity::new, MobCategory.MONSTER)
                    .sized(1.4f, 3.0f)
                    .clientTrackingRange(16)
                    .fireImmune()
                    .build("charon"));
}
