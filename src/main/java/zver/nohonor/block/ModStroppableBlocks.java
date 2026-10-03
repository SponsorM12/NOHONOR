package zver.nohonor.block;

import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;

public class ModStroppableBlocks {
    public static void initialize() {
        //СТРИП ЛОГС
        StrippableBlockRegistry.register(ModBlocks.HESPERIDES_LOG, ModBlocks.STRIPPED_HESPERIDES_LOG);
        StrippableBlockRegistry.register(ModBlocks.HESPERIDES_WOOD, ModBlocks.STRIPPED_HESPERIDES_WOOD);
        StrippableBlockRegistry.register(ModBlocks.ELM_LOG, ModBlocks.STRIPPED_ELM_LOG);
        StrippableBlockRegistry.register(ModBlocks.ELM_WOOD, ModBlocks.STRIPPED_ELM_WOOD);

    }
}
