package zver.nohonor.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.CompositeFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import zver.nohonor.NOHONOR;
import zver.nohonor.block.ModBlocks;

import java.util.List;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> OVERWORLD_PYRITE_ORE_PLACED_KEY = registerKey("overworld_pyrite_ore_placed_key");
    public static final ResourceKey<PlacedFeature> OVERWORLD_GALENA_ORE_PLACED_KEY = registerKey("overworld_galena_ore_placed_key");
    public static final ResourceKey<PlacedFeature> OVERWORLD_BAUXITE_ORE_PLACED_KEY = registerKey("overworld_bauxite_ore_placed_key");
    public static final ResourceKey<PlacedFeature> OVERWORLD_SPODUMENE_ORE_PLACED_KEY = registerKey("overworld_spodumene_ore_placed_key");
    public static final ResourceKey<PlacedFeature> END_CROCOITE_ORE_PLACED_KEY = registerKey("end_crocoite_ore_placed_key");
    public static final ResourceKey<PlacedFeature> NETHER_LUMEL_ORE_PLACED_KEY = registerKey("nether_lumel_ore_placed_key");
    public static final ResourceKey<PlacedFeature> NETHER_SHCHERBARUNE_ORE_PLACED_KEY = registerKey("nether_shcherbarune_ore_placed_key");
    public static final ResourceKey<PlacedFeature> END_BISMUTH_ORE_PLACED_KEY = registerKey("end_bismuth_ore_placed_key");

    public static final ResourceKey<PlacedFeature> GREEN_APPLE_BERRY_BUSH_PLACED_KEY= registerKey("apple_bush_placed_key");

    public static final ResourceKey<PlacedFeature> HESPERIDES_PLACED_KEY = registerKey("hesperides_placed_key");
    public static final ResourceKey<PlacedFeature> ELM_PLACED_KEY = registerKey("elm_placed_key");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var condiguredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
//========================ОРЫ
        register(context, OVERWORLD_PYRITE_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.OVERWORLD_PYRITE_ORE_KEY),
                OrePlacements.commonOrePlacement(16,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(0)))); //-8 приоритет

        register(context, OVERWORLD_GALENA_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.OVERWORLD_GALENA_ORE_KEY),
                OrePlacements.commonOrePlacement(12,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-8), VerticalAnchor.absolute(16)))); //4 приоритет

        register(context, OVERWORLD_BAUXITE_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.OVERWORLD_BAUXITE_ORE_KEY),
                OrePlacements.commonOrePlacement(14,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(32)))); //16 приоритет

        register(context, OVERWORLD_SPODUMENE_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.OVERWORLD_SPODUMENE_ORE_KEY),
                OrePlacements.commonOrePlacement(7,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(0)))); //-24 приоритет

        register(context, END_CROCOITE_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.END_CROCOITE_ORE_KEY),
                OrePlacements.commonOrePlacement(10,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(64)))); //32 приоритет

        register(context, NETHER_LUMEL_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_LUMEL_ORE_KEY),
                OrePlacements.commonOrePlacement(5,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(64)))); //0 приоритет

        register(context, NETHER_SHCHERBARUNE_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_SHCHERBARUNE_ORE_KEY),
                OrePlacements.commonOrePlacement(6,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(48), VerticalAnchor.absolute(128)))); //88 приоритет

        register(context, END_BISMUTH_ORE_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.END_BISMUTH_ORE_KEY),
                OrePlacements.commonOrePlacement(4,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(16)))); //16 (-8) приоритет
//=================БУШ
        register(context, GREEN_APPLE_BERRY_BUSH_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.GREEN_APPLE_BERRY_BUSH_KEY),
                List.of(RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

//================ДЕРЕВЬЯ
        register(context, ELM_PLACED_KEY, condiguredFeatures.getOrThrow(ModConfiguredFeatures.ELM_TREE_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3,0.1f,2), //номер chance всегда должен быть рациональным
                        ModBlocks.ELM_SAPLING));

    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }

}
