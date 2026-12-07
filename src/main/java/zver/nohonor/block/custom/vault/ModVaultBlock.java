package zver.nohonor.block.custom.vault;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import zver.nohonor.NOHONOR;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.block.entity.custom.vault.ModVaultBlockEntity;
import zver.nohonor.item.ModItems;
import zver.nohonor.loot.ModLootTables;

import java.util.Optional;
import java.util.function.Supplier;

public class ModVaultBlock extends VaultBlock {

    public static final MapCodec<ModVaultBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Type.CODEC.fieldOf("vault_type").forGetter(ModVaultBlock::getVaultType),
                    propertiesCodec()
            ).apply(instance, ModVaultBlock::new)
    );

    private final Type vaultType;

    public ModVaultBlock(Type vaultType, Properties properties) {
        super(properties);
        this.vaultType = vaultType;
    }

    public Type getVaultType() {
        return vaultType;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public MapCodec<VaultBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ModVaultBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide()
                ? createTickerHelper(blockEntityType, ModBlockEntities.VAULT_BE, ModVaultBlock::clientTick)
                : createTickerHelper(blockEntityType, ModBlockEntities.VAULT_BE, ModVaultBlock::serverTick);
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

    /** Ключ вольта по id предмета (nohonor:<path>): имя поля в ModItems знать не нужно. Нет такого предмета - понятная ошибка, а не молчаливый «не тот» ключ. */
    private static ItemStack keyByRegistryId(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, path);
        Item item = BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new IllegalStateException("Ключ вольта " + id + " не найден в реестре предметов"));
        return new ItemStack(item);
    }

    public enum Type implements StringRepresentable {
        GOLDEN("golden", () -> new VaultConfig(
                ModLootTables.GOLDEN_VAULT_REWARD, 4.0, 4.5,
                new ItemStack(ModItems.GOLDEN_KEY), Optional.empty())),
        VOIDED("voided", () -> new VaultConfig(
                ModLootTables.VOIDED_VAULT_REWARD, 4.0, 4.5,
                new ItemStack(ModItems.PURPLE_KEY), Optional.empty())),
        WEAPON_CASE("weapon_case", () -> new VaultConfig(
                ModLootTables.WEAPON_CASE_VAULT_REWARD, 4.0, 4.5,
                keyByRegistryId("weapon_key"), Optional.empty())),
        BONE_CASE("bone_case", () -> new VaultConfig(
                ModLootTables.BONE_CASE_VAULT_REWARD, 4.0, 4.5,
                keyByRegistryId("bone_key"), Optional.empty())),
        STAR_CASE("star_case", () -> new VaultConfig(
                ModLootTables.STAR_CASE_VAULT_REWARD, 4.0, 4.5,
                keyByRegistryId("star_key"), Optional.empty()));

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String serializedName;
        private final Supplier<VaultConfig> configFactory;
        private volatile VaultConfig config;

        Type(String serializedName, Supplier<VaultConfig> configFactory) {
            this.serializedName = serializedName;
            this.configFactory = configFactory;
        }

        /** Лениво: конфиг трогает ModItems, а ModItems зависит от ModBlocks — в static-init enum'а так нельзя. */
        public VaultConfig config() {
            VaultConfig result = config;
            if (result == null) {
                result = configFactory.get();
                config = result;
            }
            return result;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }

}