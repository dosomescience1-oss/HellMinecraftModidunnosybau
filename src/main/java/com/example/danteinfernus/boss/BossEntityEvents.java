package com.example.danteinfernus.boss;

import com.example.danteinfernus.DanteInfernus;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Attributes (both sides) and the renderer (client only) of the bosses. */
public class BossEntityEvents {
    @EventBusSubscriber(modid = DanteInfernus.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static class Common {
        @SubscribeEvent
        public static void attributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.CHARON.get(), Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 300.0)
                    .add(Attributes.MOVEMENT_SPEED, 0.27)
                    .add(Attributes.ATTACK_DAMAGE, 10.0)
                    .add(Attributes.ARMOR, 6.0)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                    .add(Attributes.FOLLOW_RANGE, 48.0)
                    .build());
        }
    }

    @EventBusSubscriber(modid = DanteInfernus.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Client {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.CHARON.get(), CharonRenderer::new);
        }
    }

    /**
     * PLACEHOLDER look: a wither skeleton model made 1.5 times larger. Replace this class with a Blockbench
     * model later (the entity itself does not change).
     */
    public static class CharonRenderer extends HumanoidMobRenderer<CharonEntity, HumanoidModel<CharonEntity>> {
        private static final ResourceLocation TEXTURE =
                ResourceLocation.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png");

        public CharonRenderer(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.WITHER_SKELETON)), 0.9f);
        }

        @Override
        public ResourceLocation getTextureLocation(CharonEntity entity) {
            return TEXTURE;
        }

        @Override
        protected void scale(CharonEntity entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(1.5f, 1.5f, 1.5f);
        }
    }
}
