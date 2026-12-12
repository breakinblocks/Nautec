package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.client.sonar.SonarScanner;
import com.breakinblocks.nautec.client.sonar.SonarWave;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import com.breakinblocks.nautec.content.blockentities.MixerBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTFluids;
import com.breakinblocks.nautec.data.LegacyAttachmentData;
import com.breakinblocks.nautec.data.NTDataAttachments;
import com.breakinblocks.nautec.registries.NTAttachmentTypes;
import com.breakinblocks.nautec.registries.NTAugmentSlots;
import com.breakinblocks.nautec.registries.NTAugments;
import com.breakinblocks.nautec.registries.NTRecipes;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.fluids.FluidStack;

public final class ClientAcceptanceRegressionTests {
    private static BlockGetter sonarFixture(Map<BlockPos, BlockState> blocks) {
        return new BlockGetter() {
            public BlockEntity getBlockEntity(BlockPos pos) { return null; }
            public BlockState getBlockState(BlockPos pos) { return blocks.getOrDefault(pos, Blocks.STONE.defaultBlockState()); }
            public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
            public int getHeight() { return 384; }
            public int getMinY() { return -64; }
        };
    }

    public static void register(NTTestRegistrar r) {
        r.add("acceptance/sonar_fractional_and_section_boundaries", 40, helper -> {
            BlockGetter fixture = sonarFixture(Map.of(new BlockPos(16,0,0), Blocks.DIAMOND_ORE.defaultBlockState(),
                    new BlockPos(14,0,0), Blocks.IRON_ORE.defaultBlockState(),
                    new BlockPos(0,0,0), Blocks.DIAMOND_ORE.defaultBlockState()));
            for (Vec3 center : new Vec3[]{new Vec3(15.75,0.5,0.5), new Vec3(-0.25,0.5,0.5)}) {
                SonarScanner scanner = new SonarScanner(fixture, center, 0.8);
                while (!scanner.isDone()) scanner.tick();
                helper.assertValueEqual(1, scanner.collectClusters().size(), "Fractional radius crosses section boundary without admitting out-of-range ore");
            }
            helper.succeed();
        });
        r.add("acceptance/sonar_incremental_vein_merges", 40, helper -> {
            BlockGetter fixture = sonarFixture(Map.of(new BlockPos(15,0,0), Blocks.DIAMOND_ORE.defaultBlockState(),
                    new BlockPos(16,0,0), Blocks.DIAMOND_ORE.defaultBlockState(),
                    new BlockPos(17,0,0), Blocks.DIAMOND_ORE.defaultBlockState(),
                    new BlockPos(16,1,0), Blocks.IRON_ORE.defaultBlockState(),
                    new BlockPos(18,1,0), Blocks.DIAMOND_ORE.defaultBlockState()));
            SonarScanner scanner = new SonarScanner(fixture, new BlockPos(15,0,0), 8);
            while (!scanner.isDone()) { scanner.tick(1); scanner.collectClusters(); }
            helper.assertValueEqual(3, scanner.collectClusters().size(), "Merge across sections, but not across ore types or diagonal corners");
            helper.assertTrue(scanner.collectClusters().stream().anyMatch(cluster -> cluster.box().getXsize() == 3), "Connected vein spans both sections");
            helper.succeed();
        });
        r.add("acceptance/sonar_wave_clears_entire_scan_range", 40, helper -> {
            helper.assertValueEqual(40F, SonarWave.durationTicks(12), "Reference scan duration at 12 chunks");
            helper.assertValueEqual(10F, SonarWave.durationTicks(3), "Duration scales with render distance");
            for (float range : new float[]{1F, 48F, 128F}) {
                float previous = SonarWave.radius(range, 0F, SonarWave.DURATION_TICKS);
                for (int tick = 1; tick <= SonarWave.DURATION_TICKS; tick++) {
                    float radius = SonarWave.radius(range, tick, SonarWave.DURATION_TICKS);
                    helper.assertTrue(radius > previous, "Wave must advance every tick");
                    previous = radius;
                }
                helper.assertValueEqual(range, previous - SonarWave.BAND_WIDTH, "Trailing edge reaches final ore");
                helper.assertValueEqual(previous, SonarWave.radius(range, 1000F, SonarWave.DURATION_TICKS), "Finished wave is bounded");
                helper.assertValueEqual(SonarWave.radius(range, 0F, SonarWave.DURATION_TICKS), SonarWave.radius(range, -1F, SonarWave.DURATION_TICKS), "Negative interpolation is bounded");
            }
            helper.succeed();
        });
        r.add("acceptance/sonar_finds_nearby_veins_before_scan_finishes", 40, helper -> {
            BlockPos local = new BlockPos(3, 2, 3);
            helper.setBlock(local, Blocks.DIAMOND_ORE);
            BlockPos center = helper.absolutePos(local);
            SonarScanner scanner = new SonarScanner(helper.getLevel(), center, 48);
            scanner.tick();
            helper.assertTrue(!scanner.isDone(), "Fixture must still have distant sections to scan");
            helper.assertTrue(scanner.collectClusters().stream().anyMatch(cluster -> cluster.box().contains(Vec3.atCenterOf(center))),
                    "Nearby ore must be available for reveal before distant sections finish");
            helper.succeed();
        });
        r.add("acceptance/mixer_saved_progress_waits_for_power", 40, helper -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            helper.setBlock(pos, NTBlocks.MIXER.get());
            MixerBlockEntity mixer = helper.getBlockEntity(pos, MixerBlockEntity.class);
            mixer.getFluidTank().fill(new FluidStack(NTFluids.SALT_WATER.getStillFluid(), 1000));
            mixer.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2));
            mixer.getItemStackHandler().setStackInSlot(1, new ItemStack(Items.PRISMARINE_CRYSTALS));
            CompoundTag saved = mixer.saveWithoutMetadata(helper.getLevel().registryAccess());
            saved.putInt("duration", 37);
            mixer.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
            mixer.onLoad();
            for (int tick = 0; tick < 12; tick++) mixer.commonTick();
            helper.assertValueEqual(37, mixer.getDuration(), "Saved progress while laser connections rebuild");
            helper.assertTrue(!mixer.isActive(), "Unpowered mixer must stop its animation");
            mixer.setPowerPerSide(Direction.UP, NTConfig.mixerPower);
            mixer.commonTick();
            helper.assertValueEqual(38, mixer.getDuration(), "Progress resumes when power returns");
            helper.assertTrue(mixer.isActive(), "Powered mixer must resume its animation");
            mixer.getItemStackHandler().setStackInSlot(0, ItemStack.EMPTY);
            mixer.commonTick();
            helper.assertValueEqual(0, mixer.getDuration(), "Invalid inputs must discard saved work");
            helper.assertTrue(!mixer.isActive(), "Invalid recipe must stop the mixer");
            helper.succeed();
        });
        r.add("acceptance/custom_recipe_network_roundtrip", 40, helper -> {
            helper.assertValueEqual(13, NTRecipes.TYPES.getEntries().size(), "Custom recipe type count");
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            try {
                for (var type : NTRecipes.TYPES.getEntries()) {
                    ByteBufCodecs.registry(Registries.RECIPE_TYPE).encode(buffer, type.get());
                    helper.assertTrue(ByteBufCodecs.registry(Registries.RECIPE_TYPE).decode(buffer) == type.get(), "Recipe type identity lost");
                }
                int recipes = 0;
                for (RecipeHolder<?> holder : helper.getLevel().getServer().getRecipeManager().recipeMap().values()) {
                    if (!holder.id().identifier().getNamespace().equals("nautec")) continue;
                    RecipeHolder.STREAM_CODEC.encode(buffer, holder);
                    RecipeHolder<?> decoded = RecipeHolder.STREAM_CODEC.decode(buffer);
                    helper.assertValueEqual(holder.id(), decoded.id(), "Recipe id after network roundtrip");
                    helper.assertTrue(holder.value().getType() == decoded.value().getType(), "Recipe type after network roundtrip");
                    recipes++;
                }
                helper.assertTrue(recipes > 0, "No recipes exercised");
                helper.assertValueEqual(0, buffer.readableBytes(), "Unread network bytes");
            } finally { buffer.release(); }
            helper.succeed();
        });
        r.add("acceptance/legacy_player_attachments_preserved", 40, helper -> {
            CompoundTag legacy = new CompoundTag();
            legacy.putBoolean("nautec:has_nautec_guide", true);
            CompoundTag augment = new CompoundTag();
            augment.putString("type", "nautec:guardian_eye");
            augment.putString("slot", "nautec:eyes");
            CompoundTag augments = new CompoundTag();
            augments.put("nautec:eyes", augment);
            legacy.put("nautec:augments", augments);
            CompoundTag state = new CompoundTag();
            state.putInt("cooldown", 73);
            CompoundTag states = new CompoundTag();
            states.put("nautec:eyes", state);
            legacy.put("nautec:augments_extra_data", states);
            var holder = new AttachmentHolder() {
                public void read(ValueInput input) { deserializeAttachments(input); }
            };
            holder.read(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), legacy));
            helper.assertTrue(holder.getData(NTAttachmentTypes.HAS_NAUTEC_GUIDE), "Legacy guide flag was lost");
            helper.assertTrue(holder.hasData(NTDataAttachments.AUGMENTS), "Legacy augment map was not loaded");
            helper.assertTrue(holder.hasData(NTDataAttachments.AUGMENTS_EXTRA_DATA), "Legacy augment state was not loaded");
            helper.assertTrue(holder.getData(NTDataAttachments.AUGMENTS).get(NTAugmentSlots.EYES.get()).getAugmentType()
                    == NTAugments.GUARDIAN_EYE.get(), "Installed augment changed during migration");
            helper.assertValueEqual(73, holder.getData(NTDataAttachments.AUGMENTS_EXTRA_DATA)
                    .get(NTAugmentSlots.EYES.get()).getIntOr("cooldown", 0), "Saved augment state changed during migration");
            helper.assertTrue(LegacyAttachmentData.upgrade(legacy), "Old data not detected");
            helper.assertTrue(!LegacyAttachmentData.upgrade(legacy), "Upgrade must be idempotent");
            helper.succeed();
        });
    }
}
