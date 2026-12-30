package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class LootTableTests {
    public static void register(NTTestRegistrar r) {
        r.add("loot/every_mod_table_parses", 10, helper -> {
            MinecraftServer server = helper.getLevel().getServer();
            List<String> broken = new ArrayList<>();
            int checked = 0;

            for (Identifier file : server.getResourceManager()
                    .listResources("loot_table", path -> path.getPath().endsWith(".json")).keySet()) {
                if (!file.getNamespace().equals(Nautec.MODID)) {
                    continue;
                }
                String path = file.getPath();
                path = path.substring("loot_table/".length(), path.length() - ".json".length());

                checked++;
                ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                        Identifier.fromNamespaceAndPath(Nautec.MODID, path));
                if (server.reloadableRegistries().getLootTable(key) == LootTable.EMPTY) {
                    broken.add(key.identifier().toString());
                }
            }

            if (checked == 0) {
                helper.fail("No Nautec loot table files were found at all, the check is not looking where it should");
            }
            if (!broken.isEmpty()) {
                helper.fail("Loot tables that failed to parse (one bad item or component id kills the whole table): "
                        + String.join(", ", broken));
            }
            Nautec.LOGGER.info("Checked {} Nautec loot tables, all parsed", checked);
            helper.succeed();
        });

        r.add("loot/budding_prismarine_pays_either_way", 10, helper -> {
            ServerLevel level = helper.getLevel();
            LootTable table = level.getServer().reloadableRegistries().getLootTable(
                    ResourceKey.create(Registries.LOOT_TABLE, Nautec.rl("blocks/budding_prismarine")));
            if (table == LootTable.EMPTY) {
                helper.fail("The Budding Prismarine loot table did not load");
                return;
            }

            ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE);
            silk.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SILK_TOUCH), 1);

            List<ItemStack> silkDrops = drops(level, helper, table, silk);
            if (silkDrops.size() != 1 || !silkDrops.getFirst().is(NTBlocks.BUDDING_PRISMARINE.asItem())) {
                helper.fail("Silk Touch should return the block itself, got " + silkDrops);
            }

            for (int attempt = 0; attempt < 40; attempt++) {
                List<ItemStack> plain = drops(level, helper, table, new ItemStack(Items.DIAMOND_PICKAXE));
                if (plain.size() != 1 || !plain.getFirst().is(NTItems.PRISMARINE_CRYSTAL_SHARD.get())) {
                    helper.fail("Mining without Silk Touch should give shards, got " + plain);
                    return;
                }
                int count = plain.getFirst().getCount();
                if (count < 4 || count > 6) {
                    helper.fail("Shards from a plain break should be 4 to 6, got " + count);
                    return;
                }
            }
            helper.succeed();
        });
    }

    private static List<ItemStack> drops(ServerLevel level, GameTestHelper helper, LootTable table, ItemStack tool) {
        return table.getRandomItems(new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))))
                .withParameter(LootContextParams.BLOCK_STATE, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState())
                .withParameter(LootContextParams.TOOL, tool)
                .create(LootContextParamSets.BLOCK));
    }

    private LootTableTests() {
    }
}
