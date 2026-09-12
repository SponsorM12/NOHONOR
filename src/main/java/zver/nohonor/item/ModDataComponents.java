package zver.nohonor.item;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import zver.nohonor.NOHONOR;

public class ModDataComponents {

    public static final DataComponentType<Unit> LOCKED = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "locked"),
            DataComponentType.<Unit>builder()
                    .persistent(Unit.CODEC)
                    .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
                    .build()
    );

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering Data Components for " + NOHONOR.MOD_ID);
    }
    
}