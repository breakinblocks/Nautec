package com.breakinblocks.nautec.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.tags.NTTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class ItemTagProvider extends ItemTagsProvider {

    public ItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Nautec.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(NTTags.Items.AQUATIC_CATALYST, Items.HEART_OF_THE_SEA);
        tag(NTTags.Items.AQUARINE_STEEL, NTItems.AQUARINE_STEEL_INGOT);
        tag(NTTags.Items.INGOTS_AQUARINE_COPPER, NTItems.AQUARINE_COPPER_INGOT);
        tag(Tags.Items.INGOTS, NTTags.Items.INGOTS_AQUARINE_COPPER);
        tag(NTTags.Items.NUGGETS_AQUARINE_COPPER, NTItems.AQUARINE_COPPER_NUGGET);
        tag(Tags.Items.NUGGETS, NTTags.Items.NUGGETS_AQUARINE_COPPER);
        tag(NTTags.Items.STORAGE_BLOCKS_AQUARINE_COPPER, NTBlocks.AQUARINE_COPPER_BLOCK.asItem());
        tag(Tags.BlockItems.STORAGE_BLOCKS.item(), NTTags.Items.STORAGE_BLOCKS_AQUARINE_COPPER);
        tag(NTTags.Items.DUSTS_SALT, NTItems.SALT);
        tag(Tags.Items.DUSTS, NTTags.Items.DUSTS_SALT);
        tag(BlockItemTags.DOORS.item(), NTBlocks.PRESSURE_HATCH.asItem());
        tag(ItemTags.AXES, NTItems.AQUARINE_AXE);
        tag(ItemTags.PICKAXES, NTItems.AQUARINE_PICKAXE);
        tag(ItemTags.SWORDS, NTItems.AQUARINE_SWORD);
        tag(ItemTags.SHOVELS, NTItems.AQUARINE_SHOVEL);
        tag(ItemTags.HOES, NTItems.AQUARINE_HOE);
        tag(ItemTags.HEAD_ARMOR_ENCHANTABLE, NTItems.AQUARINE_HELMET);
        tag(ItemTags.BOW_ENCHANTABLE, NTItems.ATLANTEAN_RIFLE);
        tag(ItemTags.VANISHING_ENCHANTABLE, NTItems.ATLANTEAN_RIFLE, NTItems.NEPTUNES_TRIDENT);
        tag(ItemTags.TRIDENT_ENCHANTABLE, NTItems.NEPTUNES_TRIDENT);
        tag(ItemTags.MELEE_WEAPON_ENCHANTABLE, NTItems.NEPTUNES_TRIDENT);
        tag(ItemTags.SWEEPING_ENCHANTABLE, NTItems.NEPTUNES_TRIDENT);
        tag(ItemTags.CHEST_ARMOR_ENCHANTABLE, NTItems.AQUARINE_CHESTPLATE);
        tag(ItemTags.LEG_ARMOR_ENCHANTABLE, NTItems.AQUARINE_LEGGINGS);
        tag(ItemTags.FOOT_ARMOR_ENCHANTABLE, NTItems.AQUARINE_BOOTS);

        tag(Tags.Items.TOOLS_WRENCH, NTItems.AQUARINE_WRENCH);
        tag(NTTags.Items.LASER_P2P_ATTUNEMENT, NTBlocks.PRISMARINE_RELAY.asItem(), NTBlocks.LASER_JUNCTION.asItem());

        TagAppender<Item> modules = tag(NTTags.Items.SUBMARINE_MODULE);
        for (var module : NTItems.SUBMARINE_MODULES) {
            modules.add(RegistryKeys.item(module.get()));
        }

        tag(NTTags.Items.REPAIRS_AQUARINE_TOOLS, NTItems.AQUARINE_STEEL_INGOT);
        tag(NTTags.Items.REPAIRS_AQUARINE_ARMOR, NTItems.AQUARINE_STEEL_INGOT);
        tag(NTTags.Items.REPAIRS_DIVING_SUIT, Items.COPPER_INGOT);
        tag(NTTags.Items.REPAIRS_PRISMARINE_ARMOR, Items.PRISMARINE);

        this.tag(NTTags.Items.CORALS,
                Items.TUBE_CORAL,
                Items.BRAIN_CORAL,
                Items.BUBBLE_CORAL,
                Items.FIRE_CORAL,
                Items.HORN_CORAL,
                Items.TUBE_CORAL_FAN,
                Items.BRAIN_CORAL_FAN,
                Items.BUBBLE_CORAL_FAN,
                Items.FIRE_CORAL_FAN,
                Items.HORN_CORAL_FAN);

        tag(NTTags.Items.BIOME_TANK_PLANTS,
                NTBlocks.GLOW_POLYP,
                NTBlocks.LUMINESCENT_ALGAE,
                NTBlocks.DEEP_KELP,
                NTBlocks.PRISMARINE_FROND,
                NTBlocks.ABYSSAL_CORAL,
                NTBlocks.VENT_TUBEWORM,
                Items.KELP,
                Items.SEAGRASS,
                Items.SEA_PICKLE,
                Items.TUBE_CORAL,
                Items.BRAIN_CORAL,
                Items.BUBBLE_CORAL,
                Items.FIRE_CORAL,
                Items.HORN_CORAL,
                Items.CACTUS,
                Items.SUGAR_CANE,
                Items.BAMBOO,
                Items.SWEET_BERRIES,
                Items.GLOW_BERRIES,
                Items.RED_MUSHROOM,
                Items.BROWN_MUSHROOM,
                Items.CRIMSON_FUNGUS,
                Items.WARPED_FUNGUS,
                Items.CHORUS_FRUIT,
                Items.COCOA_BEANS);


        optional(commonTag("ingots/allthemodium"), "allthemodium:allthemodium_ingot");
        optional(commonTag("ingots/amethyst_bronze"), "tconstruct:amethyst_bronze_ingot", "hephaestus:amethyst_bronze_ingot");
        optional(commonTag("ingots/beryllium"), "gtceu:beryllium_ingot", "techreborn:beryllium_ingot");
        optional(commonTag("ingots/bismuth"), "gtceu:bismuth_ingot", "techreborn:bismuth_ingot");
        optional(commonTag("ingots/blutonium"), "bigreactors:blutonium_ingot");
        optional(commonTag("ingots/calorite"), "ad_astra:calorite_ingot", "beyond_earth:calorite_ingot");
        optional(commonTag("ingots/cyanite"), "bigreactors:cyanite_ingot");
        optional(commonTag("ingots/desh"), "ad_astra:desh_ingot", "beyond_earth:desh_ingot");
        optional(commonTag("ingots/draconium"), "draconicevolution:draconium_ingot");
        optional(commonTag("ingots/elementium"), "botania:elementium_ingot");
        optional(commonTag("ingots/hepatizon"), "tconstruct:hepatizon_ingot", "hephaestus:hepatizon_ingot");
        optional(commonTag("ingots/knightslime"), "tconstruct:knightslime_ingot", "hephaestus:knightslime_ingot");
        optional(commonTag("ingots/manasteel"), "botania:manasteel_ingot");
        optional(commonTag("ingots/manganese"), "gtceu:manganese_ingot", "techreborn:manganese_ingot");
        optional(commonTag("ingots/manyullyn"), "tconstruct:manyullyn_ingot", "hephaestus:manyullyn_ingot");
        optional(commonTag("ingots/molybdenum"), "gtceu:molybdenum_ingot", "techreborn:molybdenum_ingot");
        optional(commonTag("ingots/neodymium"), "gtceu:neodymium_ingot", "techreborn:neodymium_ingot");
        optional(commonTag("ingots/neutronium"), "avaritia:neutronium_ingot", "extendedcrafting:the_ultimate_ingot");
        optional(commonTag("ingots/ostrum"), "ad_astra:ostrum_ingot", "beyond_earth:ostrum_ingot");
        optional(commonTag("ingots/palladium"), "gtceu:palladium_ingot", "techreborn:palladium_ingot");
        optional(commonTag("ingots/pig_iron"), "tconstruct:pig_iron_ingot", "hephaestus:pig_iron_ingot");
        optional(commonTag("ingots/queens_slime"), "tconstruct:queens_slime_ingot", "hephaestus:queens_slime_ingot");
        optional(commonTag("ingots/rose_gold"), "tconstruct:rose_gold_ingot", "hephaestus:rose_gold_ingot");
        optional(commonTag("ingots/signalum"), "thermal:signalum_ingot");
        optional(commonTag("ingots/slimesteel"), "tconstruct:slimesteel_ingot", "hephaestus:slimesteel_ingot");
        optional(commonTag("ingots/terrasteel"), "botania:terrasteel_ingot");
        optional(commonTag("ingots/thorium"), "gtceu:thorium_ingot", "techreborn:thorium_ingot");
        optional(commonTag("ingots/unobtainium"), "allthemodium:unobtainium_ingot");
        optional(commonTag("ingots/vanadium"), "gtceu:vanadium_ingot", "techreborn:vanadium_ingot");
        optional(commonTag("ingots/vibranium"), "allthemodium:vibranium_ingot");
        optional(commonTag("gems/dark_gem"), "evilcraft:dark_gem");
        optional(StarcatcherTags.COMMON_FISHES, "nautec:silt_skipper");
        optional(StarcatcherTags.FISHABLE, "nautec:silt_skipper");
    }

    private void optional(TagKey<Item> itemTagKey, String... ids) {
        TagAppender<Item> tag = tag(itemTagKey);
        for (String id : ids) {
            tag.addOptional(ResourceKey.create(Registries.ITEM, Identifier.parse(id)));
        }
    }

    private static TagKey<Item> commonTag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
    }

    private void tag(TagKey<Item> itemTagKey, ItemLike... items) {
        TagAppender<Item> tag = tag(itemTagKey);
        for (ItemLike item : items) {
            tag.add(RegistryKeys.item(item));
        }
    }

    @SafeVarargs
    private void tag(TagKey<Item> itemTagKey, TagKey<Item>... items) {
        TagAppender<Item> tag = tag(itemTagKey);
        for (TagKey<Item> item : items) {
            tag.addTag(item);
        }
    }
}
