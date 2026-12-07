package zver.nohonor.loot;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public class ModLootTables {

    public static final ResourceKey<LootTable> GOLDEN_VAULT_REWARD =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("nohonor", "chests/golden_vault"));

    public static final ResourceKey<LootTable> VOIDED_VAULT_REWARD =
            ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("nohonor", "chests/voided_vault"));

    public static final ResourceKey<LootTable> WEAPON_CASE_VAULT_REWARD =
            ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("nohonor", "chests/weapon_case_vault"));

    public static final ResourceKey<LootTable> BONE_CASE_VAULT_REWARD =
            ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("nohonor", "chests/bone_case_vault"));

    public static final ResourceKey<LootTable> STAR_CASE_VAULT_REWARD =
            ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("nohonor", "chests/star_case_vault"));

    private ModLootTables() {}

}