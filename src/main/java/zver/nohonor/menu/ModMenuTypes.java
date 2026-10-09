package zver.nohonor.menu;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import zver.nohonor.NOHONOR;
import zver.nohonor.menu.custom.arc_crucible.ArcCrucibleMenu;
import zver.nohonor.menu.custom.arc_phantamat.ArcPhantamatMenu;
import zver.nohonor.menu.custom.protocol.ProtocolMenu;

public class ModMenuTypes {

    public static final MenuType<ProtocolMenu> PROTOCOL_MENU =
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "protocol_menu"),
                    new MenuType<>(ProtocolMenu::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<ArcCrucibleMenu> ARC_CRUCIBLE_MENU =
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "arc_crucible_menu"),
                    new ExtendedMenuType<>(ArcCrucibleMenu::new, BlockPos.STREAM_CODEC));

    public static final MenuType<ArcPhantamatMenu> ARC_PHANTAMAT_MENU =
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "arc_phantamat_menu"),
                    new ExtendedMenuType<>(ArcPhantamatMenu::new, BlockPos.STREAM_CODEC));

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering ModMenuTypes for " + NOHONOR.MOD_ID);
    }

}