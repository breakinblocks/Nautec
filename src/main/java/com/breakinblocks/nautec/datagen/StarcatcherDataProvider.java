package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTLootTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class StarcatcherDataProvider implements DataProvider {
    private static final String TEXTURES = "starcatcher:textures/gui/minigame/";

    private final PackOutput.PathProvider fish;
    private final PackOutput.PathProvider dataMaps;

    public StarcatcherDataProvider(PackOutput output) {
        this.fish = output.createPathProvider(PackOutput.Target.DATA_PACK, "starcatcher/fish");
        this.dataMaps = output.createPathProvider(PackOutput.Target.DATA_PACK, "data_maps/starcatcher/fish");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                save(output, siltSkipper(), fish.json(Nautec.rl("silt_skipper"))),
                save(output, treasures(), dataMaps.json(Identifier.fromNamespaceAndPath(StarcatcherTags.MODID, "treasures"))));
    }

    private static CompletableFuture<?> save(CachedOutput output, JsonElement json, Path path) {
        return DataProvider.saveStable(output, json, path);
    }

    private static JsonObject siltSkipper() {
        JsonObject root = new JsonObject();
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:mod_loaded");
        condition.addProperty("modid", StarcatcherTags.MODID);
        root.add("neoforge:conditions", array(condition));
        root.addProperty("base_chance", 5);

        JsonObject catchInfo = new JsonObject();
        catchInfo.addProperty("entity", "nautec:silt_skipper");
        catchInfo.add("fish_bucket", identifier("nautec:silt_skipper_bucket"));
        catchInfo.add("item", identifier("nautec:silt_skipper"));
        root.add("catch_info", catchInfo);

        JsonObject difficulty = new JsonObject();
        difficulty.addProperty("decay", 1.0);
        difficulty.addProperty("hp", 75);
        difficulty.addProperty("missPenalty", 5);
        difficulty.add("modifiers", new JsonArray());
        difficulty.addProperty("speed", 8);
        difficulty.add("sweetspots", array(sweetspot(22, 15, "normal"), sweetspot(15, 20, "thin")));
        root.add("difficulty", difficulty);

        root.addProperty("has_guide_entry", true);
        root.addProperty("rarity", "common");

        JsonObject dimension = new JsonObject();
        dimension.addProperty("type", "starcatcher:dimension");
        dimension.addProperty("dimension_entry", "overworld");
        dimension.addProperty("translation_override", "dimension.minecraft.overworld");
        JsonObject biomes = new JsonObject();
        biomes.addProperty("type", "starcatcher:biome");
        biomes.add("biomes", strings("nautec:abyssal_trench", "nautec:bioluminescent_grove", "nautec:prismarine_reef"));
        biomes.add("blacklist", new JsonArray());
        JsonObject fluid = new JsonObject();
        fluid.addProperty("type", "starcatcher:fluid");
        fluid.add("fluids", strings("minecraft:water"));
        fluid.addProperty("translation_override", "fluid.starcatcher.water");
        root.add("restrictions", array(dimension, biomes, fluid));

        JsonObject size = new JsonObject();
        size.addProperty("average_size_cm", 18.0);
        size.addProperty("average_weight_grams", 90.0);
        size.addProperty("deviation_size_cm", 6.0);
        size.addProperty("deviation_weight_grams", 40.0);
        size.addProperty("golden_chance", 0.02);
        root.add("size_and_weight", size);
        root.addProperty("skips_minigame", false);

        JsonObject textures = new JsonObject();
        textures.addProperty("buttons", TEXTURES + "buttons.png");
        textures.addProperty("handle", TEXTURES + "handle.png");
        textures.addProperty("rod", TEXTURES + "rod.png");
        textures.addProperty("tank", TEXTURES + "tanks/surface.png");
        textures.addProperty("treasure", TEXTURES + "treasure.png");
        textures.addProperty("wheels", TEXTURES + "wheels.png");
        root.add("textures", textures);
        return root;
    }

    private static JsonObject treasures() {
        JsonObject lootTable = new JsonObject();
        lootTable.addProperty("loot_table", NTLootTables.LUCKY_ZONE_TREASURE.identifier().toString());
        JsonObject entry = new JsonObject();
        entry.add("blacklist", strings("minecraft:ink_sac", "nautec:luminous_membrane"));
        entry.add("loot_tables", array(lootTable));
        JsonObject values = new JsonObject();
        values.add("nautec:silt_skipper", entry);
        JsonObject root = new JsonObject();
        root.add("values", values);
        return root;
    }

    private static JsonObject sweetspot(int hitbox, int reward, String texture) {
        JsonObject spot = new JsonObject();
        spot.addProperty("color_as_int", -15732736);
        spot.addProperty("hitbox_size_in_pixels", hitbox);
        spot.addProperty("is_flip", false);
        spot.addProperty("moving_rate", 1.0);
        spot.addProperty("reward", reward);
        spot.addProperty("sweetspot_type", "starcatcher:normal");
        spot.addProperty("texture_path", TEXTURES + "spots/" + texture + ".png");
        spot.addProperty("vanishing_rate", 0.0);
        return spot;
    }

    private static JsonObject identifier(String id) {
        JsonObject object = new JsonObject();
        object.addProperty("identifier", id);
        return object;
    }

    private static JsonArray strings(String... values) {
        JsonArray array = new JsonArray();
        for (String value : values) {
            array.add(value);
        }
        return array;
    }

    private static JsonArray array(JsonElement... values) {
        JsonArray array = new JsonArray();
        for (JsonElement value : values) {
            array.add(value);
        }
        return array;
    }

    @Override
    public String getName() {
        return "Starcatcher data for " + Nautec.MODID;
    }
}
