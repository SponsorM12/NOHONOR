package zver.nohonor.block.entity.custom.golden_vault;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;
import zver.nohonor.block.entity.ModBlockEntities;

public class GoldenVaultBlockEntity extends VaultBlockEntity {

    public GoldenVaultBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public VaultConfig getConfig() {
        return ModVaultConfigs.GOLDEN;
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.GOLDEN_VAULT_BE;
    }

}