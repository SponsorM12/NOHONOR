package zver.nohonor.block.custom.golden_vault;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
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

}