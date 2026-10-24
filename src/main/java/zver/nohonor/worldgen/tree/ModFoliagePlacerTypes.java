package zver.nohonor.worldgen.tree;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import zver.nohonor.NOHONOR;
import zver.nohonor.worldgen.tree.floage_placer.InvertedPyramidFoliagePlacer;

public class ModFoliagePlacerTypes {
    public static final FoliagePlacerType<InvertedPyramidFoliagePlacer> INVERTED_PYRAMID_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID,
                    "inverted_pyramid_foliage_placer"), new FoliagePlacerType<>(InvertedPyramidFoliagePlacer.CODEC));

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering ModFoliagePlacerTypes for " + NOHONOR.MOD_ID);
    }
}
