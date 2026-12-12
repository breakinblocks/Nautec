package com.breakinblocks.nautec.datagen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.OverworldFunctionSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class NTDensityFunctions {
    public static final String DEEPER_OCEANS = "deeper_oceans";

    private static final ResourceKey<DensityFunction> Y = ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace("y"));
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE =
            ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace("overworld/base_3d_noise"));

    private static final ResourceKey<DensityFunction> OVERWORLD_GRADIENT = deeperOceans("overworld/warped_gradient");
    private static final ResourceKey<DensityFunction> OVERWORLD_FACTOR = deeperOceans("overworld/warped_factor");
    private static final ResourceKey<DensityFunction> AMPLIFIED_FACTOR = deeperOceans("overworld_amplified/warped_factor");
    private static final ResourceKey<DensityFunction> LARGE_GRADIENT = deeperOceans("overworld_large_biomes/warped_gradient");
    private static final ResourceKey<DensityFunction> LARGE_FACTOR = deeperOceans("overworld_large_biomes/warped_factor");

    private NTDensityFunctions() {
    }

    public static void bootstrap(BootstrapContext<DensityFunction> context) {
        HolderGetter<DensityFunction> functions = context.lookup(Registries.DENSITY_FUNCTION);
        HolderGetter<NormalNoise> noises = context.lookup(Registries.NOISE);
        DensityFunction continents = ref(functions, NoiseRouterData.OVERWORLD_FUNCTIONS.continents());
        DensityFunction largeContinents = ref(functions, NoiseRouterData.LARGE_OVERWORLD_FUNCTIONS.continents());

        context.register(OVERWORLD_GRADIENT, warpedGradient(functions, continents));
        context.register(LARGE_GRADIENT, warpedGradient(functions, largeContinents));
        context.register(OVERWORLD_FACTOR, warpedFactor(functions, NoiseRouterData.OVERWORLD_FUNCTIONS, continents));
        context.register(AMPLIFIED_FACTOR, warpedFactor(functions, NoiseRouterData.AMPLIFIED_OVERWORLD_FUNCTIONS, continents));
        context.register(LARGE_FACTOR, warpedFactor(functions, NoiseRouterData.LARGE_OVERWORLD_FUNCTIONS, largeContinents));

        terrain(context, functions, noises, NoiseRouterData.OVERWORLD_FUNCTIONS, OVERWORLD_GRADIENT, OVERWORLD_FACTOR);
        terrain(context, functions, noises, NoiseRouterData.AMPLIFIED_OVERWORLD_FUNCTIONS, OVERWORLD_GRADIENT, AMPLIFIED_FACTOR);
        terrain(context, functions, noises, NoiseRouterData.LARGE_OVERWORLD_FUNCTIONS, LARGE_GRADIENT, LARGE_FACTOR);
    }

    private static void terrain(BootstrapContext<DensityFunction> context, HolderGetter<DensityFunction> functions,
                                HolderGetter<NormalNoise> noises, OverworldFunctionSet<ResourceKey<DensityFunction>> names,
                                ResourceKey<DensityFunction> gradient, ResourceKey<DensityFunction> factor) {
        context.register(names.depth(), DensityFunctions.add(ref(functions, gradient), ref(functions, names.offset())));
        DensityFunction jagged = DensityFunctions.noise(noises.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
        DensityFunction shaped = DensityFunctions.add(ref(functions, names.depth()),
                DensityFunctions.mul(ref(functions, names.jaggedness()), DensityFunctions.halfNegative(jagged)));
        DensityFunction initial = DensityFunctions.mul(DensityFunctions.constant(4.0F),
                DensityFunctions.quarterNegative(DensityFunctions.mul(shaped, ref(functions, factor))));
        context.register(names.slopedCheese(), DensityFunctions.add(initial, ref(functions, BASE_3D_NOISE)));
    }

    private static DensityFunction warpedFactor(HolderGetter<DensityFunction> functions,
                                                OverworldFunctionSet<ResourceKey<DensityFunction>> names, DensityFunction continents) {
        return DensityFunctions.add(ref(functions, names.factor()), shelf(continents, 0.0F, 2.5F));
    }

    private static DensityFunction warpedGradient(HolderGetter<DensityFunction> functions, DensityFunction continents) {
        DensityFunction y = ref(functions, Y);
        DensityFunction bands = DensityFunctions.add(
                DensityFunctions.add(
                        band(y, 16, 48, 0.625F, 0.375F),
                        band(y, -64, 16, 0.875F, 0.625F)),
                band(y, 48, 320, 0.375F, -1.5F));
        return DensityFunctions.add(
                DensityFunctions.mul(bands, shelf(continents, 0.0F, 1.0F)),
                DensityFunctions.mul(DensityFunctions.yClampedGradient(-64, 320, 1.5F, -1.5F), shelf(continents, 1.0F, 0.0F)));
    }

    private static DensityFunction band(DensityFunction y, int from, int to, float fromValue, float toValue) {
        return DensityFunctions.rangeChoice(y, from, to,
                DensityFunctions.yClampedGradient(from, to, fromValue, toValue), DensityFunctions.constant(0.0F));
    }

    private static DensityFunction shelf(DensityFunction continents, float outside, float inside) {
        return DensityFunctions.spline(CubicSpline.builder(new SplineFunction.Coordinate(continents))
                .addPoint(-1.05F, outside, 0.0F)
                .addPoint(-0.8F, inside, 0.0F)
                .addPoint(-0.275F, inside, 0.0F)
                .addPoint(-0.15F, outside, 0.0F)
                .build());
    }

    private static DensityFunction ref(HolderGetter<DensityFunction> functions, ResourceKey<DensityFunction> key) {
        return NoiseRouterData.getFunction(functions, key);
    }

    private static ResourceKey<DensityFunction> deeperOceans(String path) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.fromNamespaceAndPath(DEEPER_OCEANS, path));
    }
}
