package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.api.worldgen.OceanClimates;
import com.breakinblocks.nautec.worldgen.injection.NTOceanRegion;
import com.breakinblocks.nautec.worldgen.injection.ParameterListMerger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WorldgenInjectionTests {

    private static List<String> featureNames(HolderSet<PlacedFeature> step) {
        List<String> names = new ArrayList<>();
        for (Holder<PlacedFeature> feature : step) {
            feature.unwrapKey().ifPresent(key -> names.add(key.identifier().toString()));
        }
        return names;
    }

    public static void register(NTTestRegistrar r) {
        r.add("worldgen/biomes_invent_no_feature_ordering", 20, helper -> {
            HolderLookup.RegistryLookup<Biome> biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);

            Set<String> foreignAdjacencies = new HashSet<>();
            List<Holder.Reference<Biome>> all = biomes.listElements().toList();
            for (Holder.Reference<Biome> holder : all) {
                if (holder.key().identifier().getNamespace().equals(Nautec.MODID)) {
                    continue;
                }
                List<HolderSet<PlacedFeature>> steps =
                        holder.value().getGenerationSettings().features();
                for (int step = 0; step < steps.size(); step++) {
                    List<String> names = featureNames(steps.get(step));
                    for (int i = 0; i + 1 < names.size(); i++) {
                        foreignAdjacencies.add(step + "|" + names.get(i) + "|" + names.get(i + 1));
                    }
                }
            }

            for (ResourceKey<Biome> key : NTOceanRegion.biomes()) {
                Biome biome = biomes.getOrThrow(key).value();
                List<HolderSet<PlacedFeature>> steps =
                        biome.getGenerationSettings().features();
                for (int step = 0; step < steps.size(); step++) {
                    List<String> names = featureNames(steps.get(step));
                    for (int i = 0; i + 1 < names.size(); i++) {
                        String a = names.get(i);
                        String b = names.get(i + 1);
                        if (a.startsWith(Nautec.MODID + ":") || b.startsWith(Nautec.MODID + ":")) {
                            continue;
                        }
                        if (!foreignAdjacencies.contains(step + "|" + a + "|" + b)) {
                            helper.fail(key.identifier() + " orders " + a + " before " + b + " at generation step "
                                    + step + ", an ordering no other biome establishes. Two non-Nautec features must "
                                    + "only appear adjacent in an order vanilla already uses, otherwise a biome mod "
                                    + "that disagrees produces a feature order cycle and the world fails to generate.");
                        }
                    }
                }
            }
            helper.succeed();
        });

        r.add("worldgen/merger_preserves_coverage", 5, helper -> {
            Climate.ParameterPoint vanilla = point(OceanClimates.NORMAL_TEMPERATURE, OceanClimates.DEEP_OCEAN_CONTINENTALNESS, OceanClimates.SURFACE_DEPTH);
            Climate.ParameterPoint cut = point(OceanClimates.NORMAL_TEMPERATURE, Climate.Parameter.span(-0.85F, -0.455F), OceanClimates.SURFACE_DEPTH);

            List<Climate.ParameterPoint> remainder = ParameterListMerger.subtract(vanilla, cut);
            long covered = remainder.stream().mapToLong(WorldgenInjectionTests::volume).sum() + volume(intersection(vanilla, cut));
            if (covered != volume(vanilla)) {
                helper.fail("Carving lost or duplicated climate volume: " + covered + " != " + volume(vanilla));
            }
            for (Climate.ParameterPoint piece : remainder) {
                if (overlaps(piece, cut)) {
                    helper.fail("A carved piece still overlaps the injected slice: " + piece);
                }
            }
            helper.succeed();
        });
    }

    private static Climate.ParameterPoint point(Climate.Parameter temperature, Climate.Parameter continentalness, Climate.Parameter depth) {
        return new Climate.ParameterPoint(temperature, OceanClimates.FULL_RANGE, continentalness, OceanClimates.FULL_RANGE, depth, OceanClimates.FULL_RANGE, 0L);
    }

    private static long volume(Climate.ParameterPoint point) {
        return span(point.temperature()) * span(point.humidity()) * span(point.continentalness())
                * span(point.erosion()) * span(point.depth()) * span(point.weirdness());
    }

    private static long span(Climate.Parameter parameter) {
        return parameter.max() - parameter.min() + 1L;
    }

    private static Climate.ParameterPoint intersection(Climate.ParameterPoint a, Climate.ParameterPoint b) {
        return new Climate.ParameterPoint(
                overlap(a.temperature(), b.temperature()),
                overlap(a.humidity(), b.humidity()),
                overlap(a.continentalness(), b.continentalness()),
                overlap(a.erosion(), b.erosion()),
                overlap(a.depth(), b.depth()),
                overlap(a.weirdness(), b.weirdness()),
                0L);
    }

    private static Climate.Parameter overlap(Climate.Parameter a, Climate.Parameter b) {
        return new Climate.Parameter(Math.max(a.min(), b.min()), Math.min(a.max(), b.max()));
    }

    private static boolean overlaps(Climate.ParameterPoint a, Climate.ParameterPoint b) {
        return overlaps(a.temperature(), b.temperature()) && overlaps(a.humidity(), b.humidity())
                && overlaps(a.continentalness(), b.continentalness()) && overlaps(a.erosion(), b.erosion())
                && overlaps(a.depth(), b.depth()) && overlaps(a.weirdness(), b.weirdness());
    }

    private static boolean overlaps(Climate.Parameter a, Climate.Parameter b) {
        return a.min() <= b.max() && b.min() <= a.max();
    }

    private WorldgenInjectionTests() {
    }
}
