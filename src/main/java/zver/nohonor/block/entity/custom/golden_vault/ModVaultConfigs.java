package zver.nohonor.block.entity.custom.golden_vault;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import zver.nohonor.item.ModItems;
import zver.nohonor.loot.ModLootTables;

import java.util.Optional;

public final class ModVaultConfigs {

    public static final VaultConfig GOLDEN = new VaultConfig(
            ModLootTables.GOLDEN_VAULT_REWARD,
            4.0,
            4.5,
            new ItemStack(ModItems.GOLDEN_KEY),
            Optional.empty()
    );

    private ModVaultConfigs() {}

}