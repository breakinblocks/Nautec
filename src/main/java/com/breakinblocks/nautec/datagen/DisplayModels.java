package com.breakinblocks.nautec.datagen;

import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplate;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;

public final class DisplayModels {
    public static final ExtendedModelTemplate ANCHOR = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 45.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 225.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 3.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 225.0F, 0.0F).translation(0.0F, -0.4F, 0.0F).scale(0.25F, 0.25F, 0.25F))
            .transform(ItemDisplayContext.HEAD, t -> t.translation(0.0F, 4.5F, 0.0F).scale(1.5F, 1.5F, 1.5F))
            .transform(ItemDisplayContext.FIXED, t -> t.scale(0.175F, 0.175F, 0.175F))
            .build();
    public static final String ANCHOR_PARTICLE = "nautec:block/cast_iron_block";
    public static final ExtendedModelTemplate PRISMARINE_CRYSTAL = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 45.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 225.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 3.0F, 0.0F).scale(0.175F, 0.175F, 0.175F))
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 225.0F, 0.0F).translation(0.0F, -0.4F, 0.0F).scale(0.25F, 0.25F, 0.25F))
            .transform(ItemDisplayContext.HEAD, t -> t.translation(0.0F, 4.5F, 0.0F).scale(1.5F, 1.5F, 1.5F))
            .transform(ItemDisplayContext.FIXED, t -> t.scale(0.175F, 0.175F, 0.175F))
            .build();
    public static final String PRISMARINE_CRYSTAL_PARTICLE = "minecraft:block/prismarine";
    public static final ExtendedModelTemplate BACTERIAL_ENRICHMENT_CATALYST = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 225.0F, 0.0F).translation(-1.5F, -0.5F, 0.0F).scale(0.44F, 0.44F, 0.44F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 3.0F, 0.0F).scale(0.22F, 0.22F, 0.22F))
            .transform(ItemDisplayContext.FIXED, t -> t.translation(0.0F, 0.0F, -2.0F).scale(0.4F, 0.4F, 0.4F))
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.3F, 0.3F, 0.3F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.3F, 0.3F, 0.3F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 45.0F, 0.0F).scale(0.32F, 0.32F, 0.32F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 225.0F, 0.0F).scale(0.32F, 0.32F, 0.32F))
            .build();
    public static final String BACTERIAL_ENRICHMENT_CATALYST_PARTICLE = "nautec:block/bacterial_enrichment_catalyst_particle";
    public static final ExtendedModelTemplate LASER_CRAFTING_MATRIX = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 225.0F, 0.0F).scale(0.625F, 0.625F, 0.625F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 3.0F, 0.0F).scale(0.25F, 0.25F, 0.25F))
            .transform(ItemDisplayContext.FIXED, t -> t.scale(0.5F, 0.5F, 0.5F))
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.375F, 0.375F, 0.375F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.375F, 0.375F, 0.375F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 45.0F, 0.0F).scale(0.4F, 0.4F, 0.4F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 225.0F, 0.0F).scale(0.4F, 0.4F, 0.4F))
            .build();
    public static final String LASER_CRAFTING_MATRIX_PARTICLE = "nautec:block/laser_crafting_matrix_particle";
    public static final ExtendedModelTemplate RESONANT_VAULT = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 225.0F, 0.0F).translation(0.0F, -4.81F, 0.0F).scale(0.625F, 0.625F, 0.625F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 1.07F, 0.0F).scale(0.25F, 0.25F, 0.25F))
            .transform(ItemDisplayContext.FIXED, t -> t.translation(0.0F, -3.85F, 0.0F).scale(0.5F, 0.5F, 0.5F))
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, -0.39F, 0.0F).scale(0.375F, 0.375F, 0.375F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75.0F, 45.0F, 0.0F).translation(0.0F, -0.39F, 0.0F).scale(0.375F, 0.375F, 0.375F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 45.0F, 0.0F).translation(0.0F, -3.08F, 0.0F).scale(0.4F, 0.4F, 0.4F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 225.0F, 0.0F).translation(0.0F, -3.08F, 0.0F).scale(0.4F, 0.4F, 0.4F))
            .build();
    public static final String RESONANT_VAULT_PARTICLE = "nautec:block/resonant_cistern_top";
    public static final ExtendedModelTemplate ATLANTEAN_RIFLE_BASE = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .guiLight(UnbakedModel.GuiLight.FRONT)
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.translation(0.0F, 0.0F, 1.0F).scale(0.8F, 0.8F, 0.8F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.translation(0.0F, 0.0F, 1.0F).scale(0.8F, 0.8F, 0.8F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 0.0F, 8.0F).translation(-1.0F, 0.0F, -2.0F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 0.0F, -8.0F).translation(1.0F, 0.0F, -2.0F))
            .transform(ItemDisplayContext.GUI, t -> t.rotation(75.0F, -80.0F, 65.0F).translation(-2.75F, -1.25F, 0.0F).scale(0.7F, 0.7F, 0.7F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 0.0F, 4.0F).scale(0.7F, 0.7F, 0.7F))
            .transform(ItemDisplayContext.FIXED, t -> t.rotation(0.0F, 90.0F, 0.0F).translation(4.0F, 0.0F, 0.0F))
            .transform(ItemDisplayContext.HEAD, t -> t.translation(0.0F, -2.5F, -7.75F))
            .build();
    public static final String ATLANTEAN_RIFLE_BASE_PARTICLE = "nautec:item/atlantean_rifle";
    public static final ExtendedModelTemplate WAVE_JET_BASE = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 180.0F, 0.0F).translation(0.0F, 3.5F, 1.5F).scale(0.6F, 0.6F, 0.6F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 180.0F, 0.0F).translation(0.0F, 3.5F, 1.5F).scale(0.6F, 0.6F, 0.6F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0.0F, 180.0F, 0.0F).translation(0.0F, 3.0F, 2.0F).scale(0.7F, 0.7F, 0.7F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0.0F, 180.0F, 0.0F).translation(0.0F, 3.0F, 2.0F).scale(0.7F, 0.7F, 0.7F))
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30.0F, 135.0F, 0.0F).scale(1.2F, 1.2F, 1.2F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0.0F, 3.0F, 0.0F).scale(0.4F, 0.4F, 0.4F))
            .transform(ItemDisplayContext.FIXED, t -> t.rotation(0.0F, 180.0F, 0.0F).scale(1.2F, 1.2F, 1.2F))
            .transform(ItemDisplayContext.HEAD, t -> t.rotation(0.0F, 180.0F, 0.0F).translation(0.0F, 13.0F, 7.0F))
            .build();
    public static final String WAVE_JET_BASE_PARTICLE = "nautec:item/wave_jet";
    public static final ExtendedModelTemplate SUBMARINE_BASE = ExtendedModelTemplateBuilder.builder()
            .parent(Identifier.withDefaultNamespace("block/block"))
            .requiredTextureSlot(TextureSlot.PARTICLE)
            .build();
    public static final String SUBMARINE_BASE_PARTICLE = "nautec:item/submarine";

    private DisplayModels() {
    }
}
