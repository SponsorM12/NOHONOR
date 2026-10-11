package zver.nohonor.block.entity.custom.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;
import zver.nohonor.block.entity.ModBlockEntities;

public class VoidedVaultBlockEntity extends VaultBlockEntity {

    public VoidedVaultBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public VaultConfig getConfig() {
        return ModVaultConfigs.VOID;
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.VOIDED_VAULT_BE;
    }

}