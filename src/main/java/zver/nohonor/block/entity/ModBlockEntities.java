package zver.nohonor.block.entity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import zver.nohonor.NOHONOR;
import zver.nohonor.block.ModBlocks;
import zver.nohonor.block.entity.custom.arc.ArcCrucibleBlockEntity;
import zver.nohonor.block.entity.custom.arc.ArcPhantamatBlockEntity;
import zver.nohonor.block.entity.custom.vault.GoldenVaultBlockEntity;
import zver.nohonor.block.entity.custom.pedestal.PedestalBlockEntity;
import zver.nohonor.block.entity.custom.vault.VoidedVaultBlockEntity;

public class ModBlockEntities {

    public static final BlockEntityType<PedestalBlockEntity> PEDESTAL_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "pedestal_be"),
                    FabricBlockEntityTypeBuilder.create(PedestalBlockEntity::new, ModBlocks.PEDESTAL).build());

    public static final BlockEntityType<GoldenVaultBlockEntity> GOLDEN_VAULT_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "golden_vault_be"),
                    FabricBlockEntityTypeBuilder.create(GoldenVaultBlockEntity::new, ModBlocks.GOLDEN_VAULT).build());

    public static final BlockEntityType<VoidedVaultBlockEntity> VOIDED_VAULT_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "voided_vault_be"),
                    FabricBlockEntityTypeBuilder.create(VoidedVaultBlockEntity::new, ModBlocks.VOIDED_VAULT).build());

    public static final BlockEntityType<ArcCrucibleBlockEntity> ARC_CRUCIBLE_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "arc_crucible_be"),
                    FabricBlockEntityTypeBuilder.create(ArcCrucibleBlockEntity::new, ModBlocks.ARC_CRUCIBLE).build());

    public static final BlockEntityType<ArcPhantamatBlockEntity> ARC_PHANTAMAT_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "ark_phantamat_be"),
                    FabricBlockEntityTypeBuilder.create(ArcPhantamatBlockEntity::new, ModBlocks.ARC_PHANTAMAT).build());

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering ModBlockEntities for " + NOHONOR.MOD_ID);
    }
}