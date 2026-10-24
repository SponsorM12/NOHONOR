package zver.nohonor.block;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

public class ModFlammableBlocks {
    public static void initialize() {
        //ПОДЖИГ
        //burn chance 5, spread chance 5 - как у ванильного дерева
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_WOOD, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_WOOD, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.STRIPPED_HESPERIDES_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.STRIPPED_ELM_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.STRIPPED_HESPERIDES_WOOD, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.STRIPPED_ELM_WOOD, 5, 5);
        //5, 20 - как у ванильных досок
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_PLANKS, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_PLANKS, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_STAIRS, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_STAIRS, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_SLAB, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_SLAB, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_FENCE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_FENCE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_FENCE_GATE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_FENCE_GATE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_DOOR, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_DOOR, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_TRAPDOOR, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_TRAPDOOR, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_PRESSURE_PLATE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_PRESSURE_PLATE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_BUTTON, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_BUTTON, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_SHELF, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_SHELF, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_WALL_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_WALL_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_HANGING_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_HANGING_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_WALL_HANGING_SIGN, 20, 5);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_WALL_HANGING_SIGN, 20, 5);
        //30, 60 - листва
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.HESPERIDES_LEAVES, 30, 60);
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.ELM_LEAVES, 30, 60);
        //60, 100 - фловербедс
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.GOLDEN_PETALS, 60, 100);

    }
}
