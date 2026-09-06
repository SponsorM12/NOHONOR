package zver.nohonor.block.entity.custom.golden_vault;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;

public class GoldenVaultBlockEntity extends VaultBlockEntity {

    public GoldenVaultBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public VaultConfig getConfig() {
        return ModVaultConfigs.GOLDEN;
    }

}
