package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.gametest.framework.TestFunction;

import java.util.List;

public final class NTGameTestRegistration {
    private NTGameTestRegistration() {
    }

    public static List<TestFunction> registerTests() {
        NTTestRegistrar r = new NTTestRegistrar();

        PowerAndLaserTests.register(r);
        MachineTests.register(r);
        MultiblockTests.register(r);
        CrateAndCapabilityTests.register(r);
        RecipeAndBacteriaTests.register(r);
        BacteriaMachineTests.register(r);
        GeneratedPackTests.register(r);
        PersistenceTests.register(r);
        WorldgenInjectionTests.register(r);
        ContentIntegrityTests.register(r);
        LootTableTests.register(r);
        LuckyZoneTests.register(r);
        ConduitTests.register(r);
        ResonantStorageTests.register(r);
        WaveJetTests.register(r);
        AtlanteanRifleTests.register(r);
        NeptunesTridentTests.register(r);
        SubmarineTests.register(r);
        GatewayTests.register(r);
        ReviewRegressionTests.register(r);
        ReleaseRegressionTests.register(r);
        ClientAcceptanceRegressionTests.register(r);
        LaserFixTests.register(r);
        BiologyFixTests.register(r);
        DataFixTests.register(r);
        MachineFixTests.register(r);
        NavalFishingFixTests.register(r);
        BioReactorOverhaulTests.register(r);
        CatalystFeedbackTests.register(r);
        EyeOfTheSeaTests.register(r);
        ConfinedSpawnerTests.register(r);
        MobSamplingTests.register(r);
        DrainTests.register(r);
        CrystalCultivationTests.register(r);
        FusionPlantTests.register(r);
        OceanGeneratorTests.register(r);
        ResonanceNetworkTests.register(r);
        PrismaticEmitterTests.register(r);
        ResonanceCharmTests.register(r);
        SatelliteTests.register(r);
        PressureSynthesizerTests.register(r);
        DishPortTests.register(r);
        AdvancedAnalyzerTests.register(r);
        DistributorTests.register(r);
        BubbleAnchorTests.register(r);
        PressureHatchTests.register(r);
        CargoModuleTests.register(r);
        ExpansionFeatureTests.register(r);
        HardeningTests.register(r);
        CombustionDynamoTests.register(r);
        LaserCraftingMatrixTests.register(r);
        LaserPurificationSmelterTests.register(r);
        StorageNetworkCompatTests.register(r);
        ExtradimensionalStorageTests.register(r);
        MixerParallelTests.register(r);
        DeepSeaReservoirTests.register(r);
        AbyssalEnchanterTests.register(r);
        CrystalCultivatorTests.register(r);
        BacterialEnrichmentCatalystTests.register(r);
        IssueTrackerTests.register(r);
        TransferAdapterTests.register(r);
        if (r.registeredCount() != 225) {
            throw new IllegalStateException("Expected 225 Nautec suite tests, registered " + r.registeredCount());
        }
        return r.functions();
    }
}
