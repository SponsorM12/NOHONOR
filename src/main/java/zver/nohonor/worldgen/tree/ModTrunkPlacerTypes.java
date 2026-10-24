package zver.nohonor.worldgen.tree;


import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import zver.nohonor.NOHONOR;
import zver.nohonor.worldgen.tree.trunk_placer.GreatWoodTrunkPlacer;

public class ModTrunkPlacerTypes {
    public static final TrunkPlacerType<GreatWoodTrunkPlacer> GREAT_WOOD_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID,
                    "great_wood_trunk_placer"), new TrunkPlacerType<>(GreatWoodTrunkPlacer.CODEC));

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering ModTrunkPlacerTypes for " + NOHONOR.MOD_ID);
    }

}
