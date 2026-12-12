package com.breakinblocks.nautec.content.items;

import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.biome.BiomeResolver;
import com.breakinblocks.nautec.Nautec;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class SeaEyeSearch {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "NauTec Eye of the Sea search");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });
    private static final Set<UUID> PENDING = ConcurrentHashMap.newKeySet();
    private static final int BIOME_STEP_HORIZONTAL = 32;
    private static final int BIOME_STEP_VERTICAL = 64;

    private SeaEyeSearch() {
    }

    public static boolean isSearching(UUID player) {
        return PENDING.contains(player);
    }

    public static boolean start(ServerLevel level, UUID player, BlockPos origin, SeaEyeTarget target, int radius, int biomeRadius,
                                Consumer<Optional<BlockPos>> onMainThread) {
        if (!PENDING.add(player)) {
            return false;
        }
        Request request = Request.capture(level, origin, target, radius, biomeRadius);
        MinecraftServer server = level.getServer();
        CompletableFuture.supplyAsync(request::run, EXECUTOR).whenComplete((found, error) -> server.execute(() -> {
            PENDING.remove(player);
            if (error != null) {
                Nautec.LOGGER.error("Eye of the Sea search failed", error);
            }
            onMainThread.accept(error == null ? Optional.ofNullable(found) : Optional.empty());
        }));
        return true;
    }

    public static @Nullable BlockPos searchNow(ServerLevel level, BlockPos origin, SeaEyeTarget target, int radius, int biomeRadius) {
        return Request.capture(level, origin, target, radius, biomeRadius).run();
    }

    public static @Nullable BlockPos findBiome(BiomeSource source, RandomState randomState, LevelReader height, BlockPos origin,
                                               ResourceKey<Biome> biome, int radius) {
        Pair<BlockPos, Holder<Biome>> found = source.findClosestBiome3d(origin, radius, BIOME_STEP_HORIZONTAL, BIOME_STEP_VERTICAL,
                holder -> holder.is(biome), randomState, height);
        return found == null ? null : found.getFirst();
    }

    private record Request(MinecraftServer server, BlockPos origin, int radius, long seed,
                           Map<RandomSpreadStructurePlacement, List<Holder<Structure>>> placements,
                           @Nullable ResourceKey<Biome> biome, int biomeRadius,
                           ChunkGeneratorStructureState generatorState, RegistryAccess registryAccess, ChunkGenerator generator,
                           BiomeSource biomeSource, RandomState randomState, Climate.Sampler climateSampler,
                           BiomeResolver biomeResolver, StructureTemplateManager templates, LevelReader height) {
        static Request capture(ServerLevel level, BlockPos origin, SeaEyeTarget target, int radius, int biomeRadius) {
            ChunkGeneratorStructureState generatorState = level.getChunkSource().getGeneratorState();
            Map<RandomSpreadStructurePlacement, List<Holder<Structure>>> placements = new LinkedHashMap<>();
            boolean generate = level.getServer().getWorldGenSettings().options().generateStructures();
            Optional<HolderSet.Named<Structure>> tag = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(target.structures());
            if (target.biome() == null && generate && tag.isPresent()) {
                for (Holder<Structure> structure : tag.get()) {
                    for (StructurePlacement placement : generatorState.getPlacementsForStructure(structure)) {
                        if (placement instanceof RandomSpreadStructurePlacement spread) {
                            placements.computeIfAbsent(spread, key -> new ArrayList<>()).add(structure);
                        }
                    }
                }
            }
            ChunkGenerator generator = level.getChunkSource().getGenerator();
            RandomState randomState = level.getChunkSource().randomState();
            Climate.Sampler climateSampler = randomState.createClimateSampler(SamplerContext.builder().enableCaches().build());
            return new Request(level.getServer(), origin.immutable(), radius, generatorState.getLevelSeed(), placements,
                    target.biome(), biomeRadius, generatorState,
                    level.registryAccess(), generator, generator.getBiomeSource(), randomState, climateSampler,
                    generator.getBiomeSource().createResolver(climateSampler), level.getStructureTemplateManager(), level);
        }

        @Nullable BlockPos run() {
            if (biome != null) {
                return searchBiome();
            }
            if (placements.isEmpty()) {
                return null;
            }
            long started = System.nanoTime();
            Stats stats = new Stats();
            BlockPos found = search(stats);
            Nautec.LOGGER.debug("Eye of the Sea search from {} found {} after {} rings, {} candidates, {} full checks in {} ms",
                    origin, found, stats.rings, stats.candidates, stats.fullChecks, (System.nanoTime() - started) / 1_000_000L);
            return found;
        }

        private @Nullable BlockPos searchBiome() {
            long started = System.nanoTime();
            BlockPos found = findBiome(biomeSource, randomState, height, origin, biome, biomeRadius);
            Nautec.LOGGER.debug("Eye of the Sea biome search from {} for {} found {} in {} ms", origin, biome.identifier(),
                    found, (System.nanoTime() - started) / 1_000_000L);
            return found;
        }

        private @Nullable BlockPos search(Stats stats) {
            int originX = SectionPos.blockToSectionCoord(origin.getX());
            int originZ = SectionPos.blockToSectionCoord(origin.getZ());
            for (int ring = 0; ring <= radius; ring++) {
                if (!server.isRunning()) {
                    return null;
                }
                stats.rings = ring + 1;
                BlockPos nearest = null;
                double nearestDistance = Double.MAX_VALUE;
                for (Map.Entry<RandomSpreadStructurePlacement, List<Holder<Structure>>> entry : placements.entrySet()) {
                    BlockPos found = searchRing(entry.getKey(), entry.getValue(), originX, originZ, ring, stats);
                    if (found != null) {
                        double distance = origin.distSqr(found);
                        if (distance < nearestDistance) {
                            nearestDistance = distance;
                            nearest = found;
                        }
                    }
                }
                if (nearest != null) {
                    return nearest;
                }
            }
            return null;
        }

        private @Nullable BlockPos searchRing(RandomSpreadStructurePlacement placement, List<Holder<Structure>> structures,
                                              int originX, int originZ, int ring, Stats stats) {
            int spacing = placement.spacing();
            for (int x = -ring; x <= ring; x++) {
                boolean xEdge = x == -ring || x == ring;
                for (int z = -ring; z <= ring; z++) {
                    if (!xEdge && z != -ring && z != ring) {
                        continue;
                    }
                    ChunkPos candidate = placement.getPotentialStructureChunk(seed, originX + spacing * x, originZ + spacing * z);
                    if (!placement.isStructureChunk(generatorState, candidate.x(), candidate.z())) {
                        continue;
                    }
                    stats.candidates++;
                    for (Holder<Structure> structure : structures) {
                        if (!biomeAllows(structure.value(), candidate)) {
                            continue;
                        }
                        stats.fullChecks++;
                        if (canGenerate(structure.value(), candidate)) {
                            return placement.getLocatePos(candidate);
                        }
                    }
                }
            }
            return null;
        }

        private boolean biomeAllows(Structure structure, ChunkPos chunk) {
            int y = QuartPos.fromBlock(generator.getSeaLevel());
            return structure.biomes().contains(biomeResolver.getNoiseBiome(QuartPos.fromBlock(chunk.getMiddleBlockX()), y,
                            QuartPos.fromBlock(chunk.getMiddleBlockZ())))
                    || structure.biomes().contains(biomeResolver.getNoiseBiome(QuartPos.fromBlock(chunk.getMinBlockX()), y,
                            QuartPos.fromBlock(chunk.getMinBlockZ())));
        }

        private boolean canGenerate(Structure structure, ChunkPos chunk) {
            return structure.findValidGenerationPoint(new Structure.GenerationContext(registryAccess, generator, biomeSource, climateSampler, randomState,
                    templates, seed, chunk, height, structure.biomes()::contains)).isPresent();
        }
    }

    private static final class Stats {
        int rings;
        int candidates;
        int fullChecks;
    }
}
