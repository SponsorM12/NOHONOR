package zver.nohonor.block.custom.vault;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.block.entity.custom.vault.VoidedVaultBlockEntity;

public class VoidedVaultBlock extends VaultBlock {

    public static final MapCodec<VoidedVaultBlock> CODEC = simpleCodec(VoidedVaultBlock::new);

    public VoidedVaultBlock(Properties properties) {
        super(properties);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public MapCodec<VaultBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VoidedVaultBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide()
                ? createTickerHelper(blockEntityType, ModBlockEntities.VOIDED_VAULT_BE, VoidedVaultBlock::clientTick)
                : createTickerHelper(blockEntityType, ModBlockEntities.VOIDED_VAULT_BE, VoidedVaultBlock::serverTick);
    }

    private static void clientTick(Level level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        VaultBlockEntity.Client.tick(level, pos, state, vault.getClientData(), vault.getSharedData());
    }

    private static void serverTick(Level level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        VaultServerData serverData = vault.getServerData();
        if (serverData != null) {
            VaultBlockEntity.Server.tick((ServerLevel) level, pos, state, vault.getConfig(), serverData, vault.getSharedData());
        }
    }

}