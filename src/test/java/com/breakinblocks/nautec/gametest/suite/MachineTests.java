package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.AquaticCatalystBlockEntity;
import com.breakinblocks.nautec.content.blockentities.MixerBlockEntity;
import com.breakinblocks.nautec.content.blockentities.PressureForgeBlockEntity;
import com.breakinblocks.nautec.content.menus.PressureForgeMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.GameType;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTFluids;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidStack;

public final class MachineTests {
    private MachineTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("machine/pressure_forge_menu_synthesizer_slot", 5, helper -> {
            BlockPos pos = new BlockPos(4, 1, 4);
            helper.setBlock(pos, NTBlocks.PRESSURE_FORGE.get().defaultBlockState());
            PressureForgeBlockEntity forge = helper.getBlockEntity(pos, PressureForgeBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            PressureForgeMenu menu = new PressureForgeMenu(0, player.getInventory(), forge);
            Slot synthesizer = menu.getSlot(36);
            Slot input = menu.getSlot(37);
            Slot output = menu.getSlot(38);
            helper.assertFalse(synthesizer.mayPlace(new ItemStack(Items.STONE)), "only synthesizers fit the synthesizer slot");
            helper.assertFalse(output.mayPlace(new ItemStack(NTItems.RESONANT_SHARD.get())), "nothing can be placed in the output");
            helper.assertTrue(input.mayPlace(new ItemStack(NTItems.RESONANT_SHARD.get())), "inputs go in the input slot");
            synthesizer.set(new ItemStack(NTItems.PRESSURE_SYNTHESIZER.get()));
            helper.assertValueEqual(PressureForgeBlockEntity.Synthesizer.BASIC, forge.getSynthesizer(), "placing a synthesizer fits it");
            ItemStack taken = synthesizer.remove(1);
            helper.assertTrue(taken.is(NTItems.PRESSURE_SYNTHESIZER.get()), "taking it out returns the synthesizer");
            helper.assertValueEqual(PressureForgeBlockEntity.Synthesizer.NONE, forge.getSynthesizer(), "and leaves the forge without one");
            helper.assertTrue(PressureForgeBlockEntity.isInput(helper.getLevel(), new ItemStack(NTItems.RESONANT_SHARD.get())), "a recipe input");
            helper.assertFalse(PressureForgeBlockEntity.isInput(helper.getLevel(), new ItemStack(Items.STONE)), "stone is not a forge input");
            helper.succeed();
        });

        r.add("machine/advanced_catalyst_burns_a_short_stack_at_its_size", 120, helper -> {
            BlockPos catalystPos = new BlockPos(2, 1, 4);
            BlockPos mixerPos = new BlockPos(5, 1, 4);
            helper.setBlock(catalystPos, NTBlocks.ADVANCED_AQUATIC_CATALYST.get().defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.WEST));
            helper.setBlock(mixerPos, NTBlocks.MIXER.get().defaultBlockState());

            AquaticCatalystBlockEntity catalyst = helper.getBlockEntity(catalystPos, AquaticCatalystBlockEntity.class);
            helper.runAfterDelay(1, () ->
                    catalyst.getItemStackHandler().setStackInSlot(0, new ItemStack(NTItems.PRISMARINE_CRYSTAL_SHARD.get(), 3)));

            helper.runAfterDelay(60, () -> {
                helper.assertTrue(catalyst.getItemStackHandler().getStackInSlot(0).isEmpty(), "all three shards burn together");
                helper.assertValueEqual(3, catalyst.getFuelBurned(), "shards in the current burn");
                MixerBlockEntity receiver = helper.getBlockEntity(mixerPos, MixerBlockEntity.class);
                helper.assertValueEqual(60, receiver.getPower(), "three shards give three times one shard's power");
                helper.succeed();
            });
        });

        r.add("machine/aquatic_catalyst_keeps_recipeless_items", 80, helper -> {
            BlockPos catalystPos = new BlockPos(4, 1, 4);
            helper.setBlock(catalystPos, NTBlocks.AQUATIC_CATALYST.get().defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.WEST));

            AquaticCatalystBlockEntity catalyst = helper.getBlockEntity(catalystPos, AquaticCatalystBlockEntity.class);
            if (catalyst == null) {
                helper.fail("Expected AquaticCatalystBlockEntity");
                return;
            }
            helper.runAfterDelay(1, () ->
                    catalyst.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.STICK, 3)));

            helper.runAfterDelay(50, () -> {
                helper.assertTrue(!catalyst.isActive(), "Catalyst should not activate for a recipe-less item");
                ItemStack slot = catalyst.getItemStackHandler().getStackInSlot(0);
                helper.assertTrue(slot.is(Items.STICK), "Recipe-less item should remain in the slot");
                helper.assertValueEqual(3, slot.getCount(), "recipe-less item count after idling");
                helper.succeed();
            });
        });

        r.add("machine/mixer_requires_power", 120, helper -> {
            BlockPos mixerPos = new BlockPos(4, 1, 4);
            helper.setBlock(mixerPos, NTBlocks.MIXER.get().defaultBlockState());

            MixerBlockEntity mixer = helper.getBlockEntity(mixerPos, MixerBlockEntity.class);
            if (mixer == null) {
                helper.fail("Expected MixerBlockEntity");
                return;
            }
            mixer.getFluidTank().fill(
                    new FluidStack(NTFluids.SALT_WATER.getStillFluid(), 1000));
            mixer.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2));
            mixer.getItemStackHandler().setStackInSlot(1, new ItemStack(Items.PRISMARINE_CRYSTALS));

            helper.runAfterDelay(80, () -> {
                helper.assertTrue(!mixer.isActive(), "Mixer should not run without laser power");
                helper.assertValueEqual(0, mixer.getDuration(), "mixer progress without power");
                helper.assertTrue(mixer.getItemStackHandler().getStackInSlot(MixerBlockEntity.OUTPUT_SLOT).isEmpty(),
                        "Mixer output should be empty without power");
                helper.assertValueEqual(1000, mixer.getInputFluidAmount(), "input fluid untouched without power");
                helper.succeed();
            });
        });
    }
}
