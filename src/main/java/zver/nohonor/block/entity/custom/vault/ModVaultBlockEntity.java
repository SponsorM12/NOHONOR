package zver.nohonor.block.entity.custom.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;
import zver.nohonor.block.custom.vault.ModVaultBlock;
import zver.nohonor.block.entity.ModBlockEntities;

public class ModVaultBlockEntity extends VaultBlockEntity {

    public ModVaultBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public VaultConfig getConfig() {
        return getBlockState().getBlock() instanceof ModVaultBlock vault
                ? vault.getVaultType().config()
                : super.getConfig();
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.VAULT_BE;
    }

}