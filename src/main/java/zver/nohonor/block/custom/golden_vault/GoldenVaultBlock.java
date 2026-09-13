package zver.nohonor.block.custom.golden_vault;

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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.block.entity.custom.golden_vault.GoldenVaultBlockEntity;

public class GoldenVaultBlock extends VaultBlock {

    public static final MapCodec<GoldenVaultBlock> CODEC = simpleCodec(GoldenVaultBlock::new);

    public GoldenVaultBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public MapCodec<VaultBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoldenVaultBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide()
                ? createTickerHelper(blockEntityType, ModBlockEntities.GOLDEN_VAULT_BE, GoldenVaultBlock::clientTick)
                : createTickerHelper(blockEntityType, ModBlockEntities.GOLDEN_VAULT_BE, GoldenVaultBlock::serverTick);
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